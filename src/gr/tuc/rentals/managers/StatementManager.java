package gr.tuc.rentals.managers;

import gr.tuc.rentals.model.statements.Statement;
import gr.tuc.rentals.model.transactions.Transaction;
import gr.tuc.rentals.model.users.Customer;
import gr.tuc.rentals.storage.StorageManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class StatementManager {
    private static final String COMPANY_NAME = "TUC Rentals Inc.";
    private final StorageManager storageManager;
    private final Map<String, List<Statement>> cache = new HashMap<>();
    private final AtomicInteger counter = new AtomicInteger(0);

    public StatementManager(StorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public Statement createStatement(Customer customer, Transaction transaction,
                                     String contractId, String noticeId) {
        String id = String.format("STM-%04d", counter.incrementAndGet());
        String creator = transaction.isCharge() ? COMPANY_NAME : customer.getName();
        Statement stmt = new Statement(
                id,
                transaction.getTimestamp(),
                transaction.getType(),
                creator,
                transaction.getAmount(),
                transaction.getDescription(),
                contractId,
                noticeId,
                customer.getVat()
        );
        // append to in-memory cache
        cache.computeIfAbsent(customer.getVat(), k -> new ArrayList<>()).add(stmt);
        // persist immediately
        storageManager.appendStatement(stmt);
        return stmt;
    }

    public List<Statement> getStatements(String vat) {
        if (!cache.containsKey(vat)) {
            cache.put(vat, new ArrayList<>(storageManager.loadStatements(vat)));
            // update counter from loaded IDs
            for (Statement s : cache.get(vat)) {
                try {
                    int num = Integer.parseInt(s.getStatementId().replace("STM-", ""));
                    if (num > counter.get()) counter.set(num);
                } catch (NumberFormatException ignored) {}
            }
        }
        return cache.get(vat);
    }

    public void loadAllStatements(List<Customer> customers) {
        for (Customer c : customers) {
            getStatements(c.getVat()); // triggers load
        }
        rebuildWalletBalances(customers);
    }

    /** Reconstruct wallet balances from statement history */
    public void rebuildWalletBalances(List<Customer> customers) {
        for (Customer c : customers) {
            double balance = 0.0;
            for (Statement s : getStatements(c.getVat())) {
                switch (s.getType()) {
                    case "RENTAL_CHARGE":
                    case "OVERDUE_CHARGE":
                    case "FINE_CHARGE":
                        balance += s.getAmount();
                        break;
                    case "CUSTOMER_PAYMENT":
                    case "CONTRACT_REFUND":
                        balance -= s.getAmount();
                        break;
                }
            }
            // Reset wallet to reconstructed balance
            c.getWallet().credit(c.getWallet().getBalance()); // zero it out
            c.getWallet().charge(balance);
        }
    }
}
