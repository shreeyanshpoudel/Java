package com.hallsymphony.service;

import com.hallsymphony.model.payment.*;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.util.*;
import java.util.*;

public class PaymentService {
    private final String paymentsFile;

    public PaymentService(String paymentsFile) { this.paymentsFile = paymentsFile; }

    public Payment processPayment(String bookingId, String customerId, double amount, String method) {
        String id = IdGenerator.generatePaymentId(paymentsFile);
        String date = DateTimeUtil.now();
        Payment p = new Payment(id, bookingId, customerId, amount, date, method, "Paid");
        FileHandler.appendRecord(paymentsFile, p.toFileString());
        return p;
    }

    public Receipt generateReceipt(Payment payment, Booking booking, String customerName) {
        long hours = DateTimeUtil.hoursBetween(booking.getStartDateTime(), booking.getEndDateTime());
        double rate = booking.getTotalAmount() / (hours > 0 ? hours : 1);
        String receiptId = "R" + payment.getPaymentId().substring(1);
        return new Receipt(receiptId, payment.getPaymentId(), booking.getBookingId(),
                customerName, booking.getHallName(), booking.getHallType(),
                booking.getStartDateTime(), booking.getEndDateTime(),
                hours, rate, payment.getAmount(), payment.getPaymentMethod(), payment.getPaymentDate());
    }

    public Payment getPaymentByBooking(String bookingId) {
        for (String line : FileHandler.readFromFile(paymentsFile)) {
            Payment p = Payment.fromFileString(line);
            if (p != null && p.getBookingId().equals(bookingId)) return p;
        }
        return null;
    }

    public List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        for (String line : FileHandler.readFromFile(paymentsFile)) {
            Payment p = Payment.fromFileString(line);
            if (p != null) list.add(p);
        }
        return list;
    }
}
