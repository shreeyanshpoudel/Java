package com.hallsymphony.model.hall;

public class BanquetHall extends Hall {

    public BanquetHall(String hallId, String hallName, int capacity, double ratePerHour, String status) {
        super(hallId, hallName, capacity, ratePerHour, status);
    }

    public BanquetHall(String hallId, String hallName, String status) {
        super(hallId, hallName, 300, 100.0, status);
    }

    @Override
    public String getHallType() {
        return "Banquet Hall";
    }

    @Override
    public String getHallDetails() {
        return String.format("[Banquet Hall] ID: %s | Name: %s | Capacity: %d | Rate: RM%.2f/hr | Status: %s",
                hallId, hallName, capacity, ratePerHour, status);
    }
}
