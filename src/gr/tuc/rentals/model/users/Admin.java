package gr.tuc.rentals.model.users;

public class Admin extends User {

    public Admin(String username, String password, String name) {
        super(username, password, name);
    }

    @Override
    public String getRole() { return "ADMIN"; }

    @Override
    public String toCSV() {
        return "ADMIN," + getUsername() + "," + getPassword() + "," + getName() + ",";
    }
}
