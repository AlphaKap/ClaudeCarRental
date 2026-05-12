package gr.tuc.rentals.model.transactions;

import java.time.LocalDateTime;

public class CustomerPayment extends Credit {
    public CustomerPayment(String id, LocalDateTime ts, double amount, String refId) {
        super(id, ts, amount, refId, "", "");
    }

    @Override
    public String getType() { return "CUSTOMER_PAYMENT"; }

    @Override
    public String getDescription() {
        return String.format("Customer payment: %.2f EUR", getAmount());
    }

    @Override
    public String toCSV() {
        return getType() + "," + getTransactionId() + "," + getTimestamp() + ","
                + getAmount() + "," + getReferenceId() + ",,";
    }
}
