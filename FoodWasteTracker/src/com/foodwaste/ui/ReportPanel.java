package com.foodwaste.ui;

import com.foodwaste.dao.UsageDAO;
import com.foodwaste.model.WasteRow;
import com.foodwaste.util.Async;
import com.foodwaste.util.CsvExporter;
import com.foodwaste.util.Fmt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportPanel extends JPanel implements Refreshable {
    private final UsageDAO dao = new UsageDAO();
    private final DefaultTableModel model = UiUtil.model("Bahan", "Jumlah Terbuang", "Kerugian (Rp)");
    private final JTable table = new JTable(model);
    private final JSpinner spYear = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));
    private final JSpinner spMonth = new JSpinner(new SpinnerNumberModel(LocalDate.now().getMonthValue(), 1, 12, 1));
    private final JButton btnShow = UiUtil.primaryButton("Tampilkan"),
            btnExport = UiUtil.secondaryButton("Ekspor CSV");
    private final JLabel lblTotal = new JLabel("Total kerugian: -");
    private final JLabel status = new JLabel(" ");
    private List<WasteRow> current = new ArrayList<>();

    public ReportPanel() {
        super(new BorderLayout(8, 8));
        UiUtil.pad(this);
        spYear.setEditor(new JSpinner.NumberEditor(spYear, "#"));
        add(UiUtil.pageTop(
                UiUtil.sectionHeader("Laporan waste", "Tinjau jumlah bahan terbuang dan nilai kerugiannya."),
                UiUtil.formRow(new JLabel("Tahun"), spYear, new JLabel("Bulan"), spMonth, btnShow, btnExport)),
                BorderLayout.NORTH);
        UiUtil.styleTable(table);
        add(UiUtil.scrollTable(table), BorderLayout.CENTER);
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 15f));
        add(UiUtil.formRow(lblTotal, status), BorderLayout.SOUTH);

        btnShow.addActionListener(e -> refresh());
        btnExport.addActionListener(e -> {
            if (current.isEmpty()) { status.setText("Tidak ada data untuk diexport"); return; }
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("waste_" + spYear.getValue() + "_" + spMonth.getValue() + ".csv"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            File f = fc.getSelectedFile();
            List<WasteRow> rows = current;
            Async.run(btnExport, status, "Exporting…", () -> {
                List<Object[]> data = new ArrayList<>();
                for (WasteRow r : rows) data.add(new Object[]{r.ingredient(), r.qty() + " " + r.unit(), r.loss()});
                CsvExporter.write(f, new String[]{"Bahan", "Jumlah Terbuang", "Kerugian (Rp)"}, data);
                return f;
            }, file -> status.setText("Exported ✓ " + file.getName()), "Exported ✓");
        });
    }

    @Override public void refresh() {
        int y = (Integer) spYear.getValue(), m = (Integer) spMonth.getValue();
        Async.run(btnShow, status, "Loading…", () -> dao.wasteReport(y, m), rows -> {
            current = rows;
            model.setRowCount(0);
            double total = 0;
            for (WasteRow r : rows) {
                model.addRow(new Object[]{r.ingredient(), Fmt.qty(r.qty()) + " " + r.unit(), Fmt.rupiah(r.loss())});
                total += r.loss();
            }
            lblTotal.setText("Total kerugian bulan ini: " + Fmt.rupiah(total) + "   ");
        }, "Laporan diperbarui");
    }
}
