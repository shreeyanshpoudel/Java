package com.hallsymphony.gui.login;

import com.hallsymphony.controller.*;
import com.hallsymphony.model.user.*;
import com.hallsymphony.service.*;
import com.hallsymphony.gui.scheduler.SchedulerDashboard;
import com.hallsymphony.gui.customer.CustomerDashboard;
import com.hallsymphony.gui.admin.AdminDashboard;
import com.hallsymphony.gui.manager.ManagerDashboard;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JCheckBox showPass;
    private JLabel statusLabel;

    static final String BASE = "src/main/resources/data/";

    public LoginFrame() {
        setTitle("Login - Hall Symphony");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 340);
        setLocationRelativeTo(null);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 5, 6, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Welcome to Hall Symphony", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        panel.add(title, g);

        g.gridwidth = 1;
        roleCombo     = new JComboBox<>(new String[]{"Customer", "Scheduler", "Administrator", "Manager"});
        emailField    = new JTextField(20);
        passwordField = new JPasswordField(20);
        showPass      = new JCheckBox("Show Password");

        Object[][] rows = {{"Role:", roleCombo}, {"Username:", emailField}, {"Password:", passwordField}};
        for (int i = 0; i < rows.length; i++) {
            g.gridx = 0; g.gridy = i + 1; g.weightx = 0.3;
            panel.add(new JLabel((String) rows[i][0]), g);
            g.gridx = 1; g.weightx = 0.7;
            panel.add((Component) rows[i][1], g);
        }

        g.gridx = 1; g.gridy = 4; panel.add(showPass, g);

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        panel.add(statusLabel, g);

        JButton loginBtn = new JButton("Login");
        g.gridy = 6; panel.add(loginBtn, g);

        JButton regBtn = new JButton("New Customer? Register");
        g.gridy = 7; panel.add(regBtn, g);

        add(panel);

        showPass.addActionListener(e ->
                passwordField.setEchoChar(showPass.isSelected() ? (char) 0 : '\u2022'));
        loginBtn.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());
        regBtn.addActionListener(e -> showRegister());
    }

    private void login() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role     = (String) roleCombo.getSelectedItem();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            return;
        }

        UserService us = new UserService(BASE + "users.txt");
        User user = us.authenticateUser(email, password, role);

        if (user == null) {
            statusLabel.setText("Invalid " + role.toLowerCase() + " credentials or account blocked.");
            passwordField.setText("");
            return;
        }

        dispose();
        SwingUtilities.invokeLater(() -> launchDashboard(user, us));
    }

    private void launchDashboard(User user, UserService us) {
        HallService        hallSvc  = new HallService(BASE + "halls.txt");
        BookingService     bookSvc  = new BookingService(BASE + "bookings.txt");
        PaymentService     paySvc   = new PaymentService(BASE + "payments.txt");
        IssueService       issueSvc = new IssueService(BASE + "issues.txt");
        MaintenanceService maintSvc = new MaintenanceService(BASE + "maintenance.txt");
        ReportService      rptSvc   = new ReportService(bookSvc);

        if (user instanceof Scheduler) {
            // ← CHANGED: now passes bookSvc as 4th argument
            new SchedulerDashboard(
                    new SchedulerController((Scheduler) user, hallSvc, maintSvc, bookSvc)
            ).setVisible(true);

        } else if (user instanceof Customer) {
            new CustomerDashboard(
                    new CustomerController((Customer) user, hallSvc, bookSvc, paySvc, issueSvc)
            ).setVisible(true);

        } else if (user instanceof Administrator) {
            new AdminDashboard(
                    new AdminController((Administrator) user, us, bookSvc)
            ).setVisible(true);

        } else if (user instanceof Manager) {
            new ManagerDashboard(
                    new ManagerController((Manager) user, issueSvc, rptSvc, us)
            ).setVisible(true);
        }
    }

    private void showRegister() {
        JTextField nameF  = new JTextField(20);
        JTextField emailF = new JTextField(20);
        JPasswordField passF = new JPasswordField(20);
        JTextField phoneF = new JTextField(20);
        JTextField addrF  = new JTextField(20);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"Full Name:", "Email:", "Password (min 6):", "Phone:", "Address:"};
        Component[] fields = {nameF, emailF, passF, phoneF, addrF};
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0.35; form.add(new JLabel(labels[i]), g);
            g.gridx = 1; g.weightx = 0.65; form.add(fields[i], g);
        }

        if (JOptionPane.showConfirmDialog(this, form, "Register New Customer",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            boolean ok = new UserService(BASE + "users.txt").registerCustomer(
                    nameF.getText().trim(),
                    emailF.getText().trim(),
                    new String(passF.getPassword()).trim(),
                    phoneF.getText().trim(),
                    addrF.getText().trim());
            if (ok)
                JOptionPane.showMessageDialog(this, "Registered! You can now log in.");
            else
                JOptionPane.showMessageDialog(this, "Failed. Email may exist or password too short.",
                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}