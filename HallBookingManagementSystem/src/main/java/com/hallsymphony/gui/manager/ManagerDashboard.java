package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class ManagerDashboard extends JFrame {

    private final ManagerController controller;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private SalesDashboardFrame salesPanel;
    private IssueManagementFrame issuePanel;

    public ManagerDashboard(ManagerController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Manager Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(183, 28, 28));
        top.setPreferredSize(new Dimension(0, 55));
        top.setBorder(new EmptyBorder(0, 20, 0, 20));
        JLabel title = new JLabel("Hall Symphony Inc.  |  Manager Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        JLabel userLbl = new JLabel("Manager: " + controller.getManager().getFullName() + "   ");
        userLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        userLbl.setForeground(new Color(255, 205, 210));
        top.add(title, BorderLayout.WEST);
        top.add(userLbl, BorderLayout.EAST);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(136, 14, 79));
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel menu = new JLabel("  MENU");
        menu.setFont(new Font("Arial", Font.BOLD, 11));
        menu.setForeground(new Color(255, 180, 200));
        menu.setBorder(new EmptyBorder(0, 15, 12, 0));
        sidebar.add(menu);

        JButton btnSales  = sBtn("📊  Sales Report");
        JButton btnIssues = sBtn("⚠  Issue Management");
        JButton btnLogout = sBtn("🚪  Logout");
        btnLogout.setBackground(new Color(80, 20, 20));

        sidebar.add(btnSales);  sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnIssues); sidebar.add(Box.createVerticalGlue());
        sidebar.add(new JSeparator()); sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLogout);

        cardLayout  = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        salesPanel  = new SalesDashboardFrame(controller);
        issuePanel  = new IssueManagementFrame(controller);
        contentPanel.add(salesPanel,  "sales");
        contentPanel.add(issuePanel,  "issues");

        root.add(top, BorderLayout.NORTH);
        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        add(root);

        show("sales");
        btnSales.addActionListener(e -> show("sales"));
        btnIssues.addActionListener(e -> show("issues"));
        btnLogout.addActionListener(e -> logout());
    }

    private void show(String card) {
        cardLayout.show(contentPanel, card);
        if (card.equals("sales"))  salesPanel.refresh();
        if (card.equals("issues")) issuePanel.refresh();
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
        b.setBackground(new Color(136, 14, 79));
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(205, 42));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(5, 15, 5, 10));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (!b.getBackground().equals(new Color(80,20,20))) b.setBackground(new Color(173,20,87)); }
            public void mouseExited(MouseEvent e)  { if (!b.getBackground().equals(new Color(80,20,20))) b.setBackground(new Color(136,14,79)); }
        });
        return b;
    }
}
