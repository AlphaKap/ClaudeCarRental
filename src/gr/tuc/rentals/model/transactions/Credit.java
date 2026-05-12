package gr.tuc.rentals.model.transactions;

import java.time.LocalDateTime;

public abstract class Credit extends Transaction {
    public Credit(String id, LocalDateTime ts, double amount, String refId, String contractId, String noticeId) {
        super(id, ts, amount, refId, contractId, noticeId);
    }

    @Override
    public boolean isCharge() { return false; }
}
