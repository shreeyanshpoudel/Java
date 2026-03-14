package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import com.hallsymphony.model.user.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class UserManagementFrame extends JPanel {

    private final AdminController controller;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> roleFilter;

    public UserManagementFrame(AdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 244, 252));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("User Management");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(49, 27, 146));
        title.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBackground(new Color(245, 244, 252));
        filterBar.add(new JLabel("Filter by Role:"));
        roleFilter = new JComboBox<>(new String[]{"All", "Customer", "Scheduler", "Administrator", "Manager"});
        filterBar.add(roleFilter);
        JButton filterBtn  = btn("Filter",    new Color(49, 27, 146));
        JButton showAllBtn = btn("Show All",  new Color(80, 80, 80));
        filterBar.add(filterBtn); filterBar.add(showAllBtn);

        model = new DefaultTableModel(
            new String[]{"User ID", "Full Name", "Email", "Role", "Status"}, 0) {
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
        int[] w = {75, 180, 220, 110, 90};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setBackground(new Color(245, 244, 252));
        JButton addSchedBtn  = btn("+ Add Scheduler",  new Color(0, 100, 50));
        JButton blockBtn     = btn("🔒  Block User",   new Color(160, 80, 0));
        JButton unblockBtn   = btn("🔓  Unblock User", new Color(0, 100, 150));
        JButton deleteBtn    = btn("🗑  Delete User",  new Color(175, 0, 0));
        JButton refreshBtn   = btn("↻  Refresh",       new Color(60, 60, 120));
        btnBar.add(addSchedBtn); btnBar.add(blockBtn); btnBar.add(unblockBtn);
        btnBar.add(deleteBtn);   btnBar.add(refreshBtn);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 244, 252));
        north.add(title, BorderLayout.NORTH);
        north.add(filterBar, BorderLayout.CENTER);
        north.add(btnBar, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("  Admins can add/remove schedulers and block/unblock customers.");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        filterBtn.addActionListener(e -> applyFilter());
        showAllBtn.addActionListener(e -> { roleFilter.setSelectedIndex(0); refresh(); });
        addSchedBtn.addActionListener(e -> showAddSchedulerDialog());
        blockBtn.addActionListener(e -> setStatus(true));
        unblockBtn.addActionListener(e -> setStatus(false));
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (User u : controller.handleViewAllUsers()) addRow(u);
    }

    private void applyFilter() {
        String role = (String) roleFilter.getSelectedItem();
        model.setRowCount(0);
        List<User> users = "All".equals(role) ? controller.handleViewAllUsers() : controller.handleViewAllUsers();
        for (User u : users)
            if ("All".equals(role) || u.getRole().equals(role)) addRow(u);
    }

    private void addRow(User u) {
        model.addRow(new Object[]{u.getUserId(), u.getFullName(), u.getEmail(), u.getRole(), u.getStatus()});
    }

    private void showAddSchedulerDialog() {
        JTextField nameF  = new JTextField(20);
        JTextField emailF = new JTextField(20);
        JPasswordField passF  = new JPasswordField(20);
        JTextField dateF  = new JTextField("2024-01-01", 20);

        JPanel form = buildForm(
            new String[]{"Full Name:", "Email:", "Password:", "Joined Date (YYYY-MM-DD):"},
            new java.awt.Component[]{nameF, emailF, passF, dateF});

        if (JOptionPane.showConfirmDialog(this, form, "Add New Scheduler",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String result = controller.handleAddScheduler(
                nameF.getText().trim(), emailF.getText().trim(),
                new String(passF.getPassword()).trim(), dateF.getText().trim());
            if ("SUCCESS".equals(result)) { refresh(); ok("Scheduler added successfully!"); }
            else err(result);
        }
    }

    private void setStatus(boolean block) {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select a user first."); return; }
        String id   = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        String msg  = block ? "Block user " + name + "?" : "Unblock user " + name + "?";
        if (JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String result = block ? controller.handleBlockUser(id) : controller.handleUnblockUser(id);
            if ("SUCCESS".equals(result)) refresh();
            else err(result);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select a user first."); return; }
        String id   = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        if (JOptionPane.showConfirmDialog(this, "Permanently delete " + name + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            String result = controller.handleDeleteUser(id);
            if ("SUCCESS".equals(result)) { refresh(); ok("User deleted."); }
            else err(result);
        }
    }

    private JPanel buildForm(String[] labels, java.awt.Component[] fields) {
        JPanel f = new JPanel(new GridBagLayout());
        f.setBorder(new EmptyBorder(10, 10, 5, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,5,6,5); g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            g.gridx=0; g.gridy=i; g.weightx=0.38; f.add(new JLabel(labels[i]), g);
            g.gridx=1; g.weightx=0.62; f.add(fields[i], g);
        }
        return f;
    }

    private DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(243, 240, 255));
                if (c == 4 && val != null)
                    comp.setForeground(val.toString().equals("Active") ? new Color(0, 130, 0) : new Color(180, 0, 0));
                else comp.setForeground(Color.BLACK);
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
        b.setPreferredSize(new Dimension(145, 32));
        return b;
    }
    private void warn(String m){ JOptionPane.showMessageDialog(this,m,"Notice",JOptionPane.WARNING_MESSAGE); }
    private void ok(String m)  { JOptionPane.showMessageDialog(this,m,"Success",JOptionPane.INFORMATION_MESSAGE); }
    private void err(String m) { JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE); }
}
