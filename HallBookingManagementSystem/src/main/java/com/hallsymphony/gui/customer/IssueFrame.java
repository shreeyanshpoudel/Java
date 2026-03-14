package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.issue.Issue;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class IssueFrame extends JPanel {

    private final CustomerController controller;
    private JTable table;
    private DefaultTableModel model;

    public IssueFrame(CustomerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
    }

    private void build() {
        add(new JLabel("My Issues"), BorderLayout.NORTH);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnRaise   = new JButton("Raise New Issue");
        JButton btnRefresh = new JButton("Refresh");
        btns.add(btnRaise); btns.add(btnRefresh);
        add(btns, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Issue ID", "Booking ID", "Hall ID", "Description", "Raised Date", "Status", "Manager Response"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnRaise.addActionListener(e -> showRaiseDialog());
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Issue i : controller.handleViewMyIssues())
            model.addRow(new Object[]{i.getIssueId(), i.getBookingId(), i.getHallId(),
                i.getDescription(), i.getRaisedDate(), i.getIssueStatus().display(), i.getManagerResponse()});
    }

    private void showRaiseDialog() {
        List<Booking> bookings = controller.handleViewAllBookings();
        if (bookings.isEmpty()) { JOptionPane.showMessageDialog(this, "You have no bookings to raise an issue for."); return; }

        JComboBox<String> bookingBox = new JComboBox<>();
        for (Booking b : bookings)
            bookingBox.addItem(b.getBookingId() + " - " + b.getHallName() + " (" + b.getBookingDate() + ")");

        JTextArea descArea = new JTextArea(4, 28);
        descArea.setLineWrap(true); descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.weightx = 0.35; form.add(new JLabel("Select Booking:"), g);
        g.gridx = 1; g.weightx = 0.65; form.add(bookingBox, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Description:"), g);
        g.gridx = 1; form.add(new JScrollPane(descArea), g);

        if (JOptionPane.showConfirmDialog(this, form, "Raise Issue", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String sel = (String) bookingBox.getSelectedItem();
            String bookingId = sel.split(" - ")[0];
            Booking selected = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
            if (selected == null) return;
            String result = controller.handleRaiseIssue(bookingId, selected.getHallId(), descArea.getText().trim());
            if ("SUCCESS".equals(result)) { refresh(); JOptionPane.showMessageDialog(this, "Issue raised."); }
            else JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
