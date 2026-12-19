package com.foodwaste.ui;

import com.foodwaste.model.Batch;
import com.foodwaste.service.ExpiryScanner;
import com.foodwaste.service.ExpiryScanner.Snapshot;
import com.foodwaste.util.Async;
import com.foodwaste.util.Fmt;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends JPanel implements Refreshable {
    private final ExpiryScanner scanner = new ExpiryScanner();
    private final DefaultTableModel model = UiUtil.model(
            "Bahan", "Supplier", "Sisa", "Kedaluwarsa", "Sisa Hari", "Status", "Saran Tindakan");
    private final JTable table = new JTable(model);
    private final JLabel cardExpired = card(new Color(255, 241, 240), new Color(194, 32, 45));
    private final JLabel cardSoon = card(new Color(255, 248, 230), new Color(153, 82, 0));
    private final JLabel cardLow = card(new Color(235, 243, 255), new Color(0, 88, 190));
    private final JButton btnScan = UiUtil.primaryButton("Scan Sekarang");
    private final JLabel status = new JLabel(" ");

    public DashboardPanel() {
        super(new BorderLayout(8, 8));
        UiUtil.pad(this);

        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setOpaque(false);
        cards.add(cardExpired);
        cards.add(cardSoon);
        cards.add(cardLow);
        show(0, 0, 0);

        UiUtil.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                                    boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String st = String.valueOf(t.getValueAt(row, 5));
                    c.setBackground("EXPIRED".equals(st) ? new Color(255, 239, 238) : new Color(255, 249, 235));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        });

        add(UiUtil.pageTop(
                UiUtil.sectionHeader("Ringkasan stok", "Pantau bahan berisiko, stok menipis, dan prioritas tindakan."),
                cards), BorderLayout.NORTH);
        add(UiUtil.scrollTable(table), BorderLayout.CENTER);
        add(UiUtil.formRow(btnScan, status), BorderLayout.SOUTH);

        btnScan.addActionListener(e ->
                Async.run(btnScan, status, "Scanning…", scanner::scanNow, this::apply, "Scan selesai ✓"));

        // Thread terjadwal: scan otomatis tiap 30 detik, hasilnya masuk ke GUI lewat invokeLater
        scanner.start(30, this::apply, ex -> {
            status.setForeground(new Color(180, 0, 0));
            status.setText("Error: " + ex.getMessage());
        });
    }

    private static JLabel card(Color background, Color foreground) {
        JLabel l = new JLabel("", SwingConstants.CENTER);
        l.setOpaque(true);
        l.setForeground(foreground);
        l.setBackground(background);
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 229, 234)),
                BorderFactory.createEmptyBorder(20, 14, 20, 14)));
        return l;
    }

    private void show(int expired, int soon, int low) {
        cardExpired.setText("<html><center><span style='font-size:26px'><b>" + expired + "</b></span><br>Sudah expired</center></html>");
        cardSoon.setText("<html><center><span style='font-size:26px'><b>" + soon + "</b></span><br>Expired ≤ " + ExpiryScanner.WARNING_DAYS + " hari</center></html>");
        cardLow.setText("<html><center><span style='font-size:26px'><b>" + low + "</b></span><br>Stok menipis</center></html>");
    }

    private void apply(Snapshot s) {
        show(s.expired(), s.soon(), s.lowStock());
        model.setRowCount(0);
        for (Batch b : s.alerts()) {
            long d = b.daysLeft();
            model.addRow(new Object[]{b.ingredientName(), b.supplierName(),
                    Fmt.qty(b.qtyRemaining()) + " " + b.unit(), b.expiryDate(), d,
                    d < 0 ? "EXPIRED" : "≤ " + ExpiryScanner.WARNING_DAYS + " HARI", advice(d)});
        }
        status.setForeground(UIManager.getColor("Label.foreground"));
        status.setText("Update terakhir: " + java.time.LocalTime.now().withNano(0));
    }

    private static String advice(long daysLeft) {
        if (daysLeft < 0) return "Buang & catat sebagai waste (tab Pemakaian)";
        if (daysLeft <= 1) return "Pakai hari ini / buat menu promo";
        return "Pakai duluan (FEFO) atau donasikan";
    }

    @Override public void refresh() {
        Async.run(null, status, "Loading…", scanner::scanNow, this::apply, "Dashboard diperbarui");
    }
}
