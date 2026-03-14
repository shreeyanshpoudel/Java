package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.booking.BookingStatus;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.payment.Receipt;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookingFrame extends JPanel {

    private final CustomerController controller;
    private JTable table;
    private DefaultTableModel model;

    public BookingFrame(CustomerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
        refresh();
    }

    private void build() {
        add(new JLabel("Available Halls"), BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Hall ID", "Hall Name", "Type", "Capacity", "Rate/Hour (RM)", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnBook    = new JButton("Book Selected Hall");
        JButton btnRefresh = new JButton("Refresh");
        btns.add(btnBook);
        btns.add(btnRefresh);
        add(btns, BorderLayout.SOUTH);

        btnBook.addActionListener(e -> bookSelected());
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);

        // Collect hall IDs that have at least one confirmed booking
        Set<String> bookedHallIds = new HashSet<>();
        for (Booking b : controller.handleViewAllBookings()) {
            if (b.getBookingStatus() == BookingStatus.CONFIRMED) {
                bookedHallIds.add(b.getHallId());
            }
        }

        for (Hall h : controller.handleViewAvailableHalls()) {
            // Show "Booked" if hall has any confirmed booking
            // File status stays "Available" so other time slots can still be booked
            String displayStatus = bookedHallIds.contains(h.getHallId()) ? "Booked" : "Available";
            model.addRow(new Object[]{
                    h.getHallId(), h.getHallName(), h.getHallType(),
                    h.getCapacity(), String.format("%.2f", h.getRatePerHour()), displayStatus
            });
        }
    }

    private void bookSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a hall first."); return; }

        String hallId      = (String) model.getValueAt(row, 0);
        String hallName    = (String) model.getValueAt(row, 1);
        String hallType    = (String) model.getValueAt(row, 2);
        String rate        = (String) model.getValueAt(row, 4);
        String tableStatus = (String) model.getValueAt(row, 5);

        // Warn user if hall already has a booking (different time slot is still allowed)
        if ("Booked".equals(tableStatus)) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "This hall already has a booking.\n" +
                            "You can still book a different time slot.\n\n" +
                            "Do you want to continue?",
                    "Hall Already Booked", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
        }

        JTextField startF = new JTextField(18);
        JTextField endF   = new JTextField(18);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.4;
        form.add(new JLabel("Hall:"), g);
        g.gridx = 1; g.weightx = 0.6;
        form.add(new JLabel(hallId + " - " + hallName + " (" + hallType + ")"), g);

        g.gridx = 0; g.gridy = 1;
        form.add(new JLabel("Rate/Hour (RM):"), g);
        g.gridx = 1;
        form.add(new JLabel(rate), g);

        g.gridx = 0; g.gridy = 2;
        form.add(new JLabel("Start (YYYY-MM-DD HH:MM):"), g);
        g.gridx = 1;
        form.add(startF, g);

        g.gridx = 0; g.gridy = 3;
        form.add(new JLabel("End   (YYYY-MM-DD HH:MM):"), g);
        g.gridx = 1;
        form.add(endF, g);

        g.gridx = 0; g.gridy = 4; g.gridwidth = 2;
        form.add(new JLabel("Business hours: 08:00 - 18:00. Must be a future date."), g);

        if (JOptionPane.showConfirmDialog(this, form, "Book Hall",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        String result = controller.handleCreateBooking(
                hallId, startF.getText().trim(), endF.getText().trim());

        if (result.startsWith("SUCCESS:")) {
            String[] parts   = result.split(":");
            String bookingId = parts[1];
            double total     = Double.parseDouble(parts[2]);

            JComboBox<String> methodBox = new JComboBox<>(
                    new String[]{"Cash", "Card", "Online Transfer"});

            JPanel payForm = new JPanel(new GridBagLayout());
            GridBagConstraints g2 = new GridBagConstraints();
            g2.insets = new Insets(5, 5, 5, 5);
            g2.fill = GridBagConstraints.HORIZONTAL;

            g2.gridx = 0; g2.gridy = 0; g2.weightx = 0.4;
            payForm.add(new JLabel("Booking ID:"), g2);
            g2.gridx = 1; g2.weightx = 0.6;
            payForm.add(new JLabel(bookingId), g2);

            g2.gridx = 0; g2.gridy = 1;
            payForm.add(new JLabel("Amount Due (RM):"), g2);
            g2.gridx = 1;
            payForm.add(new JLabel(String.format("%.2f", total)), g2);

            g2.gridx = 0; g2.gridy = 2;
            payForm.add(new JLabel("Payment Method:"), g2);
            g2.gridx = 1;
            payForm.add(methodBox, g2);

            if (JOptionPane.showConfirmDialog(this, payForm, "Complete Payment",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                Receipt r = controller.handlePayment(
                        bookingId, total, (String) methodBox.getSelectedItem());
                if (r != null) {
                    showReceipt(r);
                    refresh(); // refresh table to update status display
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, result, "Booking Failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showReceipt(Receipt r) {
        String text =
                "========================================\n" +
                        "             PAYMENT RECEIPT\n" +
                        "========================================\n" +
                        "Receipt ID   : " + r.getReceiptId()    + "\n" +
                        "Booking ID   : " + r.getBookingId()    + "\n" +
                        "Customer     : " + r.getCustomerName() + "\n" +
                        "Hall         : " + r.getHallName() + " (" + r.getHallType() + ")\n" +
                        "Start        : " + r.getStartDateTime() + "\n" +
                        "End          : " + r.getEndDateTime()   + "\n" +
                        "Duration     : " + r.getDurationHours() + " hour(s)\n" +
                        "Rate/Hour    : RM " + String.format("%.2f", r.getRatePerHour()) + "\n" +
                        "Total Paid   : RM " + String.format("%.2f", r.getTotalAmount()) + "\n" +
                        "Method       : " + r.getPaymentMethod() + "\n" +
                        "Date Issued  : " + r.getIssuedDate()   + "\n" +
                        "========================================\n" +
                        "     Thank you for your booking!";
        JTextArea ta = new JTextArea(text);
        ta.setFont(new Font("Courier New", Font.PLAIN, 12));
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
}