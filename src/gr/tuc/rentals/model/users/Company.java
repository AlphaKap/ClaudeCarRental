package gr.tuc.rentals.model.users;

public class Company extends Customer {

    public Company(String username, String password, String name, String vat) {
        super(username, password, name, vat);
    }

    @Override
    public String getRole() { return "COMPANY"; }

    @Override
    public String toCSV() {
        return "COMPANY," + getUsername() + "," + getPassword() + "," + getName() + "," + getVat();
    }
}
