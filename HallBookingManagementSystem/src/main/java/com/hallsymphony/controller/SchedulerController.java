package com.hallsymphony.controller;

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

    public SchedulerController(Scheduler scheduler, HallService hallService, MaintenanceService maintenanceService) {
        this.scheduler = scheduler;
        this.hallService = hallService;
        this.maintenanceService = maintenanceService;
    }

    public List<Hall> handleViewHalls() {
        return hallService.getAllHalls();
    }

    public List<Hall> handleFilterHalls(String keyword, String type) {
        return hallService.filterHalls(keyword, type);
    }

    public String handleAddHall(String name, String type, String capacityStr, String rateStr, String status) {
        if (!ValidationUtil.isNotEmpty(name))          return "Hall name cannot be empty.";
        if (!ValidationUtil.isPositiveInt(capacityStr)) return "Capacity must be a positive integer.";
        if (!ValidationUtil.isPositiveDouble(rateStr))  return "Rate must be a positive number.";

        int capacity   = Integer.parseInt(capacityStr);
        double rate    = Double.parseDouble(rateStr);
        boolean result = hallService.addHall(name, type, capacity, rate, status);
        return result ? "SUCCESS" : "Failed to add hall. Invalid hall type.";
    }

    public String handleUpdateHall(String hallId, String name, String type, String capacityStr, String rateStr, String status) {
        if (!ValidationUtil.isNotEmpty(name))          return "Hall name cannot be empty.";
        if (!ValidationUtil.isPositiveInt(capacityStr)) return "Capacity must be a positive integer.";
        if (!ValidationUtil.isPositiveDouble(rateStr))  return "Rate must be a positive number.";

        int capacity   = Integer.parseInt(capacityStr);
        double rate    = Double.parseDouble(rateStr);
        boolean result = hallService.updateHall(hallId, name, type, capacity, rate, status);
        return result ? "SUCCESS" : "Hall not found.";
    }

    public String handleDeleteHall(String hallId) {
        boolean result = hallService.deleteHall(hallId);
        return result ? "SUCCESS" : "Hall not found.";
    }


    public List<MaintenanceTask> handleViewMaintenance() {
        return maintenanceService.getAllTasks();
    }

    public List<MaintenanceTask> handleViewMaintenanceByHall(String hallId) {
        return maintenanceService.getTasksByHall(hallId);
    }

    public String handleAddMaintenance(String hallId, String start, String end, String remarks) {
        if (!ValidationUtil.validateDateTime(start)) return "Start date/time format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateTime(end))   return "End date/time format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateRange(start, end)) return "End date/time must be after start.";

        boolean result = maintenanceService.addTask(hallId, scheduler.getStaffId(), start, end, remarks);
        return result ? "SUCCESS" : "Failed to schedule maintenance.";
    }

    public String handleUpdateMaintenance(String taskId, String start, String end, String remarks) {
        if (!ValidationUtil.validateDateTime(start)) return "Start date/time format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateTime(end))   return "End date/time format must be YYYY-MM-DD HH:MM.";
        if (!ValidationUtil.validateDateRange(start, end)) return "End date/time must be after start.";

        boolean result = maintenanceService.updateTask(taskId, start, end, remarks);
        return result ? "SUCCESS" : "Task not found.";
    }

    public String handleCancelMaintenance(String taskId) {
        boolean result = maintenanceService.cancelTask(taskId);
        return result ? "SUCCESS" : "Task not found.";
    }

    public Scheduler getScheduler() {
        return scheduler;
    }
}
