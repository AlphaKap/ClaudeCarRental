package gr.tuc.rentals;

import java.time.LocalDate;

public class SystemClock {
    private static LocalDate currentDate = LocalDate.now();

    public static LocalDate getCurrentDate() { return currentDate; }

    public static void setCurrentDate(LocalDate date) { currentDate = date; }

    public static void advanceOneDay() { currentDate = currentDate.plusDays(1); }
}
