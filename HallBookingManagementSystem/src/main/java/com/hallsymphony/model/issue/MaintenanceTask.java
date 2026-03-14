package com.hallsymphony.model.issue;

public class MaintenanceTask {

    private String taskId;
    private String hallId;
    private String schedulerId;
    private String startDateTime;
    private String endDateTime;
    private String remarks;
    private String status; // Active, Cancelled

    public MaintenanceTask(String taskId, String hallId, String schedulerId,
                           String startDateTime, String endDateTime,
                           String remarks, String status) {
        this.taskId = taskId;
        this.hallId = hallId;
        this.schedulerId = schedulerId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.remarks = remarks;
        this.status = status;
    }

    public void assignTask(String schedulerId) {
        this.schedulerId = schedulerId;
    }

    public void updateTaskStatus(String status) {
        this.status = status;
    }

    public void completeTask() {
        this.status = "Completed";
    }

    // Getters
    public String getTaskId()          { return taskId; }
    public String getHallId()          { return hallId; }
    public String getSchedulerId()     { return schedulerId; }
    public String getStartDateTime()   { return startDateTime; }
    public String getEndDateTime()     { return endDateTime; }
    public String getRemarks()         { return remarks; }
    public String getStatus()          { return status; }

    // Setters
    public void setStartDateTime(String s)  { this.startDateTime = s; }
    public void setEndDateTime(String e)    { this.endDateTime = e; }
    public void setRemarks(String r)        { this.remarks = r; }
    public void setStatus(String s)         { this.status = s; }

    public String toFileString() {
        return taskId + "|" + hallId + "|" + schedulerId + "|" +
               startDateTime + "|" + endDateTime + "|" + remarks + "|" + status;
    }

    public static MaintenanceTask fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        return new MaintenanceTask(p[0], p[1], p[2], p[3], p[4], p[5], p[6]);
    }
}
