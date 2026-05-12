package gr.tuc.rentals.model.transactions;

import java.time.LocalDateTime;

public class FineCharge extends Charge {
    public FineCharge(String id, LocalDateTime ts, double amount, String refId, String noticeId) {
        super(id, ts, amount, refId, "", noticeId);
    }

    @Override
    public String getType() { return "FINE_CHARGE"; }

    @Override
    public String getDescription() {
        return String.format("Traffic fine (notice %s): %.2f EUR", getNoticeId(), getAmount());
    }

    @Override
    public String toCSV() {
        return getType() + "," + getTransactionId() + "," + getTimestamp() + ","
                + getAmount() + "," + getReferenceId() + ",," + getNoticeId();
    }
}
