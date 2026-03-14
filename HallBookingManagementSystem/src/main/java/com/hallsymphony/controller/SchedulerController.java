package com.hallsymphony.controller;

import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.issue.MaintenanceTask;
import com.hallsymphony.model.user.Scheduler;
import com.hallsymphony.service.*;
import com.hallsymphony.util.ValidationUtil;
import java.util.List;

public class SchedulerController {

    private final Scheduler scheduler;
    private final HallService hallService;
    private final MaintenanceService maintenanceService;
    private final BookingService bookingService;

    public SchedulerController(Scheduler scheduler, HallService hallService,
                               MaintenanceService maintenanceService, BookingService bookingService) {
        this.scheduler          = scheduler;
        this.hallService        = hallService;
        this.maintenanceService = maintenanceService;
        this.bookingService     = bookingService;
    }

    public Scheduler getScheduler() { return scheduler; }

    // Hall Management
    public List<Hall> handleViewHalls() { return hallService.getAllHalls(); }

    public List<Hall> handleFilterHalls(String keyword, String type) {
        return hallService.filterHalls(keyword, type);
    }

    public String handleAddHall(String name, String type, String capacityStr, String rateStr, String status) {
        if (!ValidationUtil.isNotEmpty(name))           return "Hall name cannot be empty.";
        if (!ValidationUtil.isPositiveInt(capacityStr)) return "Capacity must be a positive integer.";
        if (!ValidationUtil.isPositiveDouble(rateStr))  return "Rate must be a positive number.";
        int capacity = Integer.parseInt(capacityStr);
        double rate  = Double.parseDouble(rateStr);
        return hallService.addHall(name, type, capacity, rate, status) ? "SUCCESS" : "Failed. Invalid hall type.";
    }

    public String handleUpdateHall(String hallId, String name, String type,
                                   String capacityStr, String rateStr, String status) {
        if (!ValidationUtil.isNotEmpty(name))           return "Hall name cannot be empty.";
        if (!ValidationUtil.isPositiveInt(capacityStr)) return "Capacity must be a positive integer.";
        if (!ValidationUtil.isPositiveDouble(rateStr))  return "Rate must be a positive number.";
        int capacity = Integer.parseInt(capacityStr);
        double rate  = Double.parseDouble(rateStr);
        return hallService.updateHall(hallId, name, type, capacity, rate, status) ? "SUCCESS" : "Hall not found.";
    }

    public String handleDeleteHall(String hallId) {
        return hallService.deleteHall(hallId) ? "SUCCESS" : "Hall not found.";
    }

    // Bookings — used to show booked status in hall table
    public List<Booking> handleViewBookings() {
        return bookingService.getAllBookings();
    }

    // Maintenance
    public List<MaintenanceTask> handleViewMaintenance() { return maintenanceService.getAllTasks(); }

    public List<MaintenanceTask> handleViewMaintenanceByHall(String hallId) {
        return maintenanceService.getTasksByHall(hallId);
    }

    public String handleAddMaintenance(String hallId, String start, String end, String remarks) {
        if (!ValidationUtil.validateDateTime(start)) return "Start format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateTime(end))   return "End format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateRange(start, end)) return "End must be after start.";
        return maintenanceService.addTask(hallId, scheduler.getStaffId(), start, end, remarks) ? "SUCCESS" : "Failed.";
    }

    public String handleUpdateMaintenance(String taskId, String start, String end, String remarks) {
        if (!ValidationUtil.validateDateTime(start)) return "Start format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateTime(end))   return "End format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateRange(start, end)) return "End must be after start.";
        return maintenanceService.updateTask(taskId, start, end, remarks) ? "SUCCESS" : "Task not found.";
    }

    public String handleCancelMaintenance(String taskId) {
        return maintenanceService.cancelTask(taskId) ? "SUCCESS" : "Task not found.";
    }
}