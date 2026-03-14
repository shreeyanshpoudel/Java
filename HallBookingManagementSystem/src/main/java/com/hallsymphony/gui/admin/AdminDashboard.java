package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private final AdminController controller;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private UserManagementFrame userPanel;
    private BookingOverviewFrame bookingPanel;

    public AdminDashboard(AdminController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        userPanel    = new UserManagementFrame(controller);
        bookingPanel = new BookingOverviewFrame(controller);
        content.add(userPanel,    "users");
        content.add(bookingPanel, "bookings");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        top.add(new JLabel("Admin: " + controller.getAdmin().getFullName() + "  |"));
        JButton btnUsers    = new JButton("User Management");
        JButton btnBookings = new JButton("Booking Overview");
        JButton btnLogout   = new JButton("Logout");
        top.add(btnUsers); top.add(btnBookings); top.add(btnLogout);

        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        show("users");
        btnUsers.addActionListener(e -> show("users"));
        btnBookings.addActionListener(e -> show("bookings"));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            }
        });
    }

    private void show(String card) {
        cardLayout.show(content, card);
        if (card.equals("users"))    userPanel.refresh();
        if (card.equals("bookings")) bookingPanel.refresh();
    }
}
