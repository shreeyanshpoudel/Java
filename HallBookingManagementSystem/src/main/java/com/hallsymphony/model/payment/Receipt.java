package com.hallsymphony.model.payment;

public class Receipt {
    private String receiptId;
    private String paymentId;
    private String bookingId;
    private String customerName;
    private String hallName;
    private String hallType;
    private String startDateTime;
    private String endDateTime;
    private long   durationHours;
    private double ratePerHour;
    private double totalAmount;
    private String paymentMethod;
    private String issuedDate;

    public Receipt(String receiptId, String paymentId, String bookingId, String customerName,
                   String hallName, String hallType, String startDateTime, String endDateTime,
                   long durationHours, double ratePerHour, double totalAmount,
                   String paymentMethod, String issuedDate) {
        this.receiptId      = receiptId;
        this.paymentId      = paymentId;
        this.bookingId      = bookingId;
        this.customerName   = customerName;
        this.hallName       = hallName;
        this.hallType       = hallType;
        this.startDateTime  = startDateTime;
        this.endDateTime    = endDateTime;
        this.durationHours  = durationHours;
        this.ratePerHour    = ratePerHour;
        this.totalAmount    = totalAmount;
        this.paymentMethod  = paymentMethod;
        this.issuedDate     = issuedDate;
    }

    // Getters
    public String getReceiptId()     { return receiptId; }
    public String getPaymentId()     { return paymentId; }
    public String getBookingId()     { return bookingId; }
    public String getCustomerName()  { return customerName; }
    public String getHallName()      { return hallName; }
    public String getHallType()      { return hallType; }
    public String getStartDateTime() { return startDateTime; }
    public String getEndDateTime()   { return endDateTime; }
    public long   getDurationHours() { return durationHours; }
    public double getRatePerHour()   { return ratePerHour; }
    public double getTotalAmount()   { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getIssuedDate()    { return issuedDate; }
}
