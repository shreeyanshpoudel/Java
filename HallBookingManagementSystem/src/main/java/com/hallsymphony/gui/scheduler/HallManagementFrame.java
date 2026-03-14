package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.model.hall.Hall;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class HallManagementFrame extends JPanel {

    private final SchedulerController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> typeFilter;

    private static final String[] HALL_TYPES    = {"Auditorium", "Banquet Hall", "Meeting Room"};
    private static final String[] STATUS_OPTIONS = {"Available", "Unavailable"};

    public HallManagementFrame(SchedulerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 252));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
        refresh();
    }

    private void build() {
        JLabel title = new JLabel("Hall Management");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(25, 42, 86));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(new Color(245, 247, 252));
        filterBar.add(new JLabel("Search:"));
        searchField = new JTextField(18);
        filterBar.add(searchField);
        filterBar.add(new JLabel("Type:"));
        typeFilter = new JComboBox<>(new String[]{"All", "Auditorium", "Banquet Hall", "Meeting Room"});
        filterBar.add(typeFilter);
        JButton searchBtn = btn("Search",  new Color(25, 42, 86));
        JButton clearBtn  = btn("Clear",   new Color(100, 100, 100));
        filterBar.add(searchBtn);
        filterBar.add(clearBtn);

        tableModel = new DefaultTableModel(
                new String[]{"Hall ID", "Hall Name", "Type", "Capacity", "Rate/Hour (RM)", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(25, 42, 86));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(200, 215, 255));
        table.setGridColor(new Color(220, 225, 235));
        int[] widths = {75, 220, 120, 80, 115, 90};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.setDefaultRenderer(Object.class, alternatingRenderer(5,
                new Color(0, 130, 0), new Color(200, 0, 0)));

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setBackground(new Color(245, 247, 252));
        JButton addBtn    = btn("+ Add Hall",     new Color(0, 120, 0));
        JButton editBtn   = btn("✏  Edit Hall",   new Color(170, 95, 0));
        JButton deleteBtn = btn("🗑  Delete Hall", new Color(175, 0, 0));
        JButton refreshBtn = btn("↻  Refresh",    new Color(55, 75, 140));
        btnBar.add(addBtn); btnBar.add(editBtn); btnBar.add(deleteBtn); btnBar.add(refreshBtn);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 247, 252));
        north.add(title,     BorderLayout.NORTH);
        north.add(filterBar, BorderLayout.CENTER);
        north.add(btnBar,    BorderLayout.SOUTH);

        add(north,                  BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("  Data saved to resources/data/halls.txt");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> refresh());
        searchBtn.addActionListener(e -> applyFilter());
        clearBtn.addActionListener(e -> { searchField.setText(""); typeFilter.setSelectedIndex(0); refresh(); });
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Hall h : controller.handleViewHalls())
            addRow(h);
    }

    private void applyFilter() {
        tableModel.setRowCount(0);
        String kw   = searchField.getText().trim();
        String type = (String) typeFilter.getSelectedItem();
        for (Hall h : controller.handleFilterHalls(kw, type))
            addRow(h);
    }

    private void addRow(Hall h) {
        tableModel.addRow(new Object[]{
                h.getHallId(), h.getHallName(), h.getHallType(),
                h.getCapacity(), String.format("%.2f", h.getRatePerHour()), h.getStatus()
        });
    }

    private void showAddDialog() {
        JTextField nameF  = new JTextField(20);
        JComboBox<String> typeC  = new JComboBox<>(HALL_TYPES);
        JTextField capF   = new JTextField(20);
        JTextField rateF  = new JTextField("300.00", 20);
        JComboBox<String> statC  = new JComboBox<>(STATUS_OPTIONS);

        typeC.addActionListener(e -> {
            switch ((String) typeC.getSelectedItem()) {
                case "Auditorium":   rateF.setText("300.00"); break;
                case "Banquet Hall": rateF.setText("100.00"); break;
                case "Meeting Room": rateF.setText("50.00");  break;
            }
        });

        JPanel form = buildForm(
                new String[]{"Hall Name:", "Hall Type:", "Capacity:", "Rate/Hour (RM):", "Status:"},
                new Component[]{nameF, typeC, capF, rateF, statC});

        if (JOptionPane.showConfirmDialog(this, form, "Add New Hall",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String result = controller.handleAddHall(
                    nameF.getText().trim(), (String) typeC.getSelectedItem(),
                    capF.getText().trim(), rateF.getText().trim(), (String) statC.getSelectedItem());
            if ("SUCCESS".equals(result)) {
                refresh();
                JOptionPane.showMessageDialog(this, "Hall added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Please select a hall to edit."); return; }

        String hallId = (String) tableModel.getValueAt(row, 0);
        Hall hall = controller.handleViewHalls().stream()
                .filter(h -> h.getHallId().equals(hallId)).findFirst().orElse(null);
        if (hall == null) return;

        JTextField nameF = new JTextField(hall.getHallName(), 20);
        JComboBox<String> typeC = new JComboBox<>(HALL_TYPES); typeC.setSelectedItem(hall.getHallType());
        JTextField capF  = new JTextField(String.valueOf(hall.getCapacity()), 20);
        JTextField rateF = new JTextField(String.valueOf(hall.getRatePerHour()), 20);
        JComboBox<String> statC = new JComboBox<>(STATUS_OPTIONS); statC.setSelectedItem(hall.getStatus());

        JPanel form = buildForm(
                new String[]{"Hall Name:", "Hall Type:", "Capacity:", "Rate/Hour (RM):", "Status:"},
                new Component[]{nameF, typeC, capF, rateF, statC});

        if (JOptionPane.showConfirmDialog(this, form, "Edit Hall - " + hallId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String result = controller.handleUpdateHall(
                    hallId, nameF.getText().trim(), (String) typeC.getSelectedItem(),
                    capF.getText().trim(), rateF.getText().trim(), (String) statC.getSelectedItem());
            if ("SUCCESS".equals(result)) {
                refresh();
                JOptionPane.showMessageDialog(this, "Hall updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Please select a hall to delete."); return; }
        String id   = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        if (JOptionPane.showConfirmDialog(this,
                "Delete hall: " + id + " - " + name + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            String result = controller.handleDeleteHall(id);
            if ("SUCCESS".equals(result)) {
                refresh();
                JOptionPane.showMessageDialog(this, "Hall deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }


    private JPanel buildForm(String[] labels, Component[] fields) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 5, 6, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0.35; form.add(new JLabel(labels[i]), g);
            g.gridx = 1; g.weightx = 0.65; form.add(fields[i], g);
        }
        return form;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(125, 32));
        return b;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "No Selection", JOptionPane.WARNING_MESSAGE);
    }

    private DefaultTableCellRenderer alternatingRenderer(int statusCol, Color active, Color inactive) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 244, 255));
                if (col == statusCol && val != null)
                    c.setForeground(val.toString().equals("Available") ? active : inactive);
                else c.setForeground(Color.BLACK);
                return c;
            }
        };
    }
}
