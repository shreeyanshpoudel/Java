package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.payment.Receipt;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class BookingFrame extends JPanel {

    private final CustomerController controller;
    private JTable table;
    private DefaultTableModel model;

    public BookingFrame(CustomerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 250, 249));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
        refresh();
    }

    private void build() {
        JLabel title = new JLabel("Available Halls");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(0, 77, 64));
        title.setBorder(new EmptyBorder(0, 0, 12, 0));

        model = new DefaultTableModel(
            new String[]{"Hall ID", "Hall Name", "Type", "Capacity", "Rate/Hour (RM)", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(0, 77, 64));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(178, 235, 242));
        table.setGridColor(new Color(200, 230, 225));
        int[] w = {75, 210, 120, 80, 120, 90};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setBackground(new Color(245, 250, 249));
        JButton bookBtn    = btn("📋  Book Selected Hall", new Color(0, 105, 92));
        JButton refreshBtn = btn("↻  Refresh",            new Color(60, 80, 80));
        btnBar.add(bookBtn); btnBar.add(refreshBtn);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 250, 249));
        north.add(title, BorderLayout.NORTH);
        north.add(btnBar, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("  Select an available hall and click Book to make a reservation.");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        bookBtn.addActionListener(e -> bookSelected());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Hall h : controller.handleViewAvailableHalls())
            model.addRow(new Object[]{h.getHallId(), h.getHallName(), h.getHallType(),
                    h.getCapacity(), String.format("%.2f", h.getRatePerHour()), h.getStatus()});
    }

    private void bookSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Please select a hall first."); return; }

        String hallId   = (String) model.getValueAt(row, 0);
        String hallName = (String) model.getValueAt(row, 1);
        String hallType = (String) model.getValueAt(row, 2);
        String rate     = (String) model.getValueAt(row, 4);

        JTextField startF   = new JTextField(18);
        JTextField endF     = new JTextField(18);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 5, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5); g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx=0; g.gridy=0; g.weightx=0.4; form.add(new JLabel("Hall:"), g);
        g.gridx=1; g.weightx=0.6; form.add(new JLabel(hallId + " - " + hallName + " (" + hallType + ")"), g);
        g.gridx=0; g.gridy=1; g.weightx=0.4; form.add(new JLabel("Rate per Hour:"), g);
        g.gridx=1; g.weightx=0.6; form.add(new JLabel("RM " + rate), g);
        g.gridx=0; g.gridy=2; form.add(new JLabel("Start (YYYY-MM-DD HH:MM):"), g);
        g.gridx=1; form.add(startF, g);
        g.gridx=0; g.gridy=3; form.add(new JLabel("End   (YYYY-MM-DD HH:MM):"), g);
        g.gridx=1; form.add(endF, g);

        JLabel note = new JLabel("  Business hours: 08:00 – 18:00. Booking must be in the future.");
        note.setFont(new Font("Arial", Font.ITALIC, 11));
        note.setForeground(new Color(0, 100, 80));
        g.gridx=0; g.gridy=4; g.gridwidth=2; form.add(note, g);

        if (JOptionPane.showConfirmDialog(this, form, "Book Hall", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        String result = controller.handleCreateBooking(hallId, startF.getText().trim(), endF.getText().trim());

        if (result.startsWith("SUCCESS:")) {
            String[] parts = result.split(":");
            String bookingId = parts[1];
            double total     = Double.parseDouble(parts[2]);

            String[] methods = {"Cash", "Card", "Online Transfer"};
            JComboBox<String> methodBox = new JComboBox<>(methods);
            JPanel payForm = new JPanel(new GridBagLayout());
            payForm.setBorder(new EmptyBorder(10, 10, 5, 10));
            GridBagConstraints g2 = new GridBagConstraints();
            g2.insets = new Insets(7, 5, 7, 5); g2.fill = GridBagConstraints.HORIZONTAL;
            g2.gridx=0; g2.gridy=0; g2.weightx=0.4; payForm.add(new JLabel("Booking ID:"), g2);
            g2.gridx=1; g2.weightx=0.6; payForm.add(new JLabel(bookingId), g2);
            g2.gridx=0; g2.gridy=1; payForm.add(new JLabel("Amount Due:"), g2);
            g2.gridx=1; payForm.add(new JLabel(String.format("RM %.2f", total)), g2);
            g2.gridx=0; g2.gridy=2; payForm.add(new JLabel("Payment Method:"), g2);
            g2.gridx=1; payForm.add(methodBox, g2);

            if (JOptionPane.showConfirmDialog(this, payForm, "Complete Payment",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
                String method = (String) methodBox.getSelectedItem();
                Receipt receipt = controller.handlePayment(bookingId, total, method);
                if (receipt != null) showReceipt(receipt);
            }
        } else {
            JOptionPane.showMessageDialog(this, result, "Booking Failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showReceipt(Receipt r) {
        String msg = "══════════════════════════════════\n"
                   + "          PAYMENT RECEIPT\n"
                   + "══════════════════════════════════\n"
                   + "Receipt ID   : " + r.getReceiptId()    + "\n"
                   + "Booking ID   : " + r.getBookingId()    + "\n"
                   + "Customer     : " + r.getCustomerName() + "\n"
                   + "Hall         : " + r.getHallName() + " (" + r.getHallType() + ")\n"
                   + "Start        : " + r.getStartDateTime() + "\n"
                   + "End          : " + r.getEndDateTime()   + "\n"
                   + "Duration     : " + r.getDurationHours() + " hour(s)\n"
                   + "Rate/Hour    : RM " + String.format("%.2f", r.getRatePerHour()) + "\n"
                   + "Total Paid   : RM " + String.format("%.2f", r.getTotalAmount()) + "\n"
                   + "Method       : " + r.getPaymentMethod() + "\n"
                   + "Date Issued  : " + r.getIssuedDate()   + "\n"
                   + "══════════════════════════════════\n"
                   + "   Thank you for your booking!";
        JTextArea ta = new JTextArea(msg);
        ta.setFont(new Font("Courier New", Font.PLAIN, 12));
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(200, 32));
        return b;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "No Selection", JOptionPane.WARNING_MESSAGE);
    }
}
