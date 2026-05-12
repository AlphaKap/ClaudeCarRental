package gr.tuc.rentals.model.transactions;

import java.time.LocalDateTime;

public class OverdueCharge extends Charge {
    public OverdueCharge(String id, LocalDateTime ts, double amount, String refId, String contractId) {
        super(id, ts, amount, refId, contractId, "");
    }

    @Override
    public String getType() { return "OVERDUE_CHARGE"; }

    @Override
    public String getDescription() {
        return String.format("Overdue return charge for contract %s: %.2f EUR", getContractId(), getAmount());
    }

    @Override
    public String toCSV() {
        return getType() + "," + getTransactionId() + "," + getTimestamp() + ","
                + getAmount() + "," + getReferenceId() + "," + getContractId() + ",";
    }
}
