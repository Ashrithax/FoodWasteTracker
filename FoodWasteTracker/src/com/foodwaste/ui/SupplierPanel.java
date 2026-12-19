package com.foodwaste.ui;

import com.foodwaste.dao.SupplierDAO;
import com.foodwaste.model.Supplier;
import com.foodwaste.util.Async;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SupplierPanel extends JPanel implements Refreshable {
    private final SupplierDAO dao = new SupplierDAO();
    private final DefaultTableModel model = UiUtil.model("ID", "Nama", "Telepon");
    private final JTable table = new JTable(model);
    private final JTextField tfName = new JTextField(16), tfPhone = new JTextField(12);
    private final JButton btnAdd = UiUtil.successButton("Tambah"), btnUpdate = UiUtil.editButton("Ubah"),
            btnDelete = UiUtil.dangerButton("Hapus"), btnRefresh = UiUtil.secondaryButton("Muat ulang");
    private final JLabel status = new JLabel(" ");

    public SupplierPanel() {
        super(new BorderLayout(8, 8));
        UiUtil.pad(this);
        add(UiUtil.pageTop(
                UiUtil.sectionHeader("Supplier", "Kelola pemasok dan informasi kontak bahan baku."),
                UiUtil.formRow(new JLabel("Nama"), tfName, new JLabel("Telepon"), tfPhone),
                UiUtil.formRow(btnAdd, btnUpdate, btnDelete, btnRefresh)), BorderLayout.NORTH);
        UiUtil.styleTable(table);
        add(UiUtil.scrollTable(table), BorderLayout.CENTER);
        add(UiUtil.formRow(status), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0 && !e.getValueIsAdjusting()) {
                tfName.setText(String.valueOf(model.getValueAt(r, 1)));
                tfPhone.setText(String.valueOf(model.getValueAt(r, 2)));
            }
        });

        btnAdd.addActionListener(e -> {
            if (tfName.getText().isBlank()) { status.setText("Nama wajib diisi"); return; }
            Supplier s = new Supplier(0, tfName.getText().trim(), tfPhone.getText().trim());
            Async.run(btnAdd, status, "Saving…", () -> dao.insert(s), id -> { tfName.setText(""); tfPhone.setText(""); refresh(); }, "Saved ✓");
        });
        btnUpdate.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { status.setText("Pilih baris yang akan diubah"); return; }
            Supplier s = new Supplier((Integer) model.getValueAt(r, 0), tfName.getText().trim(), tfPhone.getText().trim());
            Async.run(btnUpdate, status, "Saving…", () -> dao.update(s), n -> refresh(), "Updated ✓");
        });
        btnDelete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { status.setText("Pilih baris yang akan dihapus"); return; }
            if (JOptionPane.showConfirmDialog(this, "Hapus supplier ini?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            int id = (Integer) model.getValueAt(r, 0);
            Async.run(btnDelete, status, "Deleting…", () -> dao.delete(id), n -> refresh(), "Deleted ✓");
        });
        btnRefresh.addActionListener(e -> refresh());
    }

    @Override public void refresh() {
        Async.run(btnRefresh, status, "Loading…", dao::findAll, list -> {
            model.setRowCount(0);
            for (Supplier s : list) model.addRow(new Object[]{s.id(), s.name(), s.phone()});
        }, "Data supplier diperbarui");
    }
}
