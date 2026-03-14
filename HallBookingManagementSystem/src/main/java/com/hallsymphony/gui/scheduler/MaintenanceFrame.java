package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.issue.MaintenanceTask;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MaintenanceFrame extends JPanel {

    private final SchedulerController controller;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> filterCombo;

    public MaintenanceFrame(SchedulerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
    }

    private void build() {
        add(new JLabel("Maintenance Schedule"), BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Filter by Hall:"));
        filterCombo = new JComboBox<>();
        top.add(filterCombo);
        JButton btnFilter  = new JButton("Filter");
        JButton btnAll     = new JButton("Show All");
        top.add(btnFilter); top.add(btnAll);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnAdd     = new JButton("Schedule Maintenance");
        JButton btnEdit    = new JButton("Edit");
        JButton btnCancel  = new JButton("Cancel Task");
        JButton btnRefresh = new JButton("Refresh");
        btns.add(btnAdd); btns.add(btnEdit); btns.add(btnCancel); btns.add(btnRefresh);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(btns, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Task ID", "Hall ID", "Hall Name", "Start", "End", "Remarks", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(new JLabel("  Format: YYYY-MM-DD HH:MM  |  Hours: 08:00-18:00"), BorderLayout.SOUTH);

        btnFilter.addActionListener(e -> applyFilter());
        btnAll.addActionListener(e -> { filterCombo.setSelectedIndex(0); refresh(); });
        btnAdd.addActionListener(e -> showDialog(null));
        btnEdit.addActionListener(e -> editSelected());
        btnCancel.addActionListener(e -> cancelSelected());
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        filterCombo.removeAllItems();
        filterCombo.addItem("All Halls");
        for (Hall h : controller.handleViewHalls())
            filterCombo.addItem(h.getHallId() + " - " + h.getHallName());
        loadTable(null);
    }

    private void applyFilter() {
        String sel = (String) filterCombo.getSelectedItem();
        loadTable(sel == null || sel.equals("All Halls") ? null : sel.split(" - ")[0]);
    }

    private void loadTable(String hallId) {
        model.setRowCount(0);
        Map<String, String> names = new HashMap<>();
        for (Hall h : controller.handleViewHalls()) names.put(h.getHallId(), h.getHallName());
        List<MaintenanceTask> tasks = hallId == null
            ? controller.handleViewMaintenance()
            : controller.handleViewMaintenanceByHall(hallId);
        for (MaintenanceTask t : tasks)
            model.addRow(new Object[]{t.getTaskId(), t.getHallId(),
                names.getOrDefault(t.getHallId(), "Unknown"),
                t.getStartDateTime(), t.getEndDateTime(), t.getRemarks(), t.getStatus()});
    }

    private void showDialog(MaintenanceTask existing) {
        JComboBox<String> hallCombo = new JComboBox<>();
        for (Hall h : controller.handleViewHalls())
            hallCombo.addItem(h.getHallId() + " - " + h.getHallName());
        if (existing != null) {
            for (int i = 0; i < hallCombo.getItemCount(); i++)
                if (((String) hallCombo.getItemAt(i)).startsWith(existing.getHallId()))
                { hallCombo.setSelectedIndex(i); break; }
            hallCombo.setEnabled(false);
        }
        JTextField startF   = new JTextField(existing != null ? existing.getStartDateTime() : "", 18);
        JTextField endF     = new JTextField(existing != null ? existing.getEndDateTime()   : "", 18);
        JTextField remarksF = new JTextField(existing != null ? existing.getRemarks()       : "", 18);

        JPanel form = form(
            new String[]{"Hall:", "Start (YYYY-MM-DD HH:MM):", "End (YYYY-MM-DD HH:MM):", "Remarks:"},
            new Component[]{hallCombo, startF, endF, remarksF});

        String title = existing == null ? "Schedule Maintenance" : "Edit Task - " + existing.getTaskId();
        if (JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String hallId = ((String) hallCombo.getSelectedItem()).split(" - ")[0];
            String result = existing == null
                ? controller.handleAddMaintenance(hallId, startF.getText().trim(), endF.getText().trim(), remarksF.getText().trim())
                : controller.handleUpdateMaintenance(existing.getTaskId(), startF.getText().trim(), endF.getText().trim(), remarksF.getText().trim());
            if ("SUCCESS".equals(result)) { refresh(); JOptionPane.showMessageDialog(this, "Done."); }
            else JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a task first."); return; }
        String taskId = (String) model.getValueAt(row, 0);
        controller.handleViewMaintenance().stream()
            .filter(t -> t.getTaskId().equals(taskId))
            .findFirst().ifPresent(this::showDialog);
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a task first."); return; }
        String taskId = (String) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Cancel task " + taskId + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String r = controller.handleCancelMaintenance(taskId);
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
            g.gridx = 0; g.gridy = i; g.weightx = 0.38; p.add(new JLabel(labels[i]), g);
            g.gridx = 1; g.weightx = 0.62; p.add(fields[i], g);
        }
        return p;
    }
}
