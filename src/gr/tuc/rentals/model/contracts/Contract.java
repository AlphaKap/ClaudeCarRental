package gr.tuc.rentals.model.contracts;

import gr.tuc.rentals.model.enums.ContractStatus;
import gr.tuc.rentals.model.users.Customer;
import gr.tuc.rentals.model.vehicles.Vehicle;
import gr.tuc.rentals.storage.Storable;

import java.time.LocalDate;

public abstract class Contract implements Storable {
    private String contractId;
    private String referenceId;
    private Vehicle vehicle;
    private Customer customer;
    private LocalDate startDate;
    private LocalDate estimatedEndDate;
    private LocalDate actualEndDate;
    private double estimatedCost;
    private double chargedCost;
    private ContractStatus status;

    public Contract(String contractId, String referenceId, Vehicle vehicle, Customer customer,
                    LocalDate startDate, LocalDate estimatedEndDate, double estimatedCost) {
        this.contractId = contractId;
        this.referenceId = referenceId;
        this.vehicle = vehicle;
        this.customer = customer;
        this.startDate = startDate;
        this.estimatedEndDate = estimatedEndDate;
        this.estimatedCost = estimatedCost;
        this.chargedCost = 0.0;
        this.status = ContractStatus.ACTIVE;
    }

    public String getContractId()       { return contractId; }
    public String getReferenceId()      { return referenceId; }
    public Vehicle getVehicle()         { return vehicle; }
    public Customer getCustomer()       { return customer; }
    public LocalDate getStartDate()     { return startDate; }
    public LocalDate getEstimatedEndDate() { return estimatedEndDate; }
    public LocalDate getActualEndDate() { return actualEndDate; }
    public double getEstimatedCost()    { return estimatedCost; }
    public double getChargedCost()      { return chargedCost; }
    public ContractStatus getStatus()   { return status; }

    public void setActualEndDate(LocalDate date)  { this.actualEndDate = date; }
    public void setStatus(ContractStatus status)  { this.status = status; }
    public void addCharge(double amount)          { this.chargedCost += amount; }
    public void setEstimatedCost(double cost)     { this.estimatedCost = cost; }

    @Override
    public String getId() { return contractId; }

    public abstract String getContractType();
}
