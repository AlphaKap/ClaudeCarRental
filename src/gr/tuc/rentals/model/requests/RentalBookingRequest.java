package gr.tuc.rentals.model.requests;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class RentalBookingRequest extends Request {
    private String vat;
    private String licensePlate;
    private LocalDate startDate;
    private LocalDate endDate;       // for car rentals
    private int leaseDuration;       // 0 for car rental, 6/12/24 for van lease

    public RentalBookingRequest(String requestId, LocalDateTime timestamp, String referenceId,
                                 String vat, String licensePlate,
                                 LocalDate startDate, LocalDate endDate, int leaseDuration) {
        super(requestId, timestamp, referenceId);
        this.vat = vat;
        this.licensePlate = licensePlate;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leaseDuration = leaseDuration;
    }

    public String getVat()           { return vat; }
    public String getLicensePlate()  { return licensePlate; }
    public LocalDate getStartDate()  { return startDate; }
    public LocalDate getEndDate()    { return endDate; }
    public int getLeaseDuration()    { return leaseDuration; }

    public long getDurationDays() {
        if (leaseDuration > 0) return leaseDuration * 30L;
        if (endDate != null) return ChronoUnit.DAYS.between(startDate, endDate);
        return 0;
    }

    @Override
    public String getRequestType() { return "BOOKING"; }

    /** Longer duration = higher priority; earlier timestamp = higher priority */
    @Override
    public int compareTo(Request other) {
        if (other instanceof RentalBookingRequest) {
            RentalBookingRequest o = (RentalBookingRequest) other;
            int cmp = Long.compare(o.getDurationDays(), this.getDurationDays());
            if (cmp != 0) return cmp;
        }
        return this.getTimestamp().compareTo(other.getTimestamp());
    }

    @Override
    public String toCSV() {
        String end = endDate != null ? endDate.toString() : "";
        return "BOOKING," + getRequestId() + "," + getTimestamp().format(FMT) + ","
                + getReferenceId() + "," + vat + "," + licensePlate + ","
                + startDate + "," + end + "," + leaseDuration + ","
                + getStatus();
    }
}
