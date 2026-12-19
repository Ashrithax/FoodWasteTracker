package com.foodwaste.dao;

import com.foodwaste.model.Supplier;
import com.foodwaste.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {

    public int insert(Supplier s) throws SQLException {
        String sql = "INSERT INTO suppliers(name, phone) VALUES(?, ?)";
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.name());
            ps.setString(2, s.phone());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public List<Supplier> findAll() throws SQLException {
        List<Supplier> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT id, name, phone FROM suppliers ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Supplier(rs.getInt("id"), rs.getString("name"), rs.getString("phone")));
            }
        }
        return list;
    }

    public int update(Supplier s) throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("UPDATE suppliers SET name = ?, phone = ? WHERE id = ?")) {
            ps.setString(1, s.name());
            ps.setString(2, s.phone());
            ps.setInt(3, s.id());
            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM suppliers WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }
}
