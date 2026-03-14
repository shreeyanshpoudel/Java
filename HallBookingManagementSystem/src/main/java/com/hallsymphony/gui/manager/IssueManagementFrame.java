package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.user.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class IssueManagementFrame extends JPanel {

    private final ManagerController controller;
    private JTable table;
    private DefaultTableModel model;

    public IssueManagementFrame(ManagerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
    }

    private void build() {
        add(new JLabel("Issue Management"), BorderLayout.NORTH);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnAssign  = new JButton("Assign Scheduler");
        JButton btnUpdate  = new JButton("Update Status");
        JButton btnRefresh = new JButton("Refresh");
        btns.add(btnAssign); btns.add(btnUpdate); btns.add(btnRefresh);
        add(btns, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Issue ID", "Booking ID", "Customer ID", "Hall ID", "Description",
                         "Raised Date", "Status", "Assigned Scheduler", "Manager Response"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("  Select an issue, then assign a scheduler or update its status."), BorderLayout.SOUTH);

        refresh();
        btnAssign.addActionListener(e -> showAssignDialog());
        btnUpdate.addActionListener(e -> showUpdateDialog());
        btnRefresh.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        for (Issue i : controller.handleViewAllIssues())
            model.addRow(new Object[]{i.getIssueId(), i.getBookingId(), i.getCustomerId(), i.getHallId(),
                i.getDescription(), i.getRaisedDate(), i.getIssueStatus().display(),
                i.getAssignedSchedulerId(), i.getManagerResponse()});
    }

    private void showAssignDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an issue first."); return; }
        String issueId = (String) model.getValueAt(row, 0);

        List<User> schedulers = controller.handleViewSchedulers();
        if (schedulers.isEmpty()) { JOptionPane.showMessageDialog(this, "No schedulers available."); return; }

        JComboBox<String> schedBox = new JComboBox<>();
        for (User s : schedulers) schedBox.addItem(s.getUserId() + " - " + s.getFullName());

        String current = (String) model.getValueAt(row, 7);
        if (current != null && !current.isEmpty())
            for (int i = 0; i < schedBox.getItemCount(); i++)
                if (((String) schedBox.getItemAt(i)).startsWith(current)) { schedBox.setSelectedIndex(i); break; }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.weightx = 0.35; form.add(new JLabel("Issue ID:"), g);
        g.gridx = 1; g.weightx = 0.65; form.add(new JLabel(issueId), g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Assign Scheduler:"), g);
        g.gridx = 1; form.add(schedBox, g);

        if (JOptionPane.showConfirmDialog(this, form, "Assign Scheduler", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String schedulerId = ((String) schedBox.getSelectedItem()).split(" - ")[0];
            String r = controller.handleAssignScheduler(issueId, schedulerId);
            if ("SUCCESS".equals(r)) { refresh(); JOptionPane.showMessageDialog(this, "Scheduler assigned."); }
            else JOptionPane.showMessageDialog(this, r, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showUpdateDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an issue first."); return; }
        String issueId = (String) model.getValueAt(row, 0);

        String[] statuses = {"In Progress", "Done", "Closed", "Cancelled"};
        JComboBox<String> statusBox = new JComboBox<>(statuses);
        String cur = (String) model.getValueAt(row, 6);
        for (int i = 0; i < statuses.length; i++)
            if (statuses[i].equals(cur)) { statusBox.setSelectedIndex(i); break; }

        JTextArea responseArea = new JTextArea(3, 26);
        responseArea.setLineWrap(true); responseArea.setWrapStyleWord(true);
        responseArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        String existing = (String) model.getValueAt(row, 8);
        if (existing != null) responseArea.setText(existing);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.weightx = 0.35; form.add(new JLabel("Issue ID:"), g);
        g.gridx = 1; g.weightx = 0.65; form.add(new JLabel(issueId), g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("New Status:"), g);
        g.gridx = 1; form.add(statusBox, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Manager Response:"), g);
        g.gridx = 1; form.add(new JScrollPane(responseArea), g);

        if (JOptionPane.showConfirmDialog(this, form, "Update Issue - " + issueId,
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String r = controller.handleUpdateIssueStatus(issueId, (String) statusBox.getSelectedItem(), responseArea.getText().trim());
            if ("SUCCESS".equals(r)) { refresh(); JOptionPane.showMessageDialog(this, "Issue updated."); }
            else JOptionPane.showMessageDialog(this, r, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
