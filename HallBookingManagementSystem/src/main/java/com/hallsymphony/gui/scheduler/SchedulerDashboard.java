package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.service.HallService;
import com.hallsymphony.service.MaintenanceService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class SchedulerDashboard extends JFrame {

    private final SchedulerController controller;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private HallManagementFrame hallPanel;
    private MaintenanceFrame maintenancePanel;

    public SchedulerDashboard(SchedulerController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Scheduler Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(25, 42, 86));
        topBar.setPreferredSize(new Dimension(0, 55));
        topBar.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel titleLbl = new JLabel("Hall Symphony Inc.  |  Scheduler Dashboard");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));
        titleLbl.setForeground(Color.WHITE);

        JLabel userLbl = new JLabel("Logged in: " + controller.getScheduler().getFullName() + "   ");
        userLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        userLbl.setForeground(new Color(180, 210, 255));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(userLbl, BorderLayout.EAST);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(35, 55, 100));
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel menuLbl = new JLabel("  MENU");
        menuLbl.setFont(new Font("Arial", Font.BOLD, 11));
        menuLbl.setForeground(new Color(140, 170, 220));
        menuLbl.setBorder(new EmptyBorder(0, 15, 12, 0));
        sidebar.add(menuLbl);

        JButton btnHalls = sidebarBtn("🏛  Hall Management");
        JButton btnMaint = sidebarBtn("🔧  Maintenance Schedule");
        JButton btnLogout = sidebarBtn("🚪  Logout");
        btnLogout.setBackground(new Color(120, 35, 35));

        sidebar.add(btnHalls);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnMaint);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLogout);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(245, 247, 252));

        hallPanel       = new HallManagementFrame(controller);
        maintenancePanel = new MaintenanceFrame(controller);

        contentPanel.add(hallPanel,       "halls");
        contentPanel.add(maintenancePanel, "maintenance");

        root.add(topBar,       BorderLayout.NORTH);
        root.add(sidebar,      BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        add(root);

        show("halls");

        btnHalls.addActionListener(e -> show("halls"));
        btnMaint.addActionListener(e -> show("maintenance"));
        btnLogout.addActionListener(e -> logout());
    }

    private void show(String card) {
        cardLayout.show(contentPanel, card);
        if (card.equals("halls"))       hallPanel.refresh();
        if (card.equals("maintenance")) maintenancePanel.refresh();
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            com.hallsymphony.gui.login.LoginFrame login = new com.hallsymphony.gui.login.LoginFrame();
            login.setVisible(true);
        }
    }

    private JButton sidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(35, 55, 100));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(205, 42));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(5, 15, 5, 10));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!btn.getBackground().equals(new Color(120, 35, 35)))
                    btn.setBackground(new Color(50, 80, 145));
            }
            public void mouseExited(MouseEvent e) {
                if (!btn.getBackground().equals(new Color(120, 35, 35)))
                    btn.setBackground(new Color(35, 55, 100));
            }
        });
        return btn;
    }
}
