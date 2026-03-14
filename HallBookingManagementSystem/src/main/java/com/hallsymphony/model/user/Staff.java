package com.hallsymphony.model.user;

public abstract class Staff extends User {

    protected String staffId;
    protected String joinedDate;

    public Staff(String userId, String fullName, String email, String password,
                 String status, String staffId, String joinedDate) {
        super(userId, fullName, email, password, status);
        this.staffId    = staffId;
        this.joinedDate = joinedDate;
    }

    public String getStaffId()    { return staffId; }
    public String getJoinedDate() { return joinedDate; }

    public void viewDashboard() {
        System.out.println("Opening dashboard for: " + getRole() + " - " + fullName);
    }

    @Override
    public String toFileString() {
        return userId + "|" + fullName + "|" + email + "|" + password + "|" + getRole() + "|" + status + "|" + staffId + "|" + joinedDate;
    }
}
