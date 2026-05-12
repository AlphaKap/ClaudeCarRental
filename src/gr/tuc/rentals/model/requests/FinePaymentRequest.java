package gr.tuc.rentals.model.requests;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FinePaymentRequest extends Request {
    private String licensePlate;
    private LocalDate noticeDate;
    private double fineAmount;

    public FinePaymentRequest(String requestId, LocalDateTime timestamp, String noticeId,
                               String licensePlate, LocalDate noticeDate, double fineAmount) {
        super(requestId, timestamp, noticeId); // referenceId = noticeId
        this.licensePlate = licensePlate;
        this.noticeDate   = noticeDate;
        this.fineAmount   = fineAmount;
    }

    public String getLicensePlate() { return licensePlate; }
    public LocalDate getNoticeDate(){ return noticeDate; }
    public double getFineAmount()   { return fineAmount; }
    public String getNoticeId()     { return getReferenceId(); }

    @Override
    public String getRequestType() { return "FINE"; }

    @Override
    public String toCSV() {
        return "FINE," + getRequestId() + "," + getTimestamp().format(FMT) + ","
                + getReferenceId() + "," + licensePlate + ","
                + noticeDate + "," + fineAmount + "," + getStatus();
    }
}
