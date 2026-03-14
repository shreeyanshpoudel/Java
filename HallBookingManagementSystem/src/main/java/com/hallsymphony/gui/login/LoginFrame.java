package com.hallsymphony.gui.login;

import com.hallsymphony.controller.*;
import com.hallsymphony.model.user.*;
import com.hallsymphony.service.*;
import com.hallsymphony.gui.scheduler.SchedulerDashboard;
import com.hallsymphony.gui.customer.CustomerDashboard;
import com.hallsymphony.gui.admin.AdminDashboard;
import com.hallsymphony.gui.manager.ManagerDashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JLabel statusLabel;

    static final String BASE = "src/main/resources/data/";

    public LoginFrame() {
        setTitle("Hall Symphony Inc. - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(490, 450);
        setLocationRelativeTo(null);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(25, 42, 86));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 42, 86));
        header.setBorder(new EmptyBorder(28, 30, 18, 30));
        JLabel title = new JLabel("Hall Symphony Inc.", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Hall Booking Management System", SwingConstants.CENTER);
        sub.setFont(new Font("Arial", Font.PLAIN, 13));
        sub.setForeground(new Color(180, 200, 255));
        header.add(title, BorderLayout.CENTER);
        header.add(sub,   BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(22, 40, 16, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        roleCombo     = new JComboBox<>(new String[]{"Customer","Scheduler","Administrator","Manager"});
        emailField    = new JTextField();
        passwordField = new JPasswordField();

        Object[][] rows = {{"Role:", roleCombo}, {"Email:", emailField}, {"Password:", passwordField}};
        for (int i = 0; i < rows.length; i++) {
            g.gridx=0; g.gridy=i; g.weightx=0.3; form.add(new JLabel((String)rows[i][0]), g);
            g.gridx=1; g.weightx=0.7; form.add((Component)rows[i][1], g);
        }

        g.gridx=0; g.gridy=3; g.gridwidth=2; g.insets=new Insets(14,5,4,5);
        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setBackground(new Color(25,42,86)); loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Arial",Font.BOLD,14)); loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        form.add(loginBtn, g);

        g.gridy=4; g.insets=new Insets(2,5,2,5);
        JButton regBtn = new JButton("New customer? Register here");
        regBtn.setBackground(Color.WHITE); regBtn.setForeground(new Color(25,42,86));
        regBtn.setFont(new Font("Arial",Font.PLAIN,12)); regBtn.setFocusPainted(false); regBtn.setBorderPainted(false);
        regBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        form.add(regBtn, g);

        g.gridy=5; g.insets=new Insets(4,5,4,5);
        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("Arial",Font.ITALIC,12));
        form.add(statusLabel, g);


        root.add(header, BorderLayout.NORTH);
        root.add(form,   BorderLayout.CENTER);
        add(root);

        loginBtn.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());
        regBtn.addActionListener(e -> showRegister());
    }

    private void login() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role     = (String) roleCombo.getSelectedItem();
        if (email.isEmpty() || password.isEmpty()) { statusLabel.setText("Please enter email and password."); return; }

        UserService userService = new UserService(BASE + "users.txt");
        User user = userService.authenticateUser(email, password, role);
        if (user == null) { statusLabel.setText("Invalid credentials or account blocked."); passwordField.setText(""); return; }

        dispose();
        SwingUtilities.invokeLater(() -> launchDashboard(user, userService));
    }

    private void launchDashboard(User user, UserService userService) {
        HallService     hallSvc  = new HallService(BASE + "halls.txt");
        BookingService  bookSvc  = new BookingService(BASE + "bookings.txt");
        PaymentService  paySvc   = new PaymentService(BASE + "payments.txt");
        IssueService    issueSvc = new IssueService(BASE + "issues.txt");
        MaintenanceService maintSvc = new MaintenanceService(BASE + "maintenance.txt");
        ReportService   rptSvc   = new ReportService(bookSvc);

        if (user instanceof Scheduler) {
            new SchedulerDashboard(new SchedulerController((Scheduler)user, hallSvc, maintSvc)).setVisible(true);
        } else if (user instanceof Customer) {
            new CustomerDashboard(new CustomerController((Customer)user, hallSvc, bookSvc, paySvc, issueSvc)).setVisible(true);
        } else if (user instanceof Administrator) {
            new AdminDashboard(new AdminController((Administrator)user, userService, bookSvc)).setVisible(true);
        } else if (user instanceof Manager) {
            new ManagerDashboard(new ManagerController((Manager)user, issueSvc, rptSvc, userService)).setVisible(true);
        }
    }

    private void showRegister() {
        JTextField nameF  = new JTextField(20);
        JTextField emailF = new JTextField(20);
        JPasswordField passF = new JPasswordField(20);
        JTextField phoneF = new JTextField(20);
        JTextField addrF  = new JTextField(20);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10,10,5,10));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,5,6,5); g.fill = GridBagConstraints.HORIZONTAL;
        String[] labels = {"Full Name:","Email:","Password (min 6):","Phone Number:","Address:"};
        Component[] fields = {nameF,emailF,passF,phoneF,addrF};
        for (int i=0; i<labels.length; i++) {
            g.gridx=0; g.gridy=i; g.weightx=0.38; form.add(new JLabel(labels[i]),g);
            g.gridx=1; g.weightx=0.62; form.add(fields[i],g);
        }

        if (JOptionPane.showConfirmDialog(this, form, "Register New Customer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            UserService us = new UserService(BASE + "users.txt");
            boolean ok = us.registerCustomer(
                nameF.getText().trim(), emailF.getText().trim(),
                new String(passF.getPassword()).trim(),
                phoneF.getText().trim(), addrF.getText().trim());
            if (ok) JOptionPane.showMessageDialog(this, "Registration successful! You can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            else    JOptionPane.showMessageDialog(this, "Registration failed. Email may already be registered or password too short.", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new LoginFrame().setVisible(true);
        });
    }
}
