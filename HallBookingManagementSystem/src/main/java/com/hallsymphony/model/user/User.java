package com.hallsymphony.model.user;

public abstract class User {

    protected String userId;
    protected String fullName;
    protected String email;
    protected String password;
    protected String status; // Active, Blocked

    public User(String userId, String fullName, String email, String password, String status) {
        this.userId   = userId;
        this.fullName = fullName;
        this.email    = email;
        this.password = password;
        this.status   = status;
    }

    public abstract String getRole();

    public boolean validateCredentials(String password) {
        return this.password.equals(password);
    }

    public void updateProfile(String fullName, String email) {
        this.fullName = fullName;
        this.email    = email;
    }

    // Getters
    public String getUserId()   { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail()    { return email; }
    public String getPassword() { return password; }
    public String getStatus()   { return status; }

    // Setters
    public void setPassword(String password) { this.password = password; }
    public void setStatus(String status)     { this.status = status; }
    public void setFullName(String name)     { this.fullName = name; }
    public void setEmail(String email)       { this.email = email; }

    public String toFileString() {
        return userId + "|" + fullName + "|" + email + "|" + password + "|" + getRole() + "|" + status;
    }
}
