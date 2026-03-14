package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import javax.swing.*;
import java.awt.*;

public class CustomerDashboard extends JFrame {

    private final CustomerController controller;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private BookingFrame bookingPanel;
    private ReceiptFrame receiptPanel;
    private IssueFrame issuePanel;

    public CustomerDashboard(CustomerController controller) {
        this.controller = controller;
        setTitle("Hall Symphony - Customer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        bookingPanel = new BookingFrame(controller);
        receiptPanel = new ReceiptFrame(controller);
        issuePanel   = new IssueFrame(controller);
        content.add(bookingPanel, "booking");
        content.add(receiptPanel, "receipt");
        content.add(issuePanel,   "issue");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        top.add(new JLabel("Customer: " + controller.getCustomer().getFullName() + "  |"));
        JButton btnBook    = new JButton("Book a Hall");
        JButton btnMyBook  = new JButton("My Bookings");
        JButton btnIssues  = new JButton("My Issues");
        JButton btnLogout  = new JButton("Logout");
        top.add(btnBook); top.add(btnMyBook); top.add(btnIssues); top.add(btnLogout);

        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        show("booking");
        btnBook.addActionListener(e -> show("booking"));
        btnMyBook.addActionListener(e -> show("receipt"));
        btnIssues.addActionListener(e -> show("issue"));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                new com.hallsymphony.gui.login.LoginFrame().setVisible(true);
            }
        });
    }

    private void show(String card) {
        cardLayout.show(content, card);
        if (card.equals("booking")) bookingPanel.refresh();
        if (card.equals("receipt")) receiptPanel.refresh();
        if (card.equals("issue"))   issuePanel.refresh();
    }
}
