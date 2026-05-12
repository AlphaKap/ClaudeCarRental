package gr.tuc.rentals.model.transactions;

import java.time.LocalDateTime;

public class RentalCharge extends Charge {
    public RentalCharge(String id, LocalDateTime ts, double amount, String refId, String contractId) {
        super(id, ts, amount, refId, contractId, "");
    }

    @Override
    public String getType() { return "RENTAL_CHARGE"; }

    @Override
    public String getDescription() {
        return String.format("Rental charge for contract %s: %.2f EUR", getContractId(), getAmount());
    }

    @Override
    public String toCSV() {
        return getType() + "," + getTransactionId() + "," + getTimestamp() + ","
                + getAmount() + "," + getReferenceId() + "," + getContractId() + ",";
    }
}
