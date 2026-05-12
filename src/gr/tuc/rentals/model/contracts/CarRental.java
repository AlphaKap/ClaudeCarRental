package gr.tuc.rentals.model.contracts;

import gr.tuc.rentals.model.enums.ContractStatus;
import gr.tuc.rentals.model.users.Individual;
import gr.tuc.rentals.model.vehicles.PassengerCar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CarRental extends Contract {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    public CarRental(String contractId, String referenceId, PassengerCar car, Individual customer,
                     LocalDate startDate, LocalDate estimatedEndDate, double estimatedCost) {
        super(contractId, referenceId, car, customer, startDate, estimatedEndDate, estimatedCost);
    }

    @Override
    public String getContractType() { return "RENTAL"; }

    public long getRentalDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(getStartDate(), getEstimatedEndDate());
    }

    @Override
    public String toCSV() {
        String actualEnd = getActualEndDate() != null ? getActualEndDate().format(FMT) : "";
        return "RENTAL," + getContractId() + "," + getReferenceId() + ","
                + getVehicle().getLicensePlate() + "," + getCustomer().getVat() + ","
                + getStartDate().format(FMT) + "," + getEstimatedEndDate().format(FMT) + ","
                + actualEnd + "," + getEstimatedCost() + "," + getChargedCost() + ","
                + getStatus() + ",0";
    }

    @Override
    public String toString() {
        return String.format("CarRental[%s] Vehicle=%s Customer=%s %s→%s Status=%s EstCost=%.2f",
                getContractId(), getVehicle().getLicensePlate(),
                getCustomer().getName(), getStartDate(), getEstimatedEndDate(),
                getStatus(), getEstimatedCost());
    }
}
