package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import com.hallsymphony.model.booking.Booking;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;

public class BookingOverviewFrame extends JPanel {

    private final AdminController controller;
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public BookingOverviewFrame(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 244, 252));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Booking Overview");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(49, 27, 146));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(new Color(245, 244, 252));
        filterBar.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        filterBar.add(searchField);
        JButton searchBtn  = btn("Search",    new Color(49, 27, 146));
        JButton clearBtn   = btn("Clear",     new Color(80, 80, 80));
        JButton refreshBtn = btn("↻ Refresh", new Color(60, 60, 120));
        filterBar.add(searchBtn); filterBar.add(clearBtn); filterBar.add(refreshBtn);

        model = new DefaultTableModel(
            new String[]{"Booking ID", "Customer ID", "Hall Name", "Type", "Date", "Start", "End", "Amount (RM)", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(49, 27, 146));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(220, 210, 255));
        table.setDefaultRenderer(Object.class, statusRenderer());
        int[] w = {90, 90, 170, 110, 90, 120, 120, 100, 100};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 244, 252));
        north.add(title, BorderLayout.NORTH);
        north.add(filterBar, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("  Read-only view of all bookings in the system.");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> applySearch());
        clearBtn.addActionListener(e -> { searchField.setText(""); refresh(); });
        refreshBtn.addActionListener(e -> refresh());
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
        model.addRow(new Object[]{
            b.getBookingId(), b.getCustomerId(), b.getHallName(), b.getHallType(),
            b.getBookingDate(), b.getStartDateTime(), b.getEndDateTime(),
            String.format("%.2f", b.getTotalAmount()), b.getBookingStatus().name()
        });
    }

    private DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(243, 240, 255));
                if (c == 8 && val != null) {
                    switch (val.toString()) {
                        case "CONFIRMED":  comp.setForeground(new Color(0, 130, 0));   break;
                        case "CANCELLED":  comp.setForeground(new Color(180, 0, 0));   break;
                        case "COMPLETED":  comp.setForeground(new Color(0, 0, 180));   break;
                        default:           comp.setForeground(new Color(180, 120, 0));
                    }
                } else comp.setForeground(Color.BLACK);
                return comp;
            }
        };
    }

    private JButton btn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(110, 32));
        return b;
    }
}
