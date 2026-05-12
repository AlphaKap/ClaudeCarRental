package gr.tuc.rentals.model.vehicles;

import gr.tuc.rentals.model.enums.VehicleCategory;
import gr.tuc.rentals.storage.Storable;

public abstract class Vehicle implements Storable {
    private String licensePlate;
    private VehicleCategory category;
    private boolean available;

    public Vehicle(String licensePlate, VehicleCategory category) {
        this.licensePlate = licensePlate;
        this.category = category;
        this.available = true;
    }

    public Vehicle(String licensePlate, VehicleCategory category, boolean available) {
        this.licensePlate = licensePlate;
        this.category = category;
        this.available = available;
    }

    public String getLicensePlate()  { return licensePlate; }
    public VehicleCategory getCategory() { return category; }
    public boolean isAvailable()     { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String getId() { return licensePlate; }

    public abstract double getRentalRate();
    public abstract String getType();
}
