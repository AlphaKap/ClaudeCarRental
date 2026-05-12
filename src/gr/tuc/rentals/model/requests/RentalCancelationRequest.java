package gr.tuc.rentals.model.requests;

import java.time.LocalDateTime;

public class RentalCancelationRequest extends Request {
    private String vat;

    public RentalCancelationRequest(String requestId, LocalDateTime timestamp,
                                     String referenceId, String vat) {
        super(requestId, timestamp, referenceId);
        this.vat = vat;
    }

    public String getVat() { return vat; }

    @Override
    public String getRequestType() { return "CANCEL"; }

    @Override
    public String toCSV() {
        return "CANCEL," + getRequestId() + "," + getTimestamp().format(FMT) + ","
                + getReferenceId() + "," + vat + ","
                + getStatus();
    }
}
