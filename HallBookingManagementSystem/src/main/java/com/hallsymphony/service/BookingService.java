package com.hallsymphony.service;

import com.hallsymphony.model.booking.*;
import com.hallsymphony.util.*;
import java.util.*;

public class BookingService {
    private final String bookingsFile;

    public BookingService(String bookingsFile) { this.bookingsFile = bookingsFile; }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        for (String line : FileHandler.readFromFile(bookingsFile)) {
            Booking b = Booking.fromFileString(line);
            if (b != null) list.add(b);
        }
        return list;
    }

    public List<Booking> getBookingsByCustomer(String customerId) {
        List<Booking> list = new ArrayList<>();
        for (Booking b : getAllBookings()) if (b.getCustomerId().equals(customerId)) list.add(b);
        return list;
    }

    public List<Booking> getUpcomingBookings(String customerId) {
        List<Booking> list = new ArrayList<>();
        String now = DateTimeUtil.now();
        for (Booking b : getBookingsByCustomer(customerId))
            if (b.getStartDateTime().compareTo(now) > 0 && b.getBookingStatus() == BookingStatus.CONFIRMED)
                list.add(b);
        return list;
    }

    public List<Booking> getPastBookings(String customerId) {
        List<Booking> list = new ArrayList<>();
        String now = DateTimeUtil.now();
        for (Booking b : getBookingsByCustomer(customerId))
            if (b.getStartDateTime().compareTo(now) <= 0) list.add(b);
        return list;
    }

    public String createBooking(String customerId, String hallId, String hallName,
                                 String hallType, String start, String end, double ratePerHour) {
        if (!ValidationUtil.validateDateTime(start) || !ValidationUtil.validateDateTime(end))
            return "Invalid date/time format. Use YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateRange(start, end))
            return "End time must be after start time.";
        if (!DateTimeUtil.isFuture(start))
            return "Booking date must be in the future.";
        if (!DateTimeUtil.isWithinBusinessHours(start) || !DateTimeUtil.isWithinBusinessHours(end))
            return "Booking must be within business hours (08:00 - 18:00).";


        for (Booking b : getAllBookings()) {
            if (b.getHallId().equals(hallId) && b.getBookingStatus() == BookingStatus.CONFIRMED) {
                TimeSlot existing = new TimeSlot(b.getStartDateTime(), b.getEndDateTime(), "");
                TimeSlot requested = new TimeSlot(start, end, "");
                if (requested.overlaps(existing)) return "Hall is already booked for that time slot.";
            }
        }

        long hours = DateTimeUtil.hoursBetween(start, end);
        double total = ratePerHour * hours;
        String id = IdGenerator.generateBookingId(bookingsFile);
        String date = DateTimeUtil.now().substring(0, 10);
        Booking booking = new Booking(id, customerId, hallId, hallName, hallType, date, start, end, total, BookingStatus.CONFIRMED);
        FileHandler.appendRecord(bookingsFile, booking.toFileString());
        return "SUCCESS:" + id + ":" + total;
    }

    public String cancelBooking(String bookingId, String customerId) {
        List<Booking> bookings = getAllBookings();
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId) && b.getCustomerId().equals(customerId)) {
                if (!b.isCancellable()) return "Cannot cancel. Must be at least 3 days before booking date.";
                b.cancelBooking();
                saveAll(bookings);
                return "SUCCESS";
            }
        }
        return "Booking not found.";
    }

    private void saveAll(List<Booking> bookings) {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) lines.add(b.toFileString());
        FileHandler.writeToFile(bookingsFile, lines);
    }
}
