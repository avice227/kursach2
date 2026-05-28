package com.example.dao;

import com.example.model.Container;
import com.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContainerDAO {

    public List<Container> getAll() throws SQLException {
        List<Container> list = new ArrayList<>();
        String sql = "SELECT * FROM containers ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void add(Container c) throws SQLException {
        String sql = "INSERT INTO containers (code, type, material, capacity, status, location) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, c.getCode());
            pstmt.setString(2, c.getType());
            pstmt.setString(3, c.getMaterial());
            pstmt.setDouble(4, c.getCapacity());
            pstmt.setString(5, c.getStatus());
            pstmt.setString(6, c.getLocation());
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
        }
    }

    public void update(Container c) throws SQLException {
        String sql = "UPDATE containers SET code=?, type=?, material=?, capacity=?, status=?, location=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getCode());
            pstmt.setString(2, c.getType());
            pstmt.setString(3, c.getMaterial());
            pstmt.setDouble(4, c.getCapacity());
            pstmt.setString(5, c.getStatus());
            pstmt.setString(6, c.getLocation());
            pstmt.setInt(7, c.getId());
            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM containers WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public List<Container> search(String text) throws SQLException {
        List<Container> list = new ArrayList<>();
        String sql = "SELECT * FROM containers WHERE code ILIKE ? OR type ILIKE ? OR location ILIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String p = "%" + text + "%";
            pstmt.setString(1, p);
            pstmt.setString(2, p);
            pstmt.setString(3, p);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Container map(ResultSet rs) throws SQLException {
        Container c = new Container();
        c.setId(rs.getInt("id"));
        c.setCode(rs.getString("code"));
        c.setType(rs.getString("type"));
        c.setMaterial(rs.getString("material"));
        c.setCapacity(rs.getDouble("capacity"));
        c.setStatus(rs.getString("status"));
        c.setLocation(rs.getString("location"));
        Date d = rs.getDate("created_date");
        if (d != null) c.setCreatedDate(d.toLocalDate());
        return c;
    }
}