package com.hallsymphony.model.user;

public class Customer extends User {
    private String phoneNumber;
    private String address;
    private String registrationDate;

    public Customer(String userId, String fullName, String email, String password,
                    String status, String phoneNumber, String address, String registrationDate) {
        super(userId, fullName, email, password, status);
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.registrationDate = registrationDate;
    }

    @Override public String getRole() { return "Customer"; }

    public String getPhoneNumber()     { return phoneNumber; }
    public String getAddress()         { return address; }
    public String getRegistrationDate(){ return registrationDate; }
    public void setPhoneNumber(String p){ this.phoneNumber = p; }
    public void setAddress(String a)   { this.address = a; }

    @Override
    public String toFileString() {
        return userId+"|"+fullName+"|"+email+"|"+password+"|Customer|"+status+"|"+phoneNumber+"|"+address+"|"+registrationDate;
    }

    public static Customer fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 9) return null;
        return new Customer(p[0],p[1],p[2],p[3],p[5],p[6],p[7],p[8]);
    }
}
