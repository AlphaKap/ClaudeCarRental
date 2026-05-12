package gr.tuc.rentals.managers;

import gr.tuc.rentals.model.users.*;
import gr.tuc.rentals.storage.StorableList;
import gr.tuc.rentals.storage.StorageManager;

import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private final StorageManager storageManager;
    private final StorableList<User> users = new StorableList<>();

    public UserManager(StorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void load() {
        for (User u : storageManager.loadUsers()) users.add(u);
    }

    public void save() {
        storageManager.saveUsers(users.getAll());
    }

    public User authenticate(String username, String password) {
        User u = users.findById(username);
        if (u != null && u.authenticate(password)) return u;
        return null;
    }

    public void addUser(User user) {
        users.add(user);
        save();
    }

    public Customer findByVat(String vat) {
        for (User u : users) {
            if (u instanceof Customer && ((Customer) u).getVat().equals(vat))
                return (Customer) u;
        }
        return null;
    }

    public List<Customer> getAllCustomers() {
        List<Customer> result = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Customer) result.add((Customer) u);
        }
        return result;
    }

    public List<User> getAllUsers() {
        return users.getAll();
    }
}
