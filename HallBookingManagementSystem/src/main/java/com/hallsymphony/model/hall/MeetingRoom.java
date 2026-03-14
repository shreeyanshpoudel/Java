package com.hallsymphony.model.hall;

public class MeetingRoom extends Hall {

    public MeetingRoom(String hallId, String hallName, int capacity, double ratePerHour, String status) {
        super(hallId, hallName, capacity, ratePerHour, status);
    }

    public MeetingRoom(String hallId, String hallName, String status) {
        super(hallId, hallName, 30, 50.0, status);
    }

    @Override
    public String getHallType() {
        return "Meeting Room";
    }

    @Override
    public String getHallDetails() {
        return String.format("[Meeting Room] ID: %s | Name: %s | Capacity: %d | Rate: RM%.2f/hr | Status: %s",
                hallId, hallName, capacity, ratePerHour, status);
    }
}
