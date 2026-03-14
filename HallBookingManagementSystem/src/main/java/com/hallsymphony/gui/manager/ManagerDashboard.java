package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;
import javax.swing.*;
import java.awt.*;

public class ManagerDashboard extends JFrame {

    private final ManagerController controller;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private SalesDashboardFrame salesPanel;
    private IssueManagementFrame issuePanel;

    public ManagerDashboard(ManagerController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        salesPanel = new SalesDashboardFrame(controller);
        issuePanel = new IssueManagementFrame(controller);
        content.add(salesPanel, "sales");
        content.add(issuePanel, "issues");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        top.add(new JLabel("Manager: " + controller.getManager().getFullName() + "  |"));
        JButton btnSales  = new JButton("Sales Report");
        JButton btnIssues = new JButton("Issue Management");
        JButton btnLogout = new JButton("Logout");
        top.add(btnSales); top.add(btnIssues); top.add(btnLogout);

        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        show("sales");
        btnSales.addActionListener(e -> show("sales"));
        btnIssues.addActionListener(e -> show("issues"));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            }
        });
    }

    private void show(String card) {
        cardLayout.show(content, card);
        if (card.equals("sales"))  salesPanel.refresh();
        if (card.equals("issues")) issuePanel.refresh();
    }
}
