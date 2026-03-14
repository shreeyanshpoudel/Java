package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.booking.BookingStatus;
import com.hallsymphony.model.hall.Hall;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HallManagementFrame extends JPanel {

    private final SchedulerController controller;
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JComboBox<String> typeFilter;

    private static final String[] TYPES    = {"Auditorium", "Banquet Hall", "Meeting Room"};
    private static final String[] STATUSES = {"Available", "Unavailable"};

    public HallManagementFrame(SchedulerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
        refresh();
    }

    private void build() {
        add(new JLabel("Hall Management"), BorderLayout.NORTH);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        search.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        search.add(searchField);
        search.add(new JLabel("Type:"));
        typeFilter = new JComboBox<>(new String[]{"All", "Auditorium", "Banquet Hall", "Meeting Room"});
        search.add(typeFilter);
        JButton btnSearch = new JButton("Search");
        JButton btnClear  = new JButton("Clear");
        search.add(btnSearch);
        search.add(btnClear);

        model = new DefaultTableModel(
                new String[]{"Hall ID", "Hall Name", "Type", "Capacity", "Rate/Hour (RM)", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnAdd     = new JButton("Add Hall");
        JButton btnEdit    = new JButton("Edit Hall");
        JButton btnDelete  = new JButton("Delete Hall");
        JButton btnRefresh = new JButton("Refresh");
        btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDelete); btns.add(btnRefresh);

        JPanel north = new JPanel(new BorderLayout());
        north.add(search, BorderLayout.NORTH);
        north.add(btns, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> applyFilter());
        btnClear.addActionListener(e -> { searchField.setText(""); typeFilter.setSelectedIndex(0); refresh(); });
        btnAdd.addActionListener(e -> showDialog(null));
        btnEdit.addActionListener(e -> editSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);

        // Collect hall IDs that have at least one confirmed booking
        Set<String> bookedHallIds = new HashSet<>();
        for (Booking b : controller.handleViewBookings()) {
            if (b.getBookingStatus() == BookingStatus.CONFIRMED) {
                bookedHallIds.add(b.getHallId());
            }
        }

        for (Hall h : controller.handleViewHalls()) {
            String displayStatus = bookedHallIds.contains(h.getHallId()) ? "Booked" : h.getStatus();
            addRow(h, displayStatus);
        }
    }

    private void applyFilter() {
        model.setRowCount(0);

        Set<String> bookedHallIds = new HashSet<>();
        for (Booking b : controller.handleViewBookings()) {
            if (b.getBookingStatus() == BookingStatus.CONFIRMED) {
                bookedHallIds.add(b.getHallId());
            }
        }

        for (Hall h : controller.handleFilterHalls(searchField.getText().trim(), (String) typeFilter.getSelectedItem())) {
            String displayStatus = bookedHallIds.contains(h.getHallId()) ? "Booked" : h.getStatus();
            addRow(h, displayStatus);
        }
    }

    private void addRow(Hall h, String displayStatus) {
        model.addRow(new Object[]{
                h.getHallId(), h.getHallName(), h.getHallType(),
                h.getCapacity(), String.format("%.2f", h.getRatePerHour()), displayStatus
        });
    }

    private void showDialog(Hall existing) {
        JTextField nameF = new JTextField(existing != null ? existing.getHallName() : "", 18);
        JComboBox<String> typeC = new JComboBox<>(TYPES);
        if (existing != null) typeC.setSelectedItem(existing.getHallType());
        JTextField capF  = new JTextField(existing != null ? String.valueOf(existing.getCapacity()) : "", 18);
        JTextField rateF = new JTextField(existing != null ? String.valueOf(existing.getRatePerHour()) : "300.00", 18);
        JComboBox<String> statC = new JComboBox<>(STATUSES);
        if (existing != null) statC.setSelectedItem(existing.getStatus());

        typeC.addActionListener(e -> {
            switch ((String) typeC.getSelectedItem()) {
                case "Auditorium":   rateF.setText("300.00"); break;
                case "Banquet Hall": rateF.setText("100.00"); break;
                case "Meeting Room": rateF.setText("50.00");  break;
            }
        });

        JPanel form = form(
                new String[]{"Hall Name:", "Hall Type:", "Capacity:", "Rate/Hour (RM):", "Status:"},
                new Component[]{nameF, typeC, capF, rateF, statC});

        String title = existing == null ? "Add Hall" : "Edit Hall - " + existing.getHallId();
        if (JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String result = existing == null
                    ? controller.handleAddHall(nameF.getText().trim(), (String) typeC.getSelectedItem(),
                    capF.getText().trim(), rateF.getText().trim(), (String) statC.getSelectedItem())
                    : controller.handleUpdateHall(existing.getHallId(), nameF.getText().trim(),
                    (String) typeC.getSelectedItem(), capF.getText().trim(),
                    rateF.getText().trim(), (String) statC.getSelectedItem());
            if ("SUCCESS".equals(result)) { refresh(); JOptionPane.showMessageDialog(this, "Done."); }
            else JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a hall first."); return; }
        String id = (String) model.getValueAt(row, 0);
        Hall hall = controller.handleViewHalls().stream()
                .filter(h -> h.getHallId().equals(id)).findFirst().orElse(null);
        if (hall != null) showDialog(hall);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a hall first."); return; }
        String id = (String) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete hall " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String r = controller.handleDeleteHall(id);
            if ("SUCCESS".equals(r)) refresh();
            else JOptionPane.showMessageDialog(this, r, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel form(String[] labels, Component[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5); g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0.35; p.add(new JLabel(labels[i]), g);
            g.gridx = 1; g.weightx = 0.65; p.add(fields[i], g);
        }
        return p;
    }
}