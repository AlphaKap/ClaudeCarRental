package gr.tuc.rentals.model.statements;

import gr.tuc.rentals.storage.Storable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Statement implements Storable {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private String statementId;
    private LocalDateTime timestamp;
    private String type;        // transaction type
    private String creator;     // "TUC Rentals Inc." or customer name
    private double amount;
    private String description;
    private String contractId;
    private String noticeId;
    private String customerVat; // owner of this statement

    public Statement(String statementId, LocalDateTime timestamp, String type,
                     String creator, double amount, String description,
                     String contractId, String noticeId, String customerVat) {
        this.statementId = statementId;
        this.timestamp   = timestamp;
        this.type        = type;
        this.creator     = creator;
        this.amount      = amount;
        this.description = description;
        this.contractId  = contractId  != null ? contractId  : "";
        this.noticeId    = noticeId    != null ? noticeId    : "";
        this.customerVat = customerVat;
    }

    public String getStatementId() { return statementId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getType()        { return type; }
    public String getCreator()     { return creator; }
    public double getAmount()      { return amount; }
    public String getDescription() { return description; }
    public String getContractId()  { return contractId; }
    public String getNoticeId()    { return noticeId; }
    public String getCustomerVat() { return customerVat; }

    @Override
    public String getId() { return statementId; }

    @Override
    public String toCSV() {
        return statementId + "," + timestamp.format(FMT) + "," + type + ","
                + escape(creator) + "," + amount + "," + escape(description) + ","
                + contractId + "," + noticeId;
    }

    private String escape(String s) {
        if (s.contains(",")) return "\"" + s + "\"";
        return s;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %.2f EUR | %s",
                timestamp.format(FMT), type, creator, amount, description);
    }
}
