package com.hallsymphony.model.hall;

public class Auditorium extends Hall {

    public Auditorium(String hallId, String hallName, int capacity, double ratePerHour, String status) {
        super(hallId, hallName, capacity, ratePerHour, status);
    }

    // Default constructor with preset capacity and rate
    public Auditorium(String hallId, String hallName, String status) {
        super(hallId, hallName, 1000, 300.0, status);
    }

    @Override
    public String getHallType() {
        return "Auditorium";
    }

    @Override
    public String getHallDetails() {
        return String.format("[Auditorium] ID: %s | Name: %s | Capacity: %d | Rate: RM%.2f/hr | Status: %s",
                hallId, hallName, capacity, ratePerHour, status);
    }
}
