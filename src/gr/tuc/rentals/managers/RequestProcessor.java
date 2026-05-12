package gr.tuc.rentals.managers;

import gr.tuc.rentals.model.contracts.Contract;
import gr.tuc.rentals.model.enums.RequestStatus;
import gr.tuc.rentals.model.requests.*;
import gr.tuc.rentals.model.users.*;
import gr.tuc.rentals.model.vehicles.*;
import gr.tuc.rentals.storage.StorageManager;

import java.time.LocalDate;
import java.util.*;

public class RequestProcessor {
    private final UserManager userManager;
    private final VehicleManager vehicleManager;
    private final ContractManager contractManager;
    private final TransactionManager transactionManager;
    private final StorageManager storageManager;

    public RequestProcessor(UserManager userManager, VehicleManager vehicleManager,
                             ContractManager contractManager, TransactionManager transactionManager,
                             StorageManager storageManager) {
        this.userManager        = userManager;
        this.vehicleManager     = vehicleManager;
        this.contractManager    = contractManager;
        this.transactionManager = transactionManager;
        this.storageManager     = storageManager;
    }

    public void processDay(LocalDate date) {
        List<Request> all = storageManager.loadPendingRequests(date);
        if (all.isEmpty()) return;

        // Separate booking requests for priority queue; others go in timestamp order
        PriorityQueue<RentalBookingRequest> bookingQueue = new PriorityQueue<>();
        List<Request> otherRequests = new ArrayList<>();

        for (Request r : all) {
            if (r instanceof RentalBookingRequest) bookingQueue.add((RentalBookingRequest) r);
            else otherRequests.add(r);
        }
        otherRequests.sort(Comparator.comparing(Request::getTimestamp));

        List<Request> processed = new ArrayList<>();
        List<Request> failed    = new ArrayList<>();

        // Process booking requests first by priority
        while (!bookingQueue.isEmpty()) {
            RentalBookingRequest req = bookingQueue.poll();
            String result = processBooking(req, date);
            if (result.startsWith("ERROR")) {
                req.setStatus(RequestStatus.FAILED);
                failed.add(req);
                System.out.println("  FAILED [" + req.getRequestId() + "]: " + result);
            } else {
                req.setStatus(RequestStatus.PROCESSED);
                processed.add(req);
                System.out.println("  OK     [" + req.getRequestId() + "]: " + result);
            }
        }

        // Process other requests in timestamp order
        for (Request req : otherRequests) {
            String result = processOther(req, date);
            if (result.startsWith("ERROR")) {
                req.setStatus(RequestStatus.FAILED);
                failed.add(req);
                System.out.println("  FAILED [" + req.getRequestId() + "]: " + result);
            } else {
                req.setStatus(RequestStatus.PROCESSED);
                processed.add(req);
                System.out.println("  OK     [" + req.getRequestId() + "]: " + result);
            }
        }

        storageManager.saveProcessedRequests(date, processed);
        storageManager.saveFailedRequests(date, failed);
    }

    private String processBooking(RentalBookingRequest req, LocalDate today) {
        Customer customer = userManager.findByVat(req.getVat());
        if (customer == null) return "ERROR: Customer not found for VAT " + req.getVat();

        Vehicle vehicle = vehicleManager.findByPlate(req.getLicensePlate());
        if (vehicle == null) return "ERROR: Vehicle not found: " + req.getLicensePlate();
        if (!vehicle.isAvailable()) return "ERROR: Vehicle " + req.getLicensePlate() + " is not available.";

        if (vehicle instanceof PassengerCar) {
            if (!(customer instanceof Individual))
                return "ERROR: Car rentals are for Individual customers only.";
            if (req.getEndDate() == null)
                return "ERROR: End date required for car rental.";
            if (!req.getStartDate().isAfter(today.minusDays(1)))
                return "ERROR: Start date must not be in the past.";
            contractManager.createCarRental((Individual) customer, (PassengerCar) vehicle,
                    req.getStartDate(), req.getEndDate(), req.getReferenceId());
            return "CarRental created for " + customer.getName() + " - " + vehicle.getLicensePlate();

        } else if (vehicle instanceof CommercialVan) {
            if (!(customer instanceof Company))
                return "ERROR: Van leases are for Company customers only.";
            if (req.getLeaseDuration() != 6 && req.getLeaseDuration() != 12 && req.getLeaseDuration() != 24)
                return "ERROR: Lease duration must be 6, 12, or 24 months.";
            if (req.getStartDate().getDayOfMonth() != 1)
                return "ERROR: Van lease must start on the 1st of the month.";
            contractManager.createVanLease((Company) customer, (CommercialVan) vehicle,
                    req.getStartDate(), req.getLeaseDuration(), req.getReferenceId());
            return "VanLease created for " + customer.getName() + " - " + vehicle.getLicensePlate();
        }
        return "ERROR: Unknown vehicle type.";
    }

    private String processOther(Request req, LocalDate today) {
        if (req instanceof RentalCancelationRequest) {
            RentalCancelationRequest r = (RentalCancelationRequest) req;
            Customer c = userManager.findByVat(r.getVat());
            if (c == null) return "ERROR: Customer not found for VAT " + r.getVat();
            return contractManager.cancelContract(r.getReferenceId(), today);

        } else if (req instanceof RentalReturnRequest) {
            RentalReturnRequest r = (RentalReturnRequest) req;
            Customer c = userManager.findByVat(r.getVat());
            if (c == null) return "ERROR: Customer not found for VAT " + r.getVat();
            // find contract by plate + customer
            Contract contract = null;
            for (Contract ct : contractManager.getActiveContractsForCustomer(r.getVat())) {
                if (ct.getVehicle().getLicensePlate().equals(r.getLicensePlate())) {
                    contract = ct;
                    break;
                }
            }
            if (contract == null) return "ERROR: No active contract for " + r.getLicensePlate();
            return contractManager.returnVehicle(contract.getReferenceId(), r.getReturnDate());

        } else if (req instanceof FinePaymentRequest) {
            FinePaymentRequest r = (FinePaymentRequest) req;
            Contract contract = contractManager.findActiveContractByVehicleOnDate(
                    r.getLicensePlate(), r.getNoticeDate());
            if (contract == null)
                return "ERROR: No active contract for " + r.getLicensePlate() + " on " + r.getNoticeDate();
            transactionManager.chargeFine(contract.getCustomer(), r.getFineAmount(),
                    r.getReferenceId(), r.getNoticeId());
            return "Fine " + r.getNoticeId() + " charged to " + contract.getCustomer().getName();

        } else if (req instanceof CustomerPaymentRequest) {
            CustomerPaymentRequest r = (CustomerPaymentRequest) req;
            Customer c = userManager.findByVat(r.getVat());
            if (c == null) return "ERROR: Customer not found for VAT " + r.getVat();
            transactionManager.creditPayment(c, r.getAmount(), r.getReferenceId());
            return String.format("Payment of %.2f EUR applied to %s", r.getAmount(), c.getName());
        }
        return "ERROR: Unknown request type.";
    }
}
