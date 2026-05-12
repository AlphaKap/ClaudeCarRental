package gr.tuc.rentals.model.users;

import gr.tuc.rentals.storage.Storable;

public abstract class User implements Storable {
    private String username;
    private String password;
    private String name;

    public User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName()     { return name; }

    public boolean authenticate(String pwd) {
        return this.password.equals(pwd);
    }

    @Override
    public String getId() { return username; }

    public abstract String getRole();
}
