package gr.tuc.rentals.model.transactions;

import java.time.LocalDateTime;

public abstract class Charge extends Transaction {
    public Charge(String id, LocalDateTime ts, double amount, String refId, String contractId, String noticeId) {
        super(id, ts, amount, refId, contractId, noticeId);
    }

    @Override
    public boolean isCharge() { return true; }
}
