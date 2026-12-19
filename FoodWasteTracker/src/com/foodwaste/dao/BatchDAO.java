package com.foodwaste.dao;

import com.foodwaste.model.Batch;
import com.foodwaste.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BatchDAO {

    private static final String BASE =
            "SELECT b.id, b.ingredient_id, i.name, i.unit, COALESCE(s.name, '-') AS supplier, "
          + "b.qty_remaining, b.unit_cost, b.expiry_date "
          + "FROM batches b JOIN ingredients i ON i.id = b.ingredient_id "
          + "LEFT JOIN suppliers s ON s.id = b.supplier_id ";

    /** supplierId boleh null (tanpa supplier). */
    public int insert(int ingredientId, Integer supplierId, double qty, double unitCost, LocalDate expiry)
            throws SQLException {
        String sql = "INSERT INTO batches(ingredient_id, supplier_id, qty_remaining, unit_cost, expiry_date) "
                   + "VALUES(?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ingredientId);
            if (supplierId == null) ps.setNull(2, java.sql.Types.INTEGER); else ps.setInt(2, supplierId);
            ps.setDouble(3, qty);
            ps.setDouble(4, unitCost);
            ps.setDate(5, java.sql.Date.valueOf(expiry));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Batch yang masih punya sisa, urut FEFO (paling dekat expired dulu). */
    public List<Batch> findAll() throws SQLException {
        return query(BASE + "WHERE b.qty_remaining > 0 ORDER BY b.expiry_date, b.id", null);
    }

    /** Batch yang sudah expired atau akan expired dalam {@code days} hari ke depan. */
    public List<Batch> findAlerts(int days) throws SQLException {
        return query(BASE + "WHERE b.qty_remaining > 0 AND b.expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                          + "ORDER BY b.expiry_date, b.id", days);
    }

    public int delete(int id) throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM batches WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    private List<Batch> query(String sql, Integer param) throws SQLException {
        List<Batch> list = new ArrayList<>();
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Batch(rs.getInt("id"), rs.getInt("ingredient_id"), rs.getString("name"),
                            rs.getString("unit"), rs.getString("supplier"), rs.getDouble("qty_remaining"),
                            rs.getDouble("unit_cost"), rs.getDate("expiry_date").toLocalDate()));
                }
            }
        }
        return list;
    }
}
