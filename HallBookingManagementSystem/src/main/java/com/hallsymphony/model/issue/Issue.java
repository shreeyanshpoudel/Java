package com.hallsymphony.model.issue;

public class Issue {
    private String issueId;
    private String bookingId;
    private String customerId;
    private String hallId;
    private String description;
    private String raisedDate;
    private IssueStatus issueStatus;
    private String assignedSchedulerId;
    private String managerResponse;

    public Issue(String issueId, String bookingId, String customerId, String hallId,
                 String description, String raisedDate, IssueStatus issueStatus,
                 String assignedSchedulerId, String managerResponse) {
        this.issueId             = issueId;
        this.bookingId           = bookingId;
        this.customerId          = customerId;
        this.hallId              = hallId;
        this.description         = description;
        this.raisedDate          = raisedDate;
        this.issueStatus         = issueStatus;
        this.assignedSchedulerId = assignedSchedulerId;
        this.managerResponse     = managerResponse;
    }

    public void updateStatus(IssueStatus status) { this.issueStatus = status; }
    public void closeIssue() { this.issueStatus = IssueStatus.CLOSED; }

    // Getters
    public String getIssueId()              { return issueId; }
    public String getBookingId()            { return bookingId; }
    public String getCustomerId()           { return customerId; }
    public String getHallId()               { return hallId; }
    public String getDescription()          { return description; }
    public String getRaisedDate()           { return raisedDate; }
    public IssueStatus getIssueStatus()     { return issueStatus; }
    public String getAssignedSchedulerId()  { return assignedSchedulerId; }
    public String getManagerResponse()      { return managerResponse; }

    public void setIssueStatus(IssueStatus s)         { this.issueStatus = s; }
    public void setAssignedSchedulerId(String id)     { this.assignedSchedulerId = id; }
    public void setManagerResponse(String r)          { this.managerResponse = r; }

    public String toFileString() {
        return issueId+"|"+bookingId+"|"+customerId+"|"+hallId+"|"+description+"|"
              +raisedDate+"|"+issueStatus.name()+"|"+assignedSchedulerId+"|"+managerResponse;
    }

    public static Issue fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 9) return null;
        return new Issue(p[0],p[1],p[2],p[3],p[4],p[5],
                IssueStatus.fromString(p[6]),p[7],p[8]);
    }
}
