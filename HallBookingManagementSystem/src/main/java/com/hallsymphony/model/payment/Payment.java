package com.hallsymphony.model.payment;

public class Payment {
    private String paymentId;
    private String bookingId;
    private String customerId;
    private double amount;
    private String paymentDate;
    private String paymentMethod; // Cash, Card, Online
    private String paymentStatus; // Paid, Refunded

    public Payment(String paymentId, String bookingId, String customerId,
                   double amount, String paymentDate, String paymentMethod, String paymentStatus) {
        this.paymentId     = paymentId;
        this.bookingId     = bookingId;
        this.customerId    = customerId;
        this.amount        = amount;
        this.paymentDate   = paymentDate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public boolean processPayment() {
        this.paymentStatus = "Paid";
        return true;
    }

    public boolean validatePayment() {
        return amount > 0 && paymentMethod != null && !paymentMethod.isEmpty();
    }

    // Getters
    public String getPaymentId()     { return paymentId; }
    public String getBookingId()     { return bookingId; }
    public String getCustomerId()    { return customerId; }
    public double getAmount()        { return amount; }
    public String getPaymentDate()   { return paymentDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String s) { this.paymentStatus = s; }

    public String toFileString() {
        return paymentId+"|"+bookingId+"|"+customerId+"|"+amount+"|"+paymentDate+"|"+paymentMethod+"|"+paymentStatus;
    }

    public static Payment fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 7) return null;
        return new Payment(p[0],p[1],p[2],Double.parseDouble(p[3]),p[4],p[5],p[6]);
    }
}
