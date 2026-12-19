package com.foodwaste.ui;

import com.foodwaste.dao.IngredientDAO;
import com.foodwaste.model.Ingredient;
import com.foodwaste.util.Async;
import com.foodwaste.util.Fmt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class IngredientPanel extends JPanel implements Refreshable {
    private final IngredientDAO dao = new IngredientDAO();
    private final DefaultTableModel model = UiUtil.model("ID", "Nama", "Satuan", "Stok Minimum", "Stok Layak Pakai");
    private final JTable table = new JTable(model);
    private final JTextField tfName = new JTextField(14), tfUnit = new JTextField(6), tfMin = new JTextField(6);
    private final JButton btnAdd = UiUtil.successButton("Tambah"), btnUpdate = UiUtil.editButton("Ubah"),
            btnDelete = UiUtil.dangerButton("Hapus"), btnRefresh = UiUtil.secondaryButton("Muat ulang");
    private final JLabel status = new JLabel(" ");

    public IngredientPanel() {
        super(new BorderLayout(8, 8));
        UiUtil.pad(this);
        add(UiUtil.pageTop(
                UiUtil.sectionHeader("Bahan baku", "Atur satuan, batas stok, dan data bahan yang digunakan."),
                UiUtil.formRow(new JLabel("Nama"), tfName, new JLabel("Satuan"), tfUnit,
                        new JLabel("Stok minimum"), tfMin),
                UiUtil.formRow(btnAdd, btnUpdate, btnDelete, btnRefresh)), BorderLayout.NORTH);
        UiUtil.styleTable(table);
        add(UiUtil.scrollTable(table), BorderLayout.CENTER);
        add(UiUtil.formRow(status), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0 && !e.getValueIsAdjusting()) {
                tfName.setText(String.valueOf(model.getValueAt(r, 1)));
                tfUnit.setText(String.valueOf(model.getValueAt(r, 2)));
                tfMin.setText(String.valueOf(model.getValueAt(r, 3)));
            }
        });

        btnAdd.addActionListener(e -> {
            Ingredient i = read(0);
            if (i == null) return;
            Async.run(btnAdd, status, "Saving…", () -> dao.insert(i), id -> { clear(); refresh(); }, "Saved ✓");
        });
        btnUpdate.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { status.setText("Pilih baris yang akan diubah"); return; }
            Ingredient i = read((Integer) model.getValueAt(r, 0));
            if (i == null) return;
            Async.run(btnUpdate, status, "Saving…", () -> dao.update(i), n -> refresh(), "Updated ✓");
        });
        btnDelete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { status.setText("Pilih baris yang akan dihapus"); return; }
            if (JOptionPane.showConfirmDialog(this, "Hapus bahan ini?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            int id = (Integer) model.getValueAt(r, 0);
            Async.run(btnDelete, status, "Deleting…", () -> dao.delete(id), n -> { clear(); refresh(); }, "Deleted ✓");
        });
        btnRefresh.addActionListener(e -> refresh());
    }

    private Ingredient read(int id) {
        String name = tfName.getText().trim(), unit = tfUnit.getText().trim();
        if (name.isEmpty() || unit.isEmpty()) {
            status.setText("Nama dan satuan wajib diisi");
            return null;
        }
        Double min = UiUtil.number(tfMin, "Stok minimum", status);
        return min == null ? null : new Ingredient(id, name, unit, min, 0);
    }

    private void clear() { tfName.setText(""); tfUnit.setText(""); tfMin.setText(""); }

    @Override public void refresh() {
        Async.run(btnRefresh, status, "Loading…", dao::findAll, list -> {
            model.setRowCount(0);
            for (Ingredient i : list) {
                model.addRow(new Object[]{i.id(), i.name(), i.unit(), Fmt.qty(i.minStock()), Fmt.qty(i.totalStock())});
            }
        }, "Data bahan diperbarui");
    }
}
