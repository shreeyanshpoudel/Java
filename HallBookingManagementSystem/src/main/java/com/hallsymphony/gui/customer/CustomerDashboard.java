package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class CustomerDashboard extends JFrame {

    private final CustomerController controller;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private BookingFrame bookingPanel;
    private ReceiptFrame receiptPanel;
    private IssueFrame issuePanel;

    public CustomerDashboard(CustomerController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Customer Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(0, 105, 92));
        top.setPreferredSize(new Dimension(0, 55));
        top.setBorder(new EmptyBorder(0, 20, 0, 20));
        JLabel title = new JLabel("Hall Symphony Inc.  |  Customer Portal");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        JLabel userLbl = new JLabel("Welcome, " + controller.getCustomer().getFullName() + "   ");
        userLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        userLbl.setForeground(new Color(178, 255, 240));
        top.add(title, BorderLayout.WEST);
        top.add(userLbl, BorderLayout.EAST);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(0, 77, 64));
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel menu = new JLabel("  MENU");
        menu.setFont(new Font("Arial", Font.BOLD, 11));
        menu.setForeground(new Color(128, 203, 196));
        menu.setBorder(new EmptyBorder(0, 15, 12, 0));
        sidebar.add(menu);

        JButton btnBook    = sBtn("📋  Book a Hall");
        JButton btnReceipt = sBtn("🧾  My Bookings");
        JButton btnIssue   = sBtn("⚠  My Issues");
        JButton btnLogout  = sBtn("🚪  Logout");
        btnLogout.setBackground(new Color(120, 35, 35));

        sidebar.add(btnBook);    sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnReceipt); sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnIssue);   sidebar.add(Box.createVerticalGlue());
        sidebar.add(new JSeparator()); sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLogout);

        cardLayout    = new CardLayout();
        contentPanel  = new JPanel(cardLayout);
        bookingPanel  = new BookingFrame(controller);
        receiptPanel  = new ReceiptFrame(controller);
        issuePanel    = new IssueFrame(controller);

        contentPanel.add(bookingPanel,  "booking");
        contentPanel.add(receiptPanel,  "receipt");
        contentPanel.add(issuePanel,    "issue");

        root.add(top, BorderLayout.NORTH);
        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        add(root);

        show("booking");
        btnBook.addActionListener(e -> show("booking"));
        btnReceipt.addActionListener(e -> show("receipt"));
        btnIssue.addActionListener(e -> show("issue"));
        btnLogout.addActionListener(e -> logout());
    }

    private void show(String card) {
        cardLayout.show(contentPanel, card);
        if (card.equals("booking"))  bookingPanel.refresh();
        if (card.equals("receipt"))  receiptPanel.refresh();
        if (card.equals("issue"))    issuePanel.refresh();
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
        b.setBackground(new Color(0, 77, 64));
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(205, 42));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(5, 15, 5, 10));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (!b.getBackground().equals(new Color(120,35,35))) b.setBackground(new Color(0,121,107)); }
            public void mouseExited(MouseEvent e)  { if (!b.getBackground().equals(new Color(120,35,35))) b.setBackground(new Color(0,77,64)); }
        });
        return b;
    }
}
