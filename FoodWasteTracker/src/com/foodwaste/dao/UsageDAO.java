package com.foodwaste.dao;

import com.foodwaste.model.UsageLog;
import com.foodwaste.model.WasteRow;
import com.foodwaste.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsageDAO {

    private record Row(int batchId, double qty, double cost) { }

    /**
     * PEMAKAIAN FEFO (First Expired, First Out) dalam SATU TRANSAKSI.
     * Ambil dari batch yang paling dekat expired; kalau kurang lanjut ke batch berikutnya.
     * Jika total stok tidak cukup -> seluruh perubahan di-rollback (tidak ada stok yang berkurang).
     *
     * reason COOKING/DONATED hanya boleh memakai batch yang belum expired.
     * reason WASTE boleh membuang batch apa pun (termasuk yang sudah expired).
     */
    public void useStock(int ingredientId, double qty, String reason)
            throws SQLException, InsufficientStockException {
        if (qty <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        boolean allowExpired = "WASTE".equals(reason);

        String select = "SELECT id, qty_remaining, unit_cost FROM batches "
                + "WHERE ingredient_id = ? AND qty_remaining > 0 "
                + (allowExpired ? "" : "AND expiry_date >= CURDATE() ")
                + "ORDER BY expiry_date ASC, id ASC FOR UPDATE";   // FOR UPDATE = kunci baris agar aman
        String updBatch = "UPDATE batches SET qty_remaining = qty_remaining - ? WHERE id = ?";
        String insLog = "INSERT INTO usage_logs(batch_id, qty_used, unit_cost, reason) VALUES(?, ?, ?, ?)";

        try (Connection con = DBConnection.get()) {
            con.setAutoCommit(false);                              // ---- BEGIN TRANSACTION ----
            try {
                List<Row> rows = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(select)) {
                    ps.setInt(1, ingredientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            rows.add(new Row(rs.getInt("id"), rs.getDouble("qty_remaining"),
                                             rs.getDouble("unit_cost")));
                        }
                    }
                }

                double need = qty;
                try (PreparedStatement pu = con.prepareStatement(updBatch);
                     PreparedStatement pl = con.prepareStatement(insLog)) {
                    for (Row r : rows) {
                        if (need <= 1e-9) break;
                        double take = Math.min(need, r.qty());
                        pu.setDouble(1, take);
                        pu.setInt(2, r.batchId());
                        pu.executeUpdate();

                        pl.setInt(1, r.batchId());
                        pl.setDouble(2, take);
                        pl.setDouble(3, r.cost());
                        pl.setString(4, reason);
                        pl.executeUpdate();
                        need -= take;
                    }
                }

                if (need > 1e-9) {
                    // Stok total kurang -> lempar exception, catch di bawah akan rollback semuanya
                    throw new InsufficientStockException(String.format(
                            "Stok tidak cukup. Diminta %.2f, tersedia %.2f. Transaksi dibatalkan (rollback).",
                            qty, qty - need));
                }
                con.commit();                                      // ---- COMMIT ----
            } catch (SQLException | InsufficientStockException | RuntimeException e) {
                con.rollback();                                    // ---- ROLLBACK ----
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /** Buang semua batch yang sudah expired: catat sebagai WASTE lalu nol-kan sisa stoknya (atomic). */
    public int writeOffExpired() throws SQLException {
        String select = "SELECT id, qty_remaining, unit_cost FROM batches "
                      + "WHERE expiry_date < CURDATE() AND qty_remaining > 0 FOR UPDATE";
        String insLog = "INSERT INTO usage_logs(batch_id, qty_used, unit_cost, reason) VALUES(?, ?, ?, 'WASTE')";
        String zero = "UPDATE batches SET qty_remaining = 0 WHERE id = ?";

        try (Connection con = DBConnection.get()) {
            con.setAutoCommit(false);
            try {
                List<Row> rows = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(select); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new Row(rs.getInt("id"), rs.getDouble("qty_remaining"), rs.getDouble("unit_cost")));
                    }
                }
                try (PreparedStatement pl = con.prepareStatement(insLog);
                     PreparedStatement pz = con.prepareStatement(zero)) {
                    for (Row r : rows) {
                        pl.setInt(1, r.batchId());
                        pl.setDouble(2, r.qty());
                        pl.setDouble(3, r.cost());
                        pl.executeUpdate();
                        pz.setInt(1, r.batchId());
                        pz.executeUpdate();
                    }
                }
                con.commit();
                return rows.size();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<UsageLog> findRecent(int limit) throws SQLException {
        String sql = "SELECT u.id, i.name, i.unit, u.qty_used, u.reason, u.qty_used * u.unit_cost AS val, u.created_at "
                   + "FROM usage_logs u JOIN batches b ON b.id = u.batch_id JOIN ingredients i ON i.id = b.ingredient_id "
                   + "ORDER BY u.created_at DESC, u.id DESC LIMIT ?";
        List<UsageLog> list = new ArrayList<>();
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new UsageLog(rs.getLong("id"), rs.getString("name"), rs.getString("unit"),
                            rs.getDouble("qty_used"), rs.getString("reason"), rs.getDouble("val"),
                            rs.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        }
        return list;
    }

    /** Laporan kerugian waste per bahan untuk satu bulan, urut dari kerugian terbesar. */
    public List<WasteRow> wasteReport(int year, int month) throws SQLException {
        String sql = "SELECT i.name, i.unit, SUM(u.qty_used) AS q, SUM(u.qty_used * u.unit_cost) AS loss "
                   + "FROM usage_logs u JOIN batches b ON b.id = u.batch_id JOIN ingredients i ON i.id = b.ingredient_id "
                   + "WHERE u.reason = 'WASTE' AND YEAR(u.created_at) = ? AND MONTH(u.created_at) = ? "
                   + "GROUP BY i.id, i.name, i.unit ORDER BY loss DESC";
        List<WasteRow> list = new ArrayList<>();
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new WasteRow(rs.getString("name"), rs.getString("unit"),
                            rs.getDouble("q"), rs.getDouble("loss")));
                }
            }
        }
        return list;
    }
}
