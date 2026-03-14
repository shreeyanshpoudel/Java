package com.hallsymphony.controller;

import com.hallsymphony.model.issue.*;
import com.hallsymphony.model.user.*;
import com.hallsymphony.service.*;
import com.hallsymphony.util.ValidationUtil;
import java.util.List;
import java.util.Map;

public class ManagerController {
    private final Manager manager;
    private final IssueService issueService;
    private final ReportService reportService;
    private final UserService userService;

    public ManagerController(Manager manager, IssueService issueService,
                             ReportService reportService, UserService userService) {
        this.manager       = manager;
        this.issueService  = issueService;
        this.reportService = reportService;
        this.userService   = userService;
    }

    public Manager getManager() { return manager; }

    public List<Issue> handleViewAllIssues() {
        return issueService.getAllIssues();
    }

    public String handleAssignScheduler(String issueId, String schedulerId) {
        if (!ValidationUtil.isNotEmpty(schedulerId)) return "Please select a scheduler.";
        return issueService.assignIssue(issueId, schedulerId) ? "SUCCESS" : "Issue not found.";
    }

    public String handleUpdateIssueStatus(String issueId, String status, String response) {
        IssueStatus is;
        try { is = IssueStatus.fromString(status); }
        catch (Exception e) { return "Invalid status."; }
        return issueService.updateIssueStatus(issueId, is, response) ? "SUCCESS" : "Issue not found.";
    }

    public double handleMonthlySales(int year, int month) {
        return reportService.calculateMonthlySales(year, month);
    }

    public double handleYearlySales(int year) {
        return reportService.calculateYearlySales(year);
    }

    public Map<String, Double> handleSalesMap(int year) {
        return reportService.getMonthlySalesMap(year);
    }

    // ← ADDED: returns booking count per month
    public Map<String, Integer> handleBookingCountMap(int year) {
        return reportService.getMonthlyBookingCountMap(year);
    }

    public int handleTotalBookings()     { return reportService.getTotalBookings(); }
    public int handleConfirmedBookings() { return reportService.getConfirmedBookings(); }
    public int handleCancelledBookings() { return reportService.getCancelledBookings(); }

    public List<User> handleViewSchedulers() {
        return userService.getUsersByRole("Scheduler");
    }
}