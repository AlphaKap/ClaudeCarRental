package gr.tuc.rentals.model.vehicles;

import gr.tuc.rentals.model.enums.VehicleCategory;

public class CommercialVan extends Vehicle {

    public CommercialVan(String licensePlate, VehicleCategory category) {
        super(licensePlate, category);
    }

    public CommercialVan(String licensePlate, VehicleCategory category, boolean available) {
        super(licensePlate, category, available);
    }

    @Override
    public double getRentalRate() { return getCategory().getMonthlyRate(); }

    @Override
    public String getType() { return "VAN"; }

    @Override
    public String toCSV() {
        return "VAN," + getLicensePlate() + "," + getCategory() + "," + isAvailable();
    }

    @Override
    public String toString() {
        return "[VAN] " + getLicensePlate() + " (" + getCategory() + ") - "
                + getRentalRate() + " EUR/month - " + (isAvailable() ? "Available" : "Leased");
    }
}
