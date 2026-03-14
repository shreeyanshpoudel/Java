package com.hallsymphony.controller;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.payment.*;
import com.hallsymphony.model.user.Customer;
import com.hallsymphony.service.*;
import com.hallsymphony.util.ValidationUtil;
import java.util.List;

public class CustomerController {
    private final Customer customer;
    private final HallService hallService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final IssueService issueService;

    public CustomerController(Customer customer, HallService hallService,
                               BookingService bookingService, PaymentService paymentService,
                               IssueService issueService) {
        this.customer       = customer;
        this.hallService    = hallService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.issueService   = issueService;
    }

    public Customer getCustomer() { return customer; }

    public List<Hall> handleViewAvailableHalls() { return hallService.getAvailableHalls(); }

    public String handleCreateBooking(String hallId, String start, String end) {
        Hall hall = hallService.getHallById(hallId);
        if (hall == null) return "Hall not found.";
        return bookingService.createBooking(customer.getUserId(), hallId,
                hall.getHallName(), hall.getHallType(), start, end, hall.getRatePerHour());
    }

    public Receipt handlePayment(String bookingId, double amount, String method) {
        Payment payment = paymentService.processPayment(bookingId, customer.getUserId(), amount, method);
        List<Booking> bookings = bookingService.getAllBookings();
        Booking booking = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
        if (booking == null) return null;
        return paymentService.generateReceipt(payment, booking, customer.getFullName());
    }

    public List<Booking> handleViewAllBookings()      { return bookingService.getBookingsByCustomer(customer.getUserId()); }
    public List<Booking> handleViewUpcomingBookings() { return bookingService.getUpcomingBookings(customer.getUserId()); }
    public List<Booking> handleViewPastBookings()     { return bookingService.getPastBookings(customer.getUserId()); }

    public String handleCancelBooking(String bookingId) {
        return bookingService.cancelBooking(bookingId, customer.getUserId());
    }

    public String handleRaiseIssue(String bookingId, String hallId, String description) {
        if (!ValidationUtil.isNotEmpty(description)) return "Description cannot be empty.";
        boolean ok = issueService.createIssue(bookingId, customer.getUserId(), hallId, description);
        return ok ? "SUCCESS" : "Failed to raise issue.";
    }

    public List<Issue> handleViewMyIssues() { return issueService.getIssuesByCustomer(customer.getUserId()); }

    public String handleUpdateProfile(String fullName, String phone, String address) {
        if (!ValidationUtil.isNotEmpty(fullName)) return "Name cannot be empty.";

        return "SUCCESS";
    }
}
