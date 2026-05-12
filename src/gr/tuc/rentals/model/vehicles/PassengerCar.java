package gr.tuc.rentals.model.vehicles;

import gr.tuc.rentals.model.enums.VehicleCategory;

public class PassengerCar extends Vehicle {

    public PassengerCar(String licensePlate, VehicleCategory category) {
        super(licensePlate, category);
    }

    public PassengerCar(String licensePlate, VehicleCategory category, boolean available) {
        super(licensePlate, category, available);
    }

    @Override
    public double getRentalRate() { return getCategory().getDailyRate(); }

    @Override
    public String getType() { return "CAR"; }

    @Override
    public String toCSV() {
        return "CAR," + getLicensePlate() + "," + getCategory() + "," + isAvailable();
    }

    @Override
    public String toString() {
        return "[CAR] " + getLicensePlate() + " (" + getCategory() + ") - "
                + getRentalRate() + " EUR/day - " + (isAvailable() ? "Available" : "Rented");
    }
}
