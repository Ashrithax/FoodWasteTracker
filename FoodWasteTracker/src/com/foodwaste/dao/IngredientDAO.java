package com.foodwaste.dao;

import com.foodwaste.model.Ingredient;
import com.foodwaste.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class IngredientDAO {

    /** totalStock = hanya batch yang belum expired (stok layak pakai). */
    private static final String SELECT_ALL =
            "SELECT i.id, i.name, i.unit, i.min_stock, COALESCE(SUM(b.qty_remaining), 0) AS total "
          + "FROM ingredients i LEFT JOIN batches b ON b.ingredient_id = i.id AND b.expiry_date >= CURDATE() "
          + "GROUP BY i.id, i.name, i.unit, i.min_stock ORDER BY i.name";

    public int insert(Ingredient i) throws SQLException {
        String sql = "INSERT INTO ingredients(name, unit, min_stock) VALUES(?, ?, ?)";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.name());
            ps.setString(2, i.unit());
            ps.setDouble(3, i.minStock());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public List<Ingredient> findAll() throws SQLException {
        List<Ingredient> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Ingredient(rs.getInt("id"), rs.getString("name"), rs.getString("unit"),
                        rs.getDouble("min_stock"), rs.getDouble("total")));
            }
        }
        return list;
    }

    public int update(Ingredient i) throws SQLException {
        String sql = "UPDATE ingredients SET name = ?, unit = ?, min_stock = ? WHERE id = ?";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, i.name());
            ps.setString(2, i.unit());
            ps.setDouble(3, i.minStock());
            ps.setInt(4, i.id());
            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM ingredients WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }
}
