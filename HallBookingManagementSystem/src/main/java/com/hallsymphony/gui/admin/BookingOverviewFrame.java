package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import com.hallsymphony.model.booking.Booking;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BookingOverviewFrame extends JPanel {

    private final AdminController controller;
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public BookingOverviewFrame(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
    }

    private void build() {
        add(new JLabel("Booking Overview (Read-Only)"), BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Search:"));
        searchField = new JTextField(18);
        top.add(searchField);
        JButton btnSearch  = new JButton("Search");
        JButton btnClear   = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");
        top.add(btnSearch); top.add(btnClear); top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Booking ID", "Customer ID", "Hall Name", "Type", "Date", "Start", "End", "Amount (RM)", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
        btnSearch.addActionListener(e -> applySearch());
        btnClear.addActionListener(e -> { searchField.setText(""); refresh(); });
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Booking b : controller.handleViewAllBookings()) addRow(b);
    }

    private void applySearch() {
        model.setRowCount(0);
        for (Booking b : controller.handleFilterBookings(searchField.getText().trim())) addRow(b);
    }

    private void addRow(Booking b) {
        model.addRow(new Object[]{b.getBookingId(), b.getCustomerId(), b.getHallName(), b.getHallType(),
            b.getBookingDate(), b.getStartDateTime(), b.getEndDateTime(),
            String.format("%.2f", b.getTotalAmount()), b.getBookingStatus().name()});
    }
}
