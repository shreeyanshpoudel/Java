package com.hallsymphony.model.hall;

public abstract class Hall {

    protected String hallId;
    protected String hallName;
    protected int capacity;
    protected double ratePerHour;
    protected String status; // Available, Unavailable

    public Hall(String hallId, String hallName, int capacity, double ratePerHour, String status) {
        this.hallId = hallId;
        this.hallName = hallName;
        this.capacity = capacity;
        this.ratePerHour = ratePerHour;
        this.status = status;
    }

    // Abstract methods
    public abstract String getHallType();
    public abstract String getHallDetails();

    public double calculateCost(long hours) {
        return ratePerHour * hours;
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    // Getters
    public String getHallId()       { return hallId; }
    public String getHallName()     { return hallName; }
    public int getCapacity()        { return capacity; }
    public double getRatePerHour()  { return ratePerHour; }
    public String getStatus()       { return status; }

    // Setters
    public void setHallName(String hallName)       { this.hallName = hallName; }
    public void setCapacity(int capacity)          { this.capacity = capacity; }
    public void setRatePerHour(double rate)        { this.ratePerHour = rate; }
    public void setStatus(String status)           { this.status = status; }

    public String toFileString() {
        return hallId + "|" + hallName + "|" + getHallType() + "|" + capacity + "|" + ratePerHour + "|" + status;
    }

    public static Hall fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length < 6) return null;
        String id = p[0], name = p[1], type = p[2];
        int cap = Integer.parseInt(p[3]);
        double rate = Double.parseDouble(p[4]);
        String stat = p[5];
        switch (type) {
            case "Auditorium":   return new Auditorium(id, name, cap, rate, stat);
            case "Banquet Hall": return new BanquetHall(id, name, cap, rate, stat);
            case "Meeting Room": return new MeetingRoom(id, name, cap, rate, stat);
            default:             return null;
        }
    }

    @Override
    public String toString() {
        return hallId + " - " + hallName + " (" + getHallType() + ")";
    }
}
