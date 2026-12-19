package com.foodwaste.ui;

import com.foodwaste.dao.BatchDAO;
import com.foodwaste.dao.IngredientDAO;
import com.foodwaste.dao.SupplierDAO;
import com.foodwaste.model.Batch;
import com.foodwaste.model.Ingredient;
import com.foodwaste.model.Supplier;
import com.foodwaste.util.Async;
import com.foodwaste.util.Fmt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BatchPanel extends JPanel implements Refreshable {
    private record ViewData(List<Ingredient> ingredients, List<Supplier> suppliers, List<Batch> batches) { }

    private static final Supplier NO_SUPPLIER = new Supplier(0, "- tanpa supplier -", "");

    private final BatchDAO batchDAO = new BatchDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();

    private final DefaultTableModel model = UiUtil.model(
            "ID", "Bahan", "Supplier", "Sisa", "Harga/Unit", "Kedaluwarsa", "Sisa Hari");
    private final JTable table = new JTable(model);
    private final JComboBox<Ingredient> cbIngredient = new JComboBox<>();
    private final JComboBox<Supplier> cbSupplier = new JComboBox<>();
    private final JTextField tfQty = new JTextField(6), tfCost = new JTextField(8),
            tfExpiry = new JTextField(LocalDate.now().plusDays(7).toString(), 9);
    private final JButton btnAdd = UiUtil.successButton("Tambah batch"), btnDelete = UiUtil.dangerButton("Hapus batch"),
            btnRefresh = UiUtil.secondaryButton("Muat ulang");
    private final JLabel status = new JLabel(" ");

    public BatchPanel() {
        super(new BorderLayout(8, 8));
        UiUtil.pad(this);
        JPanel north = UiUtil.pageTop(
                UiUtil.sectionHeader("Barang masuk", "Catat stok per batch agar tanggal kedaluwarsa bisa dipantau."),
                UiUtil.formRow(new JLabel("Bahan"), cbIngredient, new JLabel("Supplier"), cbSupplier),
                UiUtil.formRow(new JLabel("Qty"), tfQty, new JLabel("Harga/unit"), tfCost,
                        new JLabel("Kedaluwarsa (yyyy-MM-dd)"), tfExpiry),
                UiUtil.formRow(btnAdd, btnDelete, btnRefresh));
        add(north, BorderLayout.NORTH);
        UiUtil.styleTable(table);
        add(UiUtil.scrollTable(table), BorderLayout.CENTER);
        add(UiUtil.formRow(new JLabel("Urutan tabel = urutan FEFO (paling cepat expired di atas)"), status),
                BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            Ingredient ing = (Ingredient) cbIngredient.getSelectedItem();
            Supplier sup = (Supplier) cbSupplier.getSelectedItem();
            if (ing == null) { status.setText("Tambahkan bahan terlebih dahulu"); return; }
            Double qty = UiUtil.number(tfQty, "Qty", status);
            Double cost = qty == null ? null : UiUtil.number(tfCost, "Harga/unit", status);
            if (qty == null || cost == null) return;
            LocalDate expiry;
            try { expiry = LocalDate.parse(tfExpiry.getText().trim()); }
            catch (DateTimeParseException ex) { status.setText("Error: format tanggal harus yyyy-MM-dd"); return; }
            if (qty <= 0) { status.setText("Error: qty harus > 0"); return; }
            Integer supId = (sup == null || sup.id() == 0) ? null : sup.id();
            Async.run(btnAdd, status, "Saving…",
                    () -> batchDAO.insert(ing.id(), supId, qty, cost, expiry),
                    id -> { tfQty.setText(""); tfCost.setText(""); refresh(); }, "Saved ✓");
        });
        btnDelete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { status.setText("Pilih batch yang akan dihapus"); return; }
            if (JOptionPane.showConfirmDialog(this, "Hapus batch ini?\n(Gagal jika sudah punya riwayat pemakaian)",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            int id = (Integer) model.getValueAt(r, 0);
            Async.run(btnDelete, status, "Deleting…", () -> batchDAO.delete(id), n -> refresh(), "Deleted ✓");
        });
        btnRefresh.addActionListener(e -> refresh());
    }

    @Override public void refresh() {
        Async.run(btnRefresh, status, "Loading…",
                () -> new ViewData(ingredientDAO.findAll(), supplierDAO.findAll(), batchDAO.findAll()),
                d -> {
                    Object selIng = cbIngredient.getSelectedItem();
                    cbIngredient.setModel(new DefaultComboBoxModel<>(d.ingredients().toArray(new Ingredient[0])));
                    if (selIng != null) cbIngredient.setSelectedItem(selIng);
                    UiUtil.fitComboBoxWidth(cbIngredient);
                    List<Supplier> sups = new ArrayList<>();
                    sups.add(NO_SUPPLIER);
                    sups.addAll(d.suppliers());
                    cbSupplier.setModel(new DefaultComboBoxModel<>(sups.toArray(new Supplier[0])));
                    UiUtil.fitComboBoxWidth(cbSupplier);

                    model.setRowCount(0);
                    for (Batch b : d.batches()) {
                        model.addRow(new Object[]{b.id(), b.ingredientName(), b.supplierName(),
                                Fmt.qty(b.qtyRemaining()) + " " + b.unit(), Fmt.rupiah(b.unitCost()),
                                b.expiryDate(), b.daysLeft()});
                    }
                }, "Data batch diperbarui");
    }
}
