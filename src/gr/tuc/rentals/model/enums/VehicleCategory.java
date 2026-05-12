package gr.tuc.rentals.model.enums;

public enum VehicleCategory {
    ECONOMY(30.0, 500.0),
    STANDARD(60.0, 900.0),
    PREMIUM(120.0, 1500.0);

    private final double dailyRate;
    private final double monthlyRate;

    VehicleCategory(double dailyRate, double monthlyRate) {
        this.dailyRate = dailyRate;
        this.monthlyRate = monthlyRate;
    }

    public double getDailyRate()   { return dailyRate; }
    public double getMonthlyRate() { return monthlyRate; }
}
