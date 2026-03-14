package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;
import java.util.Calendar;

public class SalesDashboardFrame extends JPanel {

    private final ManagerController controller;
    private JLabel totalBookingsLbl, confirmedLbl, cancelledLbl, yearlySalesLbl;
    private BarChartPanel chartPanel;
    private JComboBox<Integer> yearBox;

    public SalesDashboardFrame(ManagerController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Sales Report & Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(136, 14, 79));
        title.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setBackground(new Color(255, 245, 245));
        totalBookingsLbl = new JLabel("0", SwingConstants.CENTER);
        confirmedLbl     = new JLabel("0", SwingConstants.CENTER);
        cancelledLbl     = new JLabel("0", SwingConstants.CENTER);
        yearlySalesLbl   = new JLabel("RM 0.00", SwingConstants.CENTER);

        cards.add(summaryCard("Total Bookings",    totalBookingsLbl, new Color(33, 150, 243)));
        cards.add(summaryCard("Confirmed",         confirmedLbl,     new Color(76, 175, 80)));
        cards.add(summaryCard("Cancelled",         cancelledLbl,     new Color(244, 67, 54)));
        cards.add(summaryCard("Yearly Revenue",    yearlySalesLbl,   new Color(156, 39, 176)));

        JPanel yearBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        yearBar.setBackground(new Color(255, 245, 245));
        yearBar.add(new JLabel("Year:"));
        yearBox = new JComboBox<>();
        int thisYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int y = thisYear; y >= thisYear - 4; y--) yearBox.addItem(y);
        yearBar.add(yearBox);
        JButton loadBtn = new JButton("Load Report");
        loadBtn.setBackground(new Color(136, 14, 79));
        loadBtn.setForeground(Color.WHITE);
        loadBtn.setFocusPainted(false); loadBtn.setBorderPainted(false);
        loadBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        yearBar.add(loadBtn);

        chartPanel = new BarChartPanel();
        chartPanel.setPreferredSize(new Dimension(0, 280));
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 180, 200)));

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setBackground(new Color(255, 245, 245));
        north.add(title,   BorderLayout.NORTH);
        north.add(cards,   BorderLayout.CENTER);
        north.add(yearBar, BorderLayout.SOUTH);

        add(north,       BorderLayout.NORTH);
        add(chartPanel,  BorderLayout.CENTER);

        loadBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        totalBookingsLbl.setText(String.valueOf(controller.handleTotalBookings()));
        confirmedLbl.setText(String.valueOf(controller.handleConfirmedBookings()));
        cancelledLbl.setText(String.valueOf(controller.handleCancelledBookings()));

        int year = (Integer) yearBox.getSelectedItem();
        double yearly = controller.handleYearlySales(year);
        yearlySalesLbl.setText(String.format("RM %.2f", yearly));

        Map<String, Double> monthlyData = controller.handleSalesMap(year);
        chartPanel.setData(monthlyData, year);
        chartPanel.repaint();
    }

    private JPanel summaryCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        card.setPreferredSize(new Dimension(0, 90));

        valueLabel.setFont(new Font("Arial", Font.BOLD, 26));
        valueLabel.setForeground(Color.WHITE);

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.PLAIN, 12));
        lbl.setForeground(new Color(255, 255, 255, 200));

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lbl,        BorderLayout.SOUTH);
        return card;
    }

    static class BarChartPanel extends JPanel {
        private Map<String, Double> data;
        private int year;

        public void setData(Map<String, Double> data, int year) {
            this.data = data;
            this.year = year;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString("No sales data available.", getWidth()/2 - 80, getHeight()/2);
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int padL = 70, padR = 20, padT = 30, padB = 50;
            int chartW = w - padL - padR;
            int chartH = h - padT - padB;

            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.setColor(new Color(136, 14, 79));
            g2.drawString("Monthly Sales — " + year, padL, padT - 8);

            double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
            if (max == 0) max = 1;

            g2.setColor(new Color(230, 200, 220));
            for (int i = 0; i <= 4; i++) {
                int y = padT + chartH - (int)(chartH * i / 4.0);
                g2.drawLine(padL, y, padL + chartW, y);
                g2.setColor(new Color(120, 80, 100));
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(String.format("%.0f", max * i / 4), 4, y + 4);
                g2.setColor(new Color(230, 200, 220));
            }

            String[] keys = data.keySet().toArray(new String[0]);
            int barW = chartW / keys.length;
            Color barColor = new Color(136, 14, 79);
            Color barHover = new Color(183, 28, 28);

            for (int i = 0; i < keys.length; i++) {
                double val = data.get(keys[i]);
                int barH2  = (int)(chartH * (val / max));
                int x      = padL + i * barW + barW / 4;
                int y      = padT + chartH - barH2;

                g2.setColor(i % 2 == 0 ? barColor : barHover);
                g2.fillRoundRect(x, y, barW / 2, barH2, 6, 6);

                g2.setColor(new Color(80, 40, 60));
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(keys[i], x + 2, padT + chartH + 15);

                if (val > 0) {
                    g2.setColor(new Color(60, 0, 40));
                    g2.setFont(new Font("Arial", Font.BOLD, 9));
                    String s = String.format("%.0f", val);
                    g2.drawString(s, x, y - 4);
                }
            }

            g2.setColor(new Color(136, 14, 79));
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(padL, padT, padL, padT + chartH);
            g2.drawLine(padL, padT + chartH, padL + chartW, padT + chartH);
        }
    }
}
