package gr.tuc.rentals.managers;

import gr.tuc.rentals.SystemClock;
import gr.tuc.rentals.model.transactions.*;
import gr.tuc.rentals.model.users.Customer;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

public class TransactionManager {
    private final StatementManager statementManager;
    private final AtomicInteger counter = new AtomicInteger(0);

    public TransactionManager(StatementManager statementManager) {
        this.statementManager = statementManager;
    }

    private String nextId() {
        return String.format("TXN-%04d", counter.incrementAndGet());
    }

    private LocalDateTime now() {
        return LocalDateTime.of(SystemClock.getCurrentDate(), LocalTime.now());
    }

    public RentalCharge chargeRental(Customer customer, double amount,
                                      String referenceId, String contractId) {
        RentalCharge txn = new RentalCharge(nextId(), now(), amount, referenceId, contractId);
        customer.getWallet().charge(amount);
        statementManager.createStatement(customer, txn, contractId, "");
        return txn;
    }

    public OverdueCharge chargeOverdue(Customer customer, double amount,
                                        String referenceId, String contractId) {
        OverdueCharge txn = new OverdueCharge(nextId(), now(), amount, referenceId, contractId);
        customer.getWallet().charge(amount);
        statementManager.createStatement(customer, txn, contractId, "");
        return txn;
    }

    public FineCharge chargeFine(Customer customer, double amount,
                                  String referenceId, String noticeId) {
        FineCharge txn = new FineCharge(nextId(), now(), amount, referenceId, noticeId);
        customer.getWallet().charge(amount);
        statementManager.createStatement(customer, txn, "", noticeId);
        return txn;
    }

    public CustomerPayment creditPayment(Customer customer, double amount, String referenceId) {
        CustomerPayment txn = new CustomerPayment(nextId(), now(), amount, referenceId);
        customer.getWallet().credit(amount);
        statementManager.createStatement(customer, txn, "", "");
        return txn;
    }

    public ContractRefund creditRefund(Customer customer, double amount,
                                        String referenceId, String contractId) {
        ContractRefund txn = new ContractRefund(nextId(), now(), amount, referenceId, contractId);
        customer.getWallet().credit(amount);
        statementManager.createStatement(customer, txn, contractId, "");
        return txn;
    }
}
