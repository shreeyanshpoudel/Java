package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import com.hallsymphony.model.user.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManagementFrame extends JPanel {

    private final AdminController controller;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> roleFilter;

    public UserManagementFrame(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
    }

    private void build() {
        add(new JLabel("User Management"), BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Filter by Role:"));
        roleFilter = new JComboBox<>(new String[]{"All", "Customer", "Scheduler", "Administrator", "Manager"});
        top.add(roleFilter);
        JButton btnFilter  = new JButton("Filter");
        JButton btnShowAll = new JButton("Show All");
        top.add(btnFilter); top.add(btnShowAll);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnAdd     = new JButton("Add Scheduler");
        JButton btnBlock   = new JButton("Block User");
        JButton btnUnblock = new JButton("Unblock User");
        JButton btnDelete  = new JButton("Delete User");
        JButton btnRefresh = new JButton("Refresh");
        btns.add(btnAdd); btns.add(btnBlock); btns.add(btnUnblock); btns.add(btnDelete); btns.add(btnRefresh);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(btns, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"User ID", "Full Name", "Email", "Role", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
        btnFilter.addActionListener(e -> applyFilter());
        btnShowAll.addActionListener(e -> { roleFilter.setSelectedIndex(0); refresh(); });
        btnAdd.addActionListener(e -> showAddDialog());
        btnBlock.addActionListener(e -> setStatus(true));
        btnUnblock.addActionListener(e -> setStatus(false));
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (User u : controller.handleViewAllUsers())
            model.addRow(new Object[]{u.getUserId(), u.getFullName(), u.getEmail(), u.getRole(), u.getStatus()});
    }

    private void applyFilter() {
        String role = (String) roleFilter.getSelectedItem();
        model.setRowCount(0);
        for (User u : controller.handleViewAllUsers())
            if ("All".equals(role) || u.getRole().equals(role))
                model.addRow(new Object[]{u.getUserId(), u.getFullName(), u.getEmail(), u.getRole(), u.getStatus()});
    }

    private void showAddDialog() {
        JTextField nameF  = new JTextField(18);
        JTextField emailF = new JTextField(18);
        JPasswordField passF = new JPasswordField(18);
        JTextField dateF  = new JTextField("2024-01-01", 18);

        JPanel form = form(
            new String[]{"Full Name:", "Email:", "Password:", "Joined Date (YYYY-MM-DD):"},
            new Component[]{nameF, emailF, passF, dateF});

        if (JOptionPane.showConfirmDialog(this, form, "Add New Scheduler", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String r = controller.handleAddScheduler(nameF.getText().trim(), emailF.getText().trim(),
                new String(passF.getPassword()).trim(), dateF.getText().trim());
            if ("SUCCESS".equals(r)) { refresh(); JOptionPane.showMessageDialog(this, "Scheduler added."); }
            else JOptionPane.showMessageDialog(this, r, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setStatus(boolean block) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        String id   = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        String msg  = (block ? "Block" : "Unblock") + " user " + name + "?";
        if (JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String r = block ? controller.handleBlockUser(id) : controller.handleUnblockUser(id);
            if ("SUCCESS".equals(r)) refresh();
            else JOptionPane.showMessageDialog(this, r, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        String id   = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        if (JOptionPane.showConfirmDialog(this, "Delete " + name + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String r = controller.handleDeleteUser(id);
            if ("SUCCESS".equals(r)) { refresh(); JOptionPane.showMessageDialog(this, "User deleted."); }
            else JOptionPane.showMessageDialog(this, r, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel form(String[] labels, Component[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5); g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0.4; p.add(new JLabel(labels[i]), g);
            g.gridx = 1; g.weightx = 0.6; p.add(fields[i], g);
        }
        return p;
    }
}
