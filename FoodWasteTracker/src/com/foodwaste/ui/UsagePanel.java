package com.foodwaste.ui;

import com.foodwaste.dao.IngredientDAO;
import com.foodwaste.dao.UsageDAO;
import com.foodwaste.model.Ingredient;
import com.foodwaste.model.UsageLog;
import com.foodwaste.util.Async;
import com.foodwaste.util.Fmt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class UsagePanel extends JPanel implements Refreshable {
    private record ViewData(List<Ingredient> ingredients, List<UsageLog> logs) { }

    private final UsageDAO usageDAO = new UsageDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final DefaultTableModel model = UiUtil.model("Waktu", "Bahan", "Jumlah", "Alasan", "Nilai (Rp)");
    private final JTable table = new JTable(model);
    private final JComboBox<Ingredient> cbIngredient = new JComboBox<>();
    private final JComboBox<String> cbReason = new JComboBox<>(new String[]{"COOKING", "DONATED", "WASTE"});
    private final JTextField tfQty = new JTextField(6);
    private final JButton btnUse = UiUtil.primaryButton("Catat pemakaian"),
            btnWriteOff = UiUtil.dangerButton("Buang stok expired"),
            btnRefresh = UiUtil.secondaryButton("Muat ulang");
    private final JLabel status = new JLabel(" ");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    public UsagePanel() {
        super(new BorderLayout(8, 8));
        UiUtil.pad(this);
        JPanel north = UiUtil.pageTop(
                UiUtil.sectionHeader("Pemakaian & waste", "Catat penggunaan dengan FEFO atau tulis stok kedaluwarsa sebagai waste."),
                UiUtil.formRow(new JLabel("Bahan"), cbIngredient, new JLabel("Jumlah"), tfQty,
                        new JLabel("Alasan"), cbReason),
                UiUtil.formRow(btnUse, btnWriteOff, btnRefresh));
        add(north, BorderLayout.NORTH);
        UiUtil.styleTable(table);
        add(UiUtil.scrollTable(table), BorderLayout.CENTER);
        add(UiUtil.formRow(status), BorderLayout.SOUTH);

        btnUse.addActionListener(e -> {
            Ingredient ing = (Ingredient) cbIngredient.getSelectedItem();
            if (ing == null) { status.setText("Pilih bahan terlebih dahulu"); return; }
            Double qty = UiUtil.number(tfQty, "Jumlah", status);
            if (qty == null) return;
            if (qty <= 0) { status.setText("Error: jumlah harus > 0"); return; }
            String reason = (String) cbReason.getSelectedItem();
            Async.run(btnUse, status, "Saving…", () -> { usageDAO.useStock(ing.id(), qty, reason); return null; },
                    v -> { tfQty.setText(""); refresh(); }, "Saved ✓");
        });

        btnWriteOff.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Catat semua batch expired sebagai WASTE dan nol-kan stoknya?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            Async.run(btnWriteOff, status, "Processing…", usageDAO::writeOffExpired, n -> {
                refresh();
                status.setText("Saved ✓  " + n + " batch expired dicatat sebagai waste");
            }, "Saved ✓");
        });
        btnRefresh.addActionListener(e -> refresh());
    }

    @Override public void refresh() {
        Async.run(btnRefresh, status, "Loading…",
                () -> new ViewData(ingredientDAO.findAll(), usageDAO.findRecent(100)),
                d -> {
                    Object sel = cbIngredient.getSelectedItem();
                    cbIngredient.setModel(new DefaultComboBoxModel<>(d.ingredients().toArray(new Ingredient[0])));
                    if (sel != null) cbIngredient.setSelectedItem(sel);
                    UiUtil.fitComboBoxWidth(cbIngredient);
                    model.setRowCount(0);
                    for (UsageLog l : d.logs()) {
                        model.addRow(new Object[]{l.createdAt().format(FMT), l.ingredient(),
                                Fmt.qty(l.qty()) + " " + l.unit(), l.reason(), Fmt.rupiah(l.value())});
                    }
                }, "Riwayat pemakaian diperbarui");
    }
}
