package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.issue.MaintenanceTask;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class MaintenanceFrame extends JPanel {

    private final SchedulerController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;

    public MaintenanceFrame(SchedulerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 252));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Hall Maintenance Schedule");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(25, 42, 86));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(new Color(245, 247, 252));
        filterBar.add(new JLabel("Filter by Hall:"));
        filterCombo = new JComboBox<>();
        filterCombo.setPreferredSize(new Dimension(240, 28));
        filterBar.add(filterCombo);
        JButton filterBtn  = btn("Filter",   new Color(25, 42, 86));
        JButton showAllBtn = btn("Show All", new Color(80, 80, 80));
        filterBar.add(filterBtn); filterBar.add(showAllBtn);

        tableModel = new DefaultTableModel(
                new String[]{"Task ID", "Hall ID", "Hall Name", "Start Date & Time", "End Date & Time", "Remarks", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(130, 55, 0));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(255, 228, 196));
        table.setGridColor(new Color(220, 215, 205));
        int[] w = {85, 70, 175, 150, 150, 205, 85};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(255, 248, 238));
                if (col == 6 && val != null)
                    c.setForeground(val.toString().equals("Active") ? new Color(170, 75, 0) : new Color(150, 0, 0));
                else c.setForeground(Color.BLACK);
                return c;
            }
        });

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setBackground(new Color(245, 247, 252));
        JButton addBtn     = btn("+ Schedule Maintenance", new Color(130, 55, 0));
        JButton editBtn    = btn("✏  Edit",               new Color(155, 85, 0));
        JButton cancelBtn  = btn("✖  Cancel Task",        new Color(155, 0, 0));
        JButton refreshBtn = btn("↻  Refresh",            new Color(55, 75, 140));
        btnBar.add(addBtn); btnBar.add(editBtn); btnBar.add(cancelBtn); btnBar.add(refreshBtn);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 247, 252));
        north.add(title,     BorderLayout.NORTH);
        north.add(filterBar, BorderLayout.CENTER);
        north.add(btnBar,    BorderLayout.SOUTH);

        add(north,                  BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel note = new JLabel("  Saved to resources/data/maintenance.txt  |  Format: YYYY-MM-DD HH:MM  |  Hours: 08:00–18:00");
        note.setFont(new Font("Arial", Font.ITALIC, 11));
        note.setForeground(Color.GRAY);
        add(note, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> showDialog(null));
        editBtn.addActionListener(e -> editSelected());
        cancelBtn.addActionListener(e -> cancelSelected());
        refreshBtn.addActionListener(e -> refresh());
        filterBtn.addActionListener(e -> applyFilter());
        showAllBtn.addActionListener(e -> { filterCombo.setSelectedIndex(0); refresh(); });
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
        if (sel == null || sel.equals("All Halls")) loadTable(null);
        else loadTable(sel.split(" - ")[0]);
    }

    private void loadTable(String hallIdFilter) {
        tableModel.setRowCount(0);

        Map<String, String> names = new HashMap<>();
        for (Hall h : controller.handleViewHalls()) names.put(h.getHallId(), h.getHallName());

        List<MaintenanceTask> tasks = hallIdFilter == null
                ? controller.handleViewMaintenance()
                : controller.handleViewMaintenanceByHall(hallIdFilter);

        for (MaintenanceTask t : tasks) {
            tableModel.addRow(new Object[]{
                    t.getTaskId(), t.getHallId(),
                    names.getOrDefault(t.getHallId(), "Unknown"),
                    t.getStartDateTime(), t.getEndDateTime(),
                    t.getRemarks(), t.getStatus()
            });
        }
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

        JTextField startF   = new JTextField(existing != null ? existing.getStartDateTime() : "", 20);
        JTextField endF     = new JTextField(existing != null ? existing.getEndDateTime()   : "", 20);
        JTextField remarksF = new JTextField(existing != null ? existing.getRemarks()       : "", 20);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 5, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 5, 6, 5); g.fill = GridBagConstraints.HORIZONTAL;

        Object[][] rows = {
                {"Select Hall:", hallCombo},
                {"Start (YYYY-MM-DD HH:MM):", startF},
                {"End   (YYYY-MM-DD HH:MM):", endF},
                {"Remarks (optional):",       remarksF}
        };
        for (int i = 0; i < rows.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0.42; form.add(new JLabel((String) rows[i][0]), g);
            g.gridx = 1; g.weightx = 0.58; form.add((Component) rows[i][1], g);
        }
        g.gridx = 0; g.gridy = rows.length; g.gridwidth = 2;
        JLabel hint = new JLabel("  Example: \"Air conditioning check and lighting repairs.\"");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(new Color(120, 75, 0));
        form.add(hint, g);

        String dialogTitle = existing == null ? "Schedule Maintenance" : "Edit Maintenance - " + existing.getTaskId();
        if (JOptionPane.showConfirmDialog(this, form, dialogTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {

            String hallId  = ((String) hallCombo.getSelectedItem()).split(" - ")[0];
            String start   = startF.getText().trim();
            String end     = endF.getText().trim();
            String remarks = remarksF.getText().trim();

            String result;
            if (existing == null) {
                result = controller.handleAddMaintenance(hallId, start, end, remarks);
            } else {
                result = controller.handleUpdateMaintenance(existing.getTaskId(), start, end, remarks);
            }

            if ("SUCCESS".equals(result)) {
                refresh();
                JOptionPane.showMessageDialog(this,
                        existing == null ? "Maintenance scheduled!" : "Task updated!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Please select a task to edit."); return; }
        String taskId = (String) tableModel.getValueAt(row, 0);
        controller.handleViewMaintenance().stream()
                .filter(t -> t.getTaskId().equals(taskId))
                .findFirst().ifPresent(this::showDialog);
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Please select a task to cancel."); return; }
        String taskId = (String) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Cancel task " + taskId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String result = controller.handleCancelMaintenance(taskId);
            if ("SUCCESS".equals(result)) refresh();
            else JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(180, 32));
        return b;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "No Selection", JOptionPane.WARNING_MESSAGE);
    }
}
