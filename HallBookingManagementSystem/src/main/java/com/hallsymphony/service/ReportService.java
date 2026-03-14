package com.hallsymphony.service;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.booking.BookingStatus;
import java.util.*;

public class ReportService {
    private final BookingService bookingService;

    public ReportService(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public double calculateMonthlySales(int year, int month) {
        String start = String.format("%04d-%02d-01 00:00", year, month);
        String end   = String.format("%04d-%02d-31 23:59", year, month);
        return sumSales(start, end);
    }

    public double calculateYearlySales(int year) {
        return sumSales(year + "-01-01 00:00", year + "-12-31 23:59");
    }

    // ← ADDED: counts confirmed bookings for one month
    public int getMonthlyBookingCount(int year, int month) {
        String start = String.format("%04d-%02d-01", year, month);
        String end   = String.format("%04d-%02d-31", year, month);
        int count = 0;
        for (Booking b : bookingService.getAllBookings()) {
            if (b.getBookingStatus() == BookingStatus.CONFIRMED
                    && b.getBookingDate().compareTo(start) >= 0
                    && b.getBookingDate().compareTo(end) <= 0)
                count++;
        }
        return count;
    }

    public Map<String, Double> getMonthlySalesMap(int year) {
        Map<String, Double> map = new LinkedHashMap<>();
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"};
        for (int m = 1; m <= 12; m++)
            map.put(months[m - 1], calculateMonthlySales(year, m));
        return map;
    }

    // ← ADDED: returns booking count for all 12 months
    public Map<String, Integer> getMonthlyBookingCountMap(int year) {
        Map<String, Integer> map = new LinkedHashMap<>();
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"};
        for (int m = 1; m <= 12; m++)
            map.put(months[m - 1], getMonthlyBookingCount(year, m));
        return map;
    }

    public int getTotalBookings() {
        return bookingService.getAllBookings().size();
    }

    public int getConfirmedBookings() {
        int count = 0;
        for (Booking b : bookingService.getAllBookings())
            if (b.getBookingStatus() == BookingStatus.CONFIRMED) count++;
        return count;
    }

    public int getCancelledBookings() {
        int count = 0;
        for (Booking b : bookingService.getAllBookings())
            if (b.getBookingStatus() == BookingStatus.CANCELLED) count++;
        return count;
    }

    private double sumSales(String start, String end) {
        double total = 0;
        for (Booking b : bookingService.getAllBookings()) {
            if (b.getBookingStatus() == BookingStatus.CONFIRMED
                    && b.getBookingDate().compareTo(start.substring(0, 10)) >= 0
                    && b.getBookingDate().compareTo(end.substring(0, 10)) <= 0)
                total += b.getTotalAmount();
        }
        return total;
    }
}