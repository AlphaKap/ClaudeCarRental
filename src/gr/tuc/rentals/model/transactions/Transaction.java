package gr.tuc.rentals.model.transactions;

import gr.tuc.rentals.storage.Storable;

import java.time.LocalDateTime;

public abstract class Transaction implements Storable {
    private String transactionId;
    private LocalDateTime timestamp;
    private double amount;
    private String referenceId;
    private String contractId;
    private String noticeId;

    public Transaction(String transactionId, LocalDateTime timestamp, double amount,
                       String referenceId, String contractId, String noticeId) {
        this.transactionId = transactionId;
        this.timestamp = timestamp;
        this.amount = amount;
        this.referenceId = referenceId;
        this.contractId = contractId != null ? contractId : "";
        this.noticeId   = noticeId   != null ? noticeId   : "";
    }

    public String getTransactionId() { return transactionId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getAmount()         { return amount; }
    public String getReferenceId()    { return referenceId; }
    public String getContractId()     { return contractId; }
    public String getNoticeId()       { return noticeId; }

    @Override
    public String getId() { return transactionId; }

    public abstract String getType();
    public abstract String getDescription();
    public abstract boolean isCharge();
}
