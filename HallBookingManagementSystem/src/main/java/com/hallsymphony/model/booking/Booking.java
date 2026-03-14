package com.hallsymphony.model.booking;

import com.hallsymphony.util.DateTimeUtil;

public class Booking {
    private String bookingId;
    private String customerId;
    private String hallId;
    private String hallName;
    private String hallType;
    private String bookingDate;
    private String startDateTime;
    private String endDateTime;
    private double totalAmount;
    private BookingStatus bookingStatus;

    public Booking(String bookingId, String customerId, String hallId, String hallName,
                   String hallType, String bookingDate, String startDateTime,
                   String endDateTime, double totalAmount, BookingStatus bookingStatus) {
        this.bookingId     = bookingId;
        this.customerId    = customerId;
        this.hallId        = hallId;
        this.hallName      = hallName;
        this.hallType      = hallType;
        this.bookingDate   = bookingDate;
        this.startDateTime = startDateTime;
        this.endDateTime   = endDateTime;
        this.totalAmount   = totalAmount;
        this.bookingStatus = bookingStatus;
    }

    public long calculateDuration() {
        return DateTimeUtil.hoursBetween(startDateTime, endDateTime);
    }

    public boolean isCancellable() {
        return DateTimeUtil.isAtLeastDaysFromNow(startDateTime, 3)
            && bookingStatus == BookingStatus.CONFIRMED;
    }

    public void confirmBooking() { this.bookingStatus = BookingStatus.CONFIRMED; }
    public void cancelBooking()  { this.bookingStatus = BookingStatus.CANCELLED; }

    // Getters
    public String getBookingId()      { return bookingId; }
    public String getCustomerId()     { return customerId; }
    public String getHallId()         { return hallId; }
    public String getHallName()       { return hallName; }
    public String getHallType()       { return hallType; }
    public String getBookingDate()    { return bookingDate; }
    public String getStartDateTime()  { return startDateTime; }
    public String getEndDateTime()    { return endDateTime; }
    public double getTotalAmount()    { return totalAmount; }
    public BookingStatus getBookingStatus() { return bookingStatus; }

    public void setBookingStatus(BookingStatus s) { this.bookingStatus = s; }
    public void setTotalAmount(double a)           { this.totalAmount = a; }

    public String toFileString() {
        return bookingId+"|"+customerId+"|"+hallId+"|"+hallName+"|"+hallType+"|"
              +bookingDate+"|"+startDateTime+"|"+endDateTime+"|"+totalAmount+"|"+bookingStatus.name();
    }

    public static Booking fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 10) return null;
        return new Booking(p[0],p[1],p[2],p[3],p[4],p[5],p[6],p[7],
                Double.parseDouble(p[8]), BookingStatus.fromString(p[9]));
    }
}
