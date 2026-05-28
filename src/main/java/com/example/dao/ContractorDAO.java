package com.example.dao;

import com.example.model.Contractor;
import com.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContractorDAO {

    public List<Contractor> getAllContractors() throws SQLException {
        List<Contractor> list = new ArrayList<>();
        String sql = "SELECT * FROM contractors ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public void addContractor(Contractor c) throws SQLException {
        String sql = "INSERT INTO contractors (name, type, phone, email, address) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, c.getName());
            pstmt.setString(2, c.getType());
            pstmt.setString(3, c.getPhone());
            pstmt.setString(4, c.getEmail());
            pstmt.setString(5, c.getAddress());
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
        }
    }

    public void updateContractor(Contractor c) throws SQLException {
        String sql = "UPDATE contractors SET name=?, type=?, phone=?, email=?, address=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getName());
            pstmt.setString(2, c.getType());
            pstmt.setString(3, c.getPhone());
            pstmt.setString(4, c.getEmail());
            pstmt.setString(5, c.getAddress());
            pstmt.setInt(6, c.getId());
            pstmt.executeUpdate();
        }
    }

    public void deleteContractor(int id) throws SQLException {
        String sql = "DELETE FROM contractors WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public List<Contractor> search(String text) throws SQLException {
        List<Contractor> list = new ArrayList<>();
        String sql = "SELECT * FROM contractors WHERE name ILIKE ? OR phone ILIKE ? OR email ILIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + text + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Contractor map(ResultSet rs) throws SQLException {
        Contractor c = new Contractor();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setType(rs.getString("type"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        Date d = rs.getDate("created_date");
        if (d != null) c.setCreatedDate(d.toLocalDate());
        return c;
    }
}