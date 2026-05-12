package gr.tuc.rentals.managers;

import gr.tuc.rentals.model.vehicles.*;
import gr.tuc.rentals.storage.StorableList;
import gr.tuc.rentals.storage.StorageManager;

import java.util.ArrayList;
import java.util.List;

public class VehicleManager {
    private final StorageManager storageManager;
    private final StorableList<Vehicle> vehicles = new StorableList<>();

    public VehicleManager(StorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void load() {
        for (Vehicle v : storageManager.loadVehicles()) vehicles.add(v);
    }

    public void save() {
        storageManager.saveVehicles(vehicles.getAll());
    }

    public void addVehicle(Vehicle v) {
        vehicles.add(v);
        save();
    }

    public Vehicle findByPlate(String plate) {
        return vehicles.findById(plate);
    }

    public List<PassengerCar> getAvailableCars() {
        List<PassengerCar> result = new ArrayList<>();
        for (Vehicle v : vehicles) {
            if (v instanceof PassengerCar && v.isAvailable())
                result.add((PassengerCar) v);
        }
        return result;
    }

    public List<CommercialVan> getAvailableVans() {
        List<CommercialVan> result = new ArrayList<>();
        for (Vehicle v : vehicles) {
            if (v instanceof CommercialVan && v.isAvailable())
                result.add((CommercialVan) v);
        }
        return result;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicles.getAll();
    }

    public void setAvailable(String plate, boolean available) {
        Vehicle v = findByPlate(plate);
        if (v != null) {
            v.setAvailable(available);
            save();
        }
    }
}
