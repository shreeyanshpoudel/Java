package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.booking.Booking;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class ReceiptFrame extends JPanel {

    private final CustomerController controller;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> filterBox;

    public ReceiptFrame(CustomerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 250, 249));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("My Bookings");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(0, 77, 64));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(new Color(245, 250, 249));
        filterBar.add(new JLabel("Show:"));
        filterBox = new JComboBox<>(new String[]{"All Bookings", "Upcoming", "Past"});
        filterBar.add(filterBox);
        JButton filterBtn  = btn("Filter",   new Color(0, 105, 92));
        JButton cancelBtn  = btn("✖  Cancel Booking", new Color(160, 30, 30));
        JButton refreshBtn = btn("↻  Refresh", new Color(60, 80, 80));
        filterBar.add(filterBtn); filterBar.add(cancelBtn); filterBar.add(refreshBtn);

        model = new DefaultTableModel(
            new String[]{"Booking ID", "Hall Name", "Type", "Date", "Start", "End", "Amount (RM)", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(0, 77, 64));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(178, 235, 242));
        table.setDefaultRenderer(Object.class, statusRenderer());
        int[] w = {90, 190, 110, 95, 130, 130, 105, 100};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 250, 249));
        north.add(title, BorderLayout.NORTH);
        north.add(filterBar, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("  Cancellation is only allowed at least 3 days before the booking start time.");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        filterBtn.addActionListener(e -> applyFilter());
        cancelBtn.addActionListener(e -> cancelSelected());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Booking b : controller.handleViewAllBookings()) addRow(b);
    }

    private void applyFilter() {
        model.setRowCount(0);
        String sel = (String) filterBox.getSelectedItem();
        List<Booking> list;
        switch (sel) {
            case "Upcoming": list = controller.handleViewUpcomingBookings(); break;
            case "Past":     list = controller.handleViewPastBookings();     break;
            default:         list = controller.handleViewAllBookings();
        }
        for (Booking b : list) addRow(b);
    }

    private void addRow(Booking b) {
        model.addRow(new Object[]{
            b.getBookingId(), b.getHallName(), b.getHallType(), b.getBookingDate(),
            b.getStartDateTime(), b.getEndDateTime(),
            String.format("%.2f", b.getTotalAmount()), b.getBookingStatus().name()
        });
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Please select a booking to cancel."); return; }
        String id     = (String) model.getValueAt(row, 0);
        String status = (String) model.getValueAt(row, 7);
        if (!status.equals("CONFIRMED")) { warn("Only CONFIRMED bookings can be cancelled."); return; }
        if (JOptionPane.showConfirmDialog(this, "Cancel booking " + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String result = controller.handleCancelBooking(id);
            if ("SUCCESS".equals(result)) { refresh(); JOptionPane.showMessageDialog(this, "Booking cancelled."); }
            else JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(240, 250, 248));
                if (c == 7 && val != null) {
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

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(155, 32));
        return b;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}
