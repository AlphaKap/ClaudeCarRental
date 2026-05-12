package gr.tuc.rentals.model.requests;

import gr.tuc.rentals.model.enums.RequestStatus;
import gr.tuc.rentals.storage.Storable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Request implements Storable, Comparable<Request> {
    protected static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private String requestId;
    private LocalDateTime timestamp;
    private String referenceId;
    private RequestStatus status;

    public Request(String requestId, LocalDateTime timestamp, String referenceId) {
        this.requestId   = requestId;
        this.timestamp   = timestamp;
        this.referenceId = referenceId;
        this.status      = RequestStatus.PENDING;
    }

    public String getRequestId()       { return requestId; }
    public LocalDateTime getTimestamp(){ return timestamp; }
    public String getReferenceId()     { return referenceId; }
    public RequestStatus getStatus()   { return status; }
    public void setStatus(RequestStatus s) { this.status = s; }

    @Override
    public String getId() { return requestId; }

    public abstract String getRequestType();

    /** Default comparison: earlier timestamp first */
    @Override
    public int compareTo(Request other) {
        return this.timestamp.compareTo(other.timestamp);
    }
}
