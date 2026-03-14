package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.booking.Booking;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReceiptFrame extends JPanel {

    private final CustomerController controller;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> filterBox;

    public ReceiptFrame(CustomerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
    }

    private void build() {
        add(new JLabel("My Bookings"), BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Show:"));
        filterBox = new JComboBox<>(new String[]{"All Bookings", "Upcoming", "Past"});
        top.add(filterBox);
        JButton btnFilter  = new JButton("Filter");
        JButton btnCancel  = new JButton("Cancel Booking");
        JButton btnRefresh = new JButton("Refresh");
        top.add(btnFilter); top.add(btnCancel); top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Booking ID", "Hall Name", "Type", "Date", "Start", "End", "Amount (RM)", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("  Cancellation allowed at least 3 days before start time."), BorderLayout.SOUTH);

        btnFilter.addActionListener(e -> applyFilter());
        btnCancel.addActionListener(e -> cancelSelected());
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Booking b : controller.handleViewAllBookings()) addRow(b);
    }

    private void applyFilter() {
        model.setRowCount(0);
        List<Booking> list;
        switch ((String) filterBox.getSelectedItem()) {
            case "Upcoming": list = controller.handleViewUpcomingBookings(); break;
            case "Past":     list = controller.handleViewPastBookings();     break;
            default:         list = controller.handleViewAllBookings();
        }
        for (Booking b : list) addRow(b);
    }

    private void addRow(Booking b) {
        model.addRow(new Object[]{b.getBookingId(), b.getHallName(), b.getHallType(),
            b.getBookingDate(), b.getStartDateTime(), b.getEndDateTime(),
            String.format("%.2f", b.getTotalAmount()), b.getBookingStatus().name()});
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a booking first."); return; }
        if (!"CONFIRMED".equals(model.getValueAt(row, 7))) {
            JOptionPane.showMessageDialog(this, "Only CONFIRMED bookings can be cancelled."); return;
        }
        String id = (String) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Cancel booking " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String r = controller.handleCancelBooking(id);
            if ("SUCCESS".equals(r)) { refresh(); JOptionPane.showMessageDialog(this, "Booking cancelled."); }
            else JOptionPane.showMessageDialog(this, r, "Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}
