package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import javax.swing.*;
import java.awt.*;

public class SchedulerDashboard extends JFrame {

    private final SchedulerController controller;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private HallManagementFrame hallPanel;
    private MaintenanceFrame maintenancePanel;

    public SchedulerDashboard(SchedulerController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Scheduler");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        hallPanel        = new HallManagementFrame(controller);
        maintenancePanel = new MaintenanceFrame(controller);
        content.add(hallPanel,        "halls");
        content.add(maintenancePanel, "maintenance");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        top.add(new JLabel("Scheduler: " + controller.getScheduler().getFullName() + "  |"));
        JButton btnHalls  = new JButton("Hall Management");
        JButton btnMaint  = new JButton("Maintenance");
        JButton btnLogout = new JButton("Logout");
        top.add(btnHalls); top.add(btnMaint); top.add(btnLogout);

        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        show("halls");
        btnHalls.addActionListener(e -> show("halls"));
        btnMaint.addActionListener(e -> show("maintenance"));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            }
        });
    }

    private void show(String card) {
        cardLayout.show(content, card);
        if (card.equals("halls"))       hallPanel.refresh();
        if (card.equals("maintenance")) maintenancePanel.refresh();
    }
}