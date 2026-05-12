package gr.tuc.rentals.model.contracts;

import gr.tuc.rentals.model.users.Company;
import gr.tuc.rentals.model.vehicles.CommercialVan;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class VanLease extends Contract {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private int leaseDuration; // 6, 12, or 24 months

    public VanLease(String contractId, String referenceId, CommercialVan van, Company customer,
                    LocalDate startDate, int leaseDuration, double estimatedCost) {
        super(contractId, referenceId, van, customer,
                startDate, startDate.plusMonths(leaseDuration), estimatedCost);
        this.leaseDuration = leaseDuration;
    }

    public int getLeaseDuration() { return leaseDuration; }

    @Override
    public String getContractType() { return "LEASE"; }

    @Override
    public String toCSV() {
        String actualEnd = getActualEndDate() != null ? getActualEndDate().format(FMT) : "";
        return "LEASE," + getContractId() + "," + getReferenceId() + ","
                + getVehicle().getLicensePlate() + "," + getCustomer().getVat() + ","
                + getStartDate().format(FMT) + "," + getEstimatedEndDate().format(FMT) + ","
                + actualEnd + "," + getEstimatedCost() + "," + getChargedCost() + ","
                + getStatus() + "," + leaseDuration;
    }

    @Override
    public String toString() {
        return String.format("VanLease[%s] Vehicle=%s Customer=%s %s→%s (%dmo) Status=%s",
                getContractId(), getVehicle().getLicensePlate(),
                getCustomer().getName(), getStartDate(), getEstimatedEndDate(),
                leaseDuration, getStatus());
    }
}
