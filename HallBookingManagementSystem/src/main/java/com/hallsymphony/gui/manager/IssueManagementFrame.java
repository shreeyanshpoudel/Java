package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.issue.IssueStatus;
import com.hallsymphony.model.user.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class IssueManagementFrame extends JPanel {

    private final ManagerController controller;
    private JTable table;
    private DefaultTableModel model;

    public IssueManagementFrame(ManagerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Issue Management");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(136, 14, 79));
        title.setBorder(new EmptyBorder(0, 0, 12, 0));

        model = new DefaultTableModel(
            new String[]{"Issue ID", "Booking ID", "Customer ID", "Hall ID", "Description",
                         "Raised Date", "Status", "Assigned Scheduler", "Manager Response"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(136, 14, 79));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(255, 205, 220));
        table.setDefaultRenderer(Object.class, statusRenderer());
        int[] w = {75, 85, 90, 70, 200, 130, 100, 140, 180};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnBar.setBackground(new Color(255, 245, 245));
        JButton assignBtn   = btn("👤  Assign Scheduler",  new Color(136, 14, 79));
        JButton updateBtn   = btn("✏  Update Status",      new Color(180, 60, 0));
        JButton refreshBtn  = btn("↻  Refresh",            new Color(60, 60, 60));
        btnBar.add(assignBtn); btnBar.add(updateBtn); btnBar.add(refreshBtn);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(255, 245, 245));
        north.add(title,  BorderLayout.NORTH);
        north.add(btnBar, BorderLayout.SOUTH);

        add(north,                  BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("  Select an issue and assign a scheduler or update its resolution status.");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        assignBtn.addActionListener(e -> showAssignDialog());
        updateBtn.addActionListener(e -> showUpdateDialog());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Issue i : controller.handleViewAllIssues())
            model.addRow(new Object[]{
                i.getIssueId(), i.getBookingId(), i.getCustomerId(), i.getHallId(),
                i.getDescription(), i.getRaisedDate(), i.getIssueStatus().display(),
                i.getAssignedSchedulerId(), i.getManagerResponse()
            });
    }

    private void showAssignDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select an issue first."); return; }
        String issueId = (String) model.getValueAt(row, 0);

        List<User> schedulers = controller.handleViewSchedulers();
        if (schedulers.isEmpty()) { warn("No schedulers available."); return; }

        JComboBox<String> schedBox = new JComboBox<>();
        for (User s : schedulers)
            schedBox.addItem(s.getUserId() + " - " + s.getFullName());

        String current = (String) model.getValueAt(row, 7);
        if (current != null && !current.isEmpty()) {
            for (int i = 0; i < schedBox.getItemCount(); i++)
                if (((String) schedBox.getItemAt(i)).startsWith(current))
                { schedBox.setSelectedIndex(i); break; }
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 5, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx=0; g.gridy=0; g.weightx=0.35; form.add(new JLabel("Issue ID:"), g);
        g.gridx=1; g.weightx=0.65; form.add(new JLabel(issueId), g);
        g.gridx=0; g.gridy=1; form.add(new JLabel("Assign Scheduler:"), g);
        g.gridx=1; form.add(schedBox, g);

        if (JOptionPane.showConfirmDialog(this, form, "Assign Scheduler",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String schedulerId = ((String) schedBox.getSelectedItem()).split(" - ")[0];
            String result = controller.handleAssignScheduler(issueId, schedulerId);
            if ("SUCCESS".equals(result)) { refresh(); ok("Scheduler assigned!"); }
            else err(result);
        }
    }

    private void showUpdateDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select an issue first."); return; }
        String issueId = (String) model.getValueAt(row, 0);

        String[] statuses = {"In Progress", "Done", "Closed", "Cancelled"};
        JComboBox<String> statusBox = new JComboBox<>(statuses);
        String cur = (String) model.getValueAt(row, 6);
        for (int i = 0; i < statuses.length; i++)
            if (statuses[i].equals(cur)) { statusBox.setSelectedIndex(i); break; }

        JTextArea responseArea = new JTextArea(3, 28);
        responseArea.setLineWrap(true); responseArea.setWrapStyleWord(true);
        responseArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        String existingResp = (String) model.getValueAt(row, 8);
        if (existingResp != null) responseArea.setText(existingResp);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 5, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx=0; g.gridy=0; g.weightx=0.35; form.add(new JLabel("Issue ID:"), g);
        g.gridx=1; g.weightx=0.65; form.add(new JLabel(issueId), g);
        g.gridx=0; g.gridy=1; form.add(new JLabel("New Status:"), g);
        g.gridx=1; form.add(statusBox, g);
        g.gridx=0; g.gridy=2; form.add(new JLabel("Manager Response:"), g);
        g.gridx=1; form.add(new JScrollPane(responseArea), g);

        if (JOptionPane.showConfirmDialog(this, form, "Update Issue - " + issueId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String status   = (String) statusBox.getSelectedItem();
            String response = responseArea.getText().trim();
            String result   = controller.handleUpdateIssueStatus(issueId, status, response);
            if ("SUCCESS".equals(result)) { refresh(); ok("Issue updated!"); }
            else err(result);
        }
    }

    private DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(255, 245, 248));
                if (c == 6 && val != null) {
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

    private JButton btn(String t, Color bg) {
        JButton b = new JButton(t);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(175, 32));
        return b;
    }
    private void warn(String m){ JOptionPane.showMessageDialog(this,m,"Notice",JOptionPane.WARNING_MESSAGE); }
    private void ok(String m)  { JOptionPane.showMessageDialog(this,m,"Success",JOptionPane.INFORMATION_MESSAGE); }
    private void err(String m) { JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE); }
}
