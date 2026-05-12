package gr.tuc.rentals.model.users;

import gr.tuc.rentals.model.wallet.Wallet;

public abstract class Customer extends User {
    private String vat;
    private Wallet wallet;

    public Customer(String username, String password, String name, String vat) {
        super(username, password, name);
        this.vat = vat;
        this.wallet = new Wallet();
    }

    public String getVat()     { return vat; }
    public Wallet getWallet()  { return wallet; }
}
