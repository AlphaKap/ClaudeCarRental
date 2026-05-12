package gr.tuc.rentals.managers;

import gr.tuc.rentals.model.contracts.*;
import gr.tuc.rentals.model.enums.ContractStatus;
import gr.tuc.rentals.model.users.*;
import gr.tuc.rentals.model.vehicles.*;
import gr.tuc.rentals.storage.StorableList;
import gr.tuc.rentals.storage.StorageManager;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ContractManager {
    private static final double CANCELLATION_REFUND_RATE = 0.80;
    private static final double OVERDUE_MULTIPLIER       = 1.20;

    private final VehicleManager vehicleManager;
    private final TransactionManager transactionManager;
    private final StorageManager storageManager;
    private final StorableList<Contract> contracts = new StorableList<>();
    private final AtomicInteger counter = new AtomicInteger(0);

    public ContractManager(VehicleManager vehicleManager, TransactionManager transactionManager,
                            StorageManager storageManager) {
        this.vehicleManager      = vehicleManager;
        this.transactionManager  = transactionManager;
        this.storageManager      = storageManager;
    }

    public void load(UserManager userManager) {
        for (String[] p : storageManager.loadContractRaw()) {
            if (p.length < 12) continue;
            try {
                String type       = p[0].trim();
                String contractId = p[1].trim();
                String refId      = p[2].trim();
                String plate      = p[3].trim();
                String vat        = p[4].trim();
                LocalDate start   = LocalDate.parse(p[5].trim());
                LocalDate estEnd  = LocalDate.parse(p[6].trim());
                String actualRaw  = p[7].trim();
                double estCost    = Double.parseDouble(p[8].trim());
                double charged    = Double.parseDouble(p[9].trim());
                ContractStatus status = ContractStatus.valueOf(p[10].trim());
                int leaseDur      = Integer.parseInt(p[11].trim());

                Vehicle vehicle   = vehicleManager.findByPlate(plate);
                Customer customer = userManager.findByVat(vat);
                if (vehicle == null || customer == null) continue;

                Contract c;
                if ("RENTAL".equals(type) && vehicle instanceof PassengerCar && customer instanceof Individual) {
                    c = new CarRental(contractId, refId, (PassengerCar) vehicle, (Individual) customer,
                            start, estEnd, estCost);
                } else if ("LEASE".equals(type) && vehicle instanceof CommercialVan && customer instanceof Company) {
                    c = new VanLease(contractId, refId, (CommercialVan) vehicle, (Company) customer,
                            start, leaseDur, estCost);
                } else continue;

                if (!actualRaw.isEmpty()) c.setActualEndDate(LocalDate.parse(actualRaw));
                c.setStatus(status);
                c.addCharge(charged); // restore chargedCost from CSV (starts at 0)

                contracts.add(c);
                updateCounter(contractId);
            } catch (Exception e) {
                System.err.println("Error loading contract: " + e.getMessage());
            }
        }
    }

    public void save() {
        storageManager.saveContracts(contracts.getAll());
    }

    private void updateCounter(String id) {
        try {
            int num = Integer.parseInt(id.replace("CNT-", ""));
            if (num > counter.get()) counter.set(num);
        } catch (NumberFormatException ignored) {}
    }

    private String nextId() {
        return String.format("CNT-%04d", counter.incrementAndGet());
    }

    // ─── Create Contracts ────────────────────────────────────────────────────

    public CarRental createCarRental(Individual customer, PassengerCar car,
                                      LocalDate startDate, LocalDate endDate,
                                      String referenceId) {
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        double cost = days * car.getRentalRate();
        String id = nextId();
        CarRental rental = new CarRental(id, referenceId, car, customer, startDate, endDate, cost);

        vehicleManager.setAvailable(car.getLicensePlate(), false);
        transactionManager.chargeRental(customer, cost, referenceId, id);
        rental.addCharge(cost);

        contracts.add(rental);
        save();
        return rental;
    }

    public VanLease createVanLease(Company company, CommercialVan van,
                                    LocalDate startDate, int months,
                                    String referenceId) {
        double totalCost = months * van.getRentalRate();
        String id = nextId();
        VanLease lease = new VanLease(id, referenceId, van, company, startDate, months, totalCost);

        vehicleManager.setAvailable(van.getLicensePlate(), false);
        // First month charged immediately
        transactionManager.chargeRental(company, van.getRentalRate(), referenceId, id);
        lease.addCharge(van.getRentalRate());

        contracts.add(lease);
        save();
        return lease;
    }

    // ─── Monthly Lease Charges ───────────────────────────────────────────────

    public void processMonthlyLeaseCharges(LocalDate today) {
        if (today.getDayOfMonth() != 1) return;
        for (Contract c : contracts) {
            if (!(c instanceof VanLease)) continue;
            if (c.getStatus() != ContractStatus.ACTIVE) continue;
            VanLease lease = (VanLease) c;
            // Don't charge again on the very start date (already charged at booking)
            if (today.equals(lease.getStartDate())) continue;
            if (!today.isBefore(lease.getEstimatedEndDate()) ) continue;
            transactionManager.chargeRental(lease.getCustomer(), lease.getVehicle().getRentalRate(),
                    lease.getReferenceId(), lease.getContractId());
            lease.addCharge(lease.getVehicle().getRentalRate());
        }
        save();
    }

    // ─── Cancel Contract ─────────────────────────────────────────────────────

    public String cancelContract(String referenceId, LocalDate today) {
        Contract c = findByReferenceId(referenceId);
        if (c == null) return "Contract not found: " + referenceId;
        if (c.getStatus() != ContractStatus.ACTIVE)
            return "Contract " + referenceId + " is not active.";
        if (!today.isBefore(c.getStartDate()))
            return "Cannot cancel: rental has already started.";
        if (ChronoUnit.DAYS.between(today, c.getStartDate()) < 1)
            return "Cannot cancel: must cancel at least 1 day before start.";

        double refund = c.getEstimatedCost() * CANCELLATION_REFUND_RATE;
        transactionManager.creditRefund(c.getCustomer(), refund, c.getReferenceId(), c.getContractId());

        c.setStatus(ContractStatus.CANCELLED);
        c.setActualEndDate(today);
        vehicleManager.setAvailable(c.getVehicle().getLicensePlate(), true);
        save();
        return String.format("Contract %s cancelled. Refund: %.2f EUR", referenceId, refund);
    }

    // ─── Return Vehicle ──────────────────────────────────────────────────────

    public String returnVehicle(String referenceId, LocalDate returnDate) {
        Contract c = findByReferenceId(referenceId);
        if (c == null) return "Contract not found: " + referenceId;
        if (c.getStatus() != ContractStatus.ACTIVE)
            return "Contract " + referenceId + " is not active.";

        c.setActualEndDate(returnDate);
        c.setStatus(ContractStatus.COMPLETED);
        vehicleManager.setAvailable(c.getVehicle().getLicensePlate(), true);

        String msg = String.format("Vehicle %s returned. Contract %s completed.",
                c.getVehicle().getLicensePlate(), referenceId);

        if (returnDate.isAfter(c.getEstimatedEndDate())) {
            if (c instanceof CarRental) {
                long lateDays = ChronoUnit.DAYS.between(c.getEstimatedEndDate(), returnDate);
                double overdueCharge = lateDays * c.getVehicle().getRentalRate() * OVERDUE_MULTIPLIER;
                transactionManager.chargeOverdue(c.getCustomer(), overdueCharge,
                        c.getReferenceId(), c.getContractId());
                c.addCharge(overdueCharge);
                msg += String.format(" Late by %d day(s). Overdue charge: %.2f EUR", lateDays, overdueCharge);
            } else if (c instanceof VanLease) {
                // charge full extra months
                long daysLate = ChronoUnit.DAYS.between(c.getEstimatedEndDate(), returnDate);
                long extraMonths = (daysLate / 30) + (daysLate % 30 > 0 ? 1 : 0);
                double monthlyRate = c.getVehicle().getRentalRate();
                for (int i = 0; i < extraMonths; i++) {
                    transactionManager.chargeRental(c.getCustomer(), monthlyRate,
                            c.getReferenceId(), c.getContractId());
                    c.addCharge(monthlyRate);
                }
                msg += String.format(" Late by %d extra month(s). Extra charge: %.2f EUR",
                        extraMonths, extraMonths * monthlyRate);
            }
        }
        save();
        return msg;
    }

    // ─── Find Helpers ─────────────────────────────────────────────────────────

    public Contract findById(String contractId) {
        return contracts.findById(contractId);
    }

    public Contract findByReferenceId(String refId) {
        for (Contract c : contracts) {
            if (c.getReferenceId().equals(refId)) return c;
        }
        return null;
    }

    public Contract findActiveContractByVehicleOnDate(String plate, LocalDate date) {
        for (Contract c : contracts) {
            if (!c.getVehicle().getLicensePlate().equals(plate)) continue;
            if (c.getStatus() != ContractStatus.ACTIVE) continue;
            if (!date.isBefore(c.getStartDate()) && !date.isAfter(c.getEstimatedEndDate()))
                return c;
        }
        return null;
    }

    public List<Contract> getActiveContractsForCustomer(String vat) {
        List<Contract> result = new ArrayList<>();
        for (Contract c : contracts) {
            if (c.getCustomer().getVat().equals(vat) && c.getStatus() == ContractStatus.ACTIVE)
                result.add(c);
        }
        return result;
    }

    public List<Contract> getAllContracts() {
        return contracts.getAll();
    }
}
