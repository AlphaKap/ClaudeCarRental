package gr.tuc.rentals.model.users;

public class Individual extends Customer {

    public Individual(String username, String password, String name, String vat) {
        super(username, password, name, vat);
    }

    @Override
    public String getRole() { return "INDIVIDUAL"; }

    @Override
    public String toCSV() {
        return "INDIVIDUAL," + getUsername() + "," + getPassword() + "," + getName() + "," + getVat();
    }
}
