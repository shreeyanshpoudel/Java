package com.hallsymphony.service;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.booking.BookingStatus;
import java.util.*;

public class ReportService {
    private final BookingService bookingService;

    public ReportService(BookingService bookingService) { this.bookingService = bookingService; }

    public double calculateWeeklySales(String weekStart, String weekEnd) {
        return sumSales(weekStart, weekEnd);
    }

    public double calculateMonthlySales(int year, int month) {
        String start = String.format("%04d-%02d-01 00:00", year, month);
        String end   = String.format("%04d-%02d-31 23:59", year, month);
        return sumSales(start, end);
    }

    public double calculateYearlySales(int year) {
        String start = year + "-01-01 00:00";
        String end   = year + "-12-31 23:59";
        return sumSales(start, end);
    }

    public Map<String, Double> getMonthlySalesMap(int year) {
        Map<String, Double> map = new LinkedHashMap<>();
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        for (int m = 1; m <= 12; m++)
            map.put(months[m-1], calculateMonthlySales(year, m));
        return map;
    }

    public int getTotalBookings()     { return bookingService.getAllBookings().size(); }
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
                    && b.getBookingDate().compareTo(start.substring(0,10)) >= 0
                    && b.getBookingDate().compareTo(end.substring(0,10)) <= 0)
                total += b.getTotalAmount();
        }
        return total;
    }
}
