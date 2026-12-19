package com.foodwaste.ui;

import javax.swing.*;
import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class MainFrame extends JFrame {
    private static final Color APP_BACKGROUND = new Color(245, 245, 247);
    private static final Color PRIMARY_TEXT = new Color(28, 28, 30);
    private static final Color SECONDARY_TEXT = new Color(99, 99, 102);

    public MainFrame() {
        super("Smart Stock & Food Waste Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.setBackground(APP_BACKGROUND);
        tabs.setForeground(PRIMARY_TEXT);
        tabs.setBorder(BorderFactory.createEmptyBorder(10, 18, 18, 18));
        tabs.addTab("Dashboard", new DashboardPanel());
        tabs.addTab("Bahan Baku", new IngredientPanel());
        tabs.addTab("Supplier", new SupplierPanel());
        tabs.addTab("Barang Masuk (Batch)", new BatchPanel());
        tabs.addTab("Pemakaian", new UsagePanel());
        tabs.addTab("Laporan Waste", new ReportPanel());

        // Setiap pindah tab, data tab itu dimuat ulang (di background thread)
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Refreshable r) r.refresh();
        });
        ((Refreshable) tabs.getComponentAt(1)).refresh();   // pre-load tabel bahan

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(250, 250, 252));
        titleBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 234)),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        JPanel windowControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        windowControls.setOpaque(false);
        windowControls.add(new WindowDot(new Color(255, 95, 87)));
        windowControls.add(new WindowDot(new Color(254, 188, 46)));
        windowControls.add(new WindowDot(new Color(40, 200, 64)));
        titleBar.add(windowControls, BorderLayout.WEST);

        JLabel barTitle = new JLabel("FoodWasteTracker", SwingConstants.CENTER);
        barTitle.setForeground(SECONDARY_TEXT);
        barTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleBar.add(barTitle, BorderLayout.CENTER);

        JLabel connection = new JLabel("LOCAL  •  XAMPP");
        connection.setForeground(SECONDARY_TEXT);
        connection.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleBar.add(connection, BorderLayout.EAST);
        header.add(titleBar, BorderLayout.NORTH);

        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setBackground(Color.WHITE);
        heading.setBorder(BorderFactory.createEmptyBorder(22, 30, 20, 30));
        JLabel title = new JLabel("Smart Stock & Food Waste Tracker");
        title.setForeground(PRIMARY_TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Pantau stok, tanggal kedaluwarsa, dan bahan terbuang.");
        subtitle.setForeground(SECONDARY_TEXT);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        heading.add(title, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.SOUTH);
        header.add(heading, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(APP_BACKGROUND);
        content.add(header, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);
        setContentPane(content);
        setMinimumSize(new Dimension(980, 600));
        setSize(1120, 680);
        setLocationRelativeTo(null);
    }

    private static final class WindowDot extends JComponent {
        private final Color color;

        private WindowDot(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(12, 12));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
        }
    }
}
