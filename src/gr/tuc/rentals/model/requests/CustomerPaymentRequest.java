package gr.tuc.rentals.model.requests;

import java.time.LocalDateTime;

public class CustomerPaymentRequest extends Request {
    private String vat;
    private double amount;

    public CustomerPaymentRequest(String requestId, LocalDateTime timestamp,
                                   String referenceId, String vat, double amount) {
        super(requestId, timestamp, referenceId);
        this.vat    = vat;
        this.amount = amount;
    }

    public String getVat()    { return vat; }
    public double getAmount() { return amount; }

    @Override
    public String getRequestType() { return "PAYMENT"; }

    @Override
    public String toCSV() {
        return "PAYMENT," + getRequestId() + "," + getTimestamp().format(FMT) + ","
                + getReferenceId() + "," + vat + "," + amount + ","
                + getStatus();
    }
}
