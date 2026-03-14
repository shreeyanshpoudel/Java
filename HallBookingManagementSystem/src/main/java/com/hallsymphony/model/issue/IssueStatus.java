package com.hallsymphony.model.issue;

public enum IssueStatus {
    IN_PROGRESS, DONE, CLOSED, CANCELLED;

    public static IssueStatus fromString(String s) {
        try { return IssueStatus.valueOf(s.toUpperCase().replace(" ", "_")); }
        catch (Exception e) { return IN_PROGRESS; }
    }

    public String display() {
        switch (this) {
            case IN_PROGRESS: return "In Progress";
            case DONE:        return "Done";
            case CLOSED:      return "Closed";
            case CANCELLED:   return "Cancelled";
            default:          return name();
        }
    }
}
