package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.issue.Issue;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class IssueFrame extends JPanel {

    private final CustomerController controller;
    private JTable table;
    private DefaultTableModel model;

    public IssueFrame(CustomerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 250, 249));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("My Issues");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(0, 77, 64));
        title.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setBackground(new Color(245, 250, 249));
        JButton raiseBtn   = btn("+ Raise New Issue",  new Color(0, 105, 92));
        JButton refreshBtn = btn("↻  Refresh",         new Color(60, 80, 80));
        btnBar.add(raiseBtn); btnBar.add(refreshBtn);

        model = new DefaultTableModel(
            new String[]{"Issue ID", "Booking ID", "Hall ID", "Description", "Raised Date", "Status", "Manager Response"}, 0) {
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
        int[] w = {80, 90, 70, 220, 140, 110, 200};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 250, 249));
        north.add(title, BorderLayout.NORTH);
        north.add(btnBar, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("  Raise an issue for any booking that has a problem.");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        raiseBtn.addActionListener(e -> showRaiseDialog());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Issue i : controller.handleViewMyIssues())
            model.addRow(new Object[]{
                i.getIssueId(), i.getBookingId(), i.getHallId(),
                i.getDescription(), i.getRaisedDate(),
                i.getIssueStatus().display(), i.getManagerResponse()
            });
    }

    private void showRaiseDialog() {
        List<Booking> bookings = controller.handleViewAllBookings();
        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You have no bookings to raise an issue for.");
            return;
        }
        JComboBox<String> bookingBox = new JComboBox<>();
        for (Booking b : bookings)
            bookingBox.addItem(b.getBookingId() + " - " + b.getHallName() + " (" + b.getBookingDate() + ")");

        JTextArea descArea = new JTextArea(4, 30);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 5, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5); g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx=0; g.gridy=0; g.weightx=0.35; form.add(new JLabel("Select Booking:"), g);
        g.gridx=1; g.weightx=0.65; form.add(bookingBox, g);
        g.gridx=0; g.gridy=1; form.add(new JLabel("Issue Description:"), g);
        g.gridx=1; form.add(new JScrollPane(descArea), g);

        if (JOptionPane.showConfirmDialog(this, form, "Raise Issue",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {

            String sel = (String) bookingBox.getSelectedItem();
            String bookingId = sel.split(" - ")[0];
            Booking selected = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
            if (selected == null) return;

            String desc = descArea.getText().trim();
            String result = controller.handleRaiseIssue(bookingId, selected.getHallId(), desc);
            if ("SUCCESS".equals(result)) {
                refresh();
                JOptionPane.showMessageDialog(this, "Issue raised successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(240, 250, 248));
                if (c == 5 && val != null) {
                    switch (val.toString()) {
                        case "In Progress": comp.setForeground(new Color(180, 100, 0)); break;
                        case "Done":        comp.setForeground(new Color(0, 130, 0));   break;
                        case "Closed":      comp.setForeground(new Color(0, 0, 180));   break;
                        case "Cancelled":   comp.setForeground(new Color(180, 0, 0));   break;
                        default:            comp.setForeground(Color.BLACK);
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
        b.setPreferredSize(new Dimension(170, 32));
        return b;
    }
}
