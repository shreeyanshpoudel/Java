package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Calendar;
import java.util.Map;

public class SalesDashboardFrame extends JPanel {

    private final ManagerController controller;
    private JLabel totalLbl, confirmedLbl, cancelledLbl, revenueLbl;
    private JComboBox<Integer> yearBox;
    private DefaultTableModel tableModel;

    public SalesDashboardFrame(ManagerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        build();
    }

    private void build() {
        add(new JLabel("Sales Report"), BorderLayout.NORTH);

        totalLbl     = new JLabel("0", SwingConstants.CENTER);
        confirmedLbl = new JLabel("0", SwingConstants.CENTER);
        cancelledLbl = new JLabel("0", SwingConstants.CENTER);
        revenueLbl   = new JLabel("RM 0.00", SwingConstants.CENTER);

        JPanel summary = new JPanel(new GridLayout(1, 4, 10, 0));
        summary.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        summary.add(summaryBox("Total Bookings", totalLbl));
        summary.add(summaryBox("Confirmed",      confirmedLbl));
        summary.add(summaryBox("Cancelled",      cancelledLbl));
        summary.add(summaryBox("Yearly Revenue", revenueLbl));

        JPanel yearBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        yearBar.add(new JLabel("Year:"));
        yearBox = new JComboBox<>();
        int thisYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int y = thisYear; y >= thisYear - 4; y--) yearBox.addItem(y);
        yearBar.add(yearBox);
        JButton loadBtn = new JButton("Load Report");
        yearBar.add(loadBtn);

        JPanel top = new JPanel(new BorderLayout());
        top.add(summary, BorderLayout.NORTH);
        top.add(yearBar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Month", "Bookings", "Revenue (RM)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        loadBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        totalLbl.setText(String.valueOf(controller.handleTotalBookings()));
        confirmedLbl.setText(String.valueOf(controller.handleConfirmedBookings()));
        cancelledLbl.setText(String.valueOf(controller.handleCancelledBookings()));

        int year = (Integer) yearBox.getSelectedItem();
        revenueLbl.setText(String.format("RM %.2f", controller.handleYearlySales(year)));

        tableModel.setRowCount(0);
        Map<String, Double>  revenueMap = controller.handleSalesMap(year);
        Map<String, Integer> countMap   = controller.handleBookingCountMap(year); // ← ADDED

        for (String month : revenueMap.keySet()) {
            int    count   = countMap.getOrDefault(month, 0);
            double revenue = revenueMap.getOrDefault(month, 0.0);
            // ← CHANGED: was hardcoded "-", now shows real count
            tableModel.addRow(new Object[]{
                    month,
                    String.valueOf(count),
                    String.format("%.2f", revenue)
            });
        }
    }

    private JPanel summaryBox(String label, JLabel valueLabel) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBorder(BorderFactory.createTitledBorder(label));
        valueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        p.add(valueLabel);
        return p;
    }
}