package com.hallsymphony.gui.admin;

import com.hallsymphony.controller.AdminController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class AdminDashboard extends JFrame {

    private final AdminController controller;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private UserManagementFrame userPanel;
    private BookingOverviewFrame bookingPanel;

    public AdminDashboard(AdminController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(74, 20, 140));
        top.setPreferredSize(new Dimension(0, 55));
        top.setBorder(new EmptyBorder(0, 20, 0, 20));
        JLabel title = new JLabel("Hall Symphony Inc.  |  Admin Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        JLabel userLbl = new JLabel("Admin: " + controller.getAdmin().getFullName() + "   ");
        userLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        userLbl.setForeground(new Color(220, 195, 255));
        top.add(title, BorderLayout.WEST);
        top.add(userLbl, BorderLayout.EAST);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(49, 27, 146));
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel menu = new JLabel("  MENU");
        menu.setFont(new Font("Arial", Font.BOLD, 11));
        menu.setForeground(new Color(179, 157, 219));
        menu.setBorder(new EmptyBorder(0, 15, 12, 0));
        sidebar.add(menu);

        JButton btnUsers   = sBtn("👥  User Management");
        JButton btnBookings = sBtn("📋  Booking Overview");
        JButton btnLogout  = sBtn("🚪  Logout");
        btnLogout.setBackground(new Color(120, 35, 35));

        sidebar.add(btnUsers);   sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnBookings); sidebar.add(Box.createVerticalGlue());
        sidebar.add(new JSeparator()); sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLogout);

        cardLayout    = new CardLayout();
        contentPanel  = new JPanel(cardLayout);
        userPanel     = new UserManagementFrame(controller);
        bookingPanel  = new BookingOverviewFrame(controller);
        contentPanel.add(userPanel,    "users");
        contentPanel.add(bookingPanel, "bookings");

        root.add(top, BorderLayout.NORTH);
        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        add(root);

        show("users");
        btnUsers.addActionListener(e -> show("users"));
        btnBookings.addActionListener(e -> show("bookings"));
        btnLogout.addActionListener(e -> logout());
    }

    private void show(String card) {
        cardLayout.show(contentPanel, card);
        if (card.equals("users"))    userPanel.refresh();
        if (card.equals("bookings")) bookingPanel.refresh();
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
        }
    }

    private JButton sBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.PLAIN, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(49, 27, 146));
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(205, 42));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(5, 15, 5, 10));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (!b.getBackground().equals(new Color(120,35,35))) b.setBackground(new Color(81,45,168)); }
            public void mouseExited(MouseEvent e)  { if (!b.getBackground().equals(new Color(120,35,35))) b.setBackground(new Color(49,27,146)); }
        });
        return b;
    }
}
