package gr.tuc.rentals.model.wallet;

public class Wallet {
    private double balance; // positive = customer owes money

    public Wallet() { this.balance = 0.0; }

    public Wallet(double balance) { this.balance = balance; }

    public double getBalance() { return balance; }

    public void charge(double amount)  { balance += amount; }

    public void credit(double amount)  { balance -= amount; }

    @Override
    public String toString() {
        return String.format("%.2f EUR", balance);
    }
}
