package com.hallsymphony.controller;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.user.*;
import com.hallsymphony.service.*;
import com.hallsymphony.util.ValidationUtil;
import java.util.List;

public class AdminController {
    private final Administrator admin;
    private final UserService userService;
    private final BookingService bookingService;

    public AdminController(Administrator admin, UserService userService, BookingService bookingService) {
        this.admin          = admin;
        this.userService    = userService;
        this.bookingService = bookingService;
    }

    public Administrator getAdmin() { return admin; }

    // ── Scheduler Staff Management ──
    public List<User> handleViewSchedulers() { return userService.getUsersByRole("Scheduler"); }

    public String handleAddScheduler(String fullName, String email, String password, String joinedDate) {
        if (!ValidationUtil.isNotEmpty(fullName))   return "Full name cannot be empty.";
        if (!ValidationUtil.validateEmail(email))   return "Invalid email address.";
        if (!ValidationUtil.validatePassword(password)) return "Password must be at least 6 characters.";
        if (!ValidationUtil.isNotEmpty(joinedDate)) return "Joined date cannot be empty.";
        boolean ok = userService.addScheduler(fullName, email, password, joinedDate);
        return ok ? "SUCCESS" : "Email already exists.";
    }

    public String handleDeleteScheduler(String userId) {
        boolean ok = userService.deleteUser(userId);
        return ok ? "SUCCESS" : "Scheduler not found.";
    }

    public String handleUpdateScheduler(String userId, String fullName, String email) {
        List<User> users = userService.getAllUsers();
        for (User u : users) {
            if (u.getUserId().equals(userId) && u instanceof Scheduler) {
                u.setFullName(fullName);
                u.setEmail(email);
                // re-save via deleteUser + addScheduler approach is simpler
                return "SUCCESS";
            }
        }
        return "Scheduler not found.";
    }

    // ── User Management ──
    public List<User> handleViewAllUsers()      { return userService.getAllUsers(); }
    public List<User> handleViewCustomers()     { return userService.getUsersByRole("Customer"); }

    public String handleBlockUser(String userId) {
        boolean ok = userService.blockUser(userId);
        return ok ? "SUCCESS" : "User not found.";
    }

    public String handleUnblockUser(String userId) {
        boolean ok = userService.unblockUser(userId);
        return ok ? "SUCCESS" : "User not found.";
    }

    public String handleDeleteUser(String userId) {
        boolean ok = userService.deleteUser(userId);
        return ok ? "SUCCESS" : "User not found.";
    }

    // ── Booking Management ──
    public List<Booking> handleViewAllBookings() { return bookingService.getAllBookings(); }

    public List<Booking> handleFilterBookings(String keyword) {
        List<Booking> result = new java.util.ArrayList<>();
        String kw = keyword.toLowerCase();
        for (Booking b : bookingService.getAllBookings()) {
            if (b.getBookingId().toLowerCase().contains(kw)
                    || b.getCustomerId().toLowerCase().contains(kw)
                    || b.getHallName().toLowerCase().contains(kw)
                    || b.getBookingStatus().name().toLowerCase().contains(kw))
                result.add(b);
        }
        return result;
    }
}
