package com.hallsymphony.model.booking;

public enum BookingStatus {
    PENDING, CONFIRMED, CANCELLED, COMPLETED;

    public static BookingStatus fromString(String s) {
        try { return BookingStatus.valueOf(s.toUpperCase()); }
        catch (Exception e) { return PENDING; }
    }
}
