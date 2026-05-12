package gr.tuc.rentals.model.requests;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RentalReturnRequest extends Request {
    private String vat;
    private String licensePlate;
    private LocalDate returnDate;

    public RentalReturnRequest(String requestId, LocalDateTime timestamp, String referenceId,
                                String vat, String licensePlate, LocalDate returnDate) {
        super(requestId, timestamp, referenceId);
        this.vat = vat;
        this.licensePlate = licensePlate;
        this.returnDate = returnDate;
    }

    public String getVat()           { return vat; }
    public String getLicensePlate()  { return licensePlate; }
    public LocalDate getReturnDate() { return returnDate; }

    @Override
    public String getRequestType() { return "RETURN"; }

    @Override
    public String toCSV() {
        return "RETURN," + getRequestId() + "," + getTimestamp().format(FMT) + ","
                + getReferenceId() + "," + vat + "," + licensePlate + ","
                + returnDate + "," + getStatus();
    }
}
