package com.example.dao;

import com.example.model.Transport;
import com.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransportDAO {

    public List<Transport> getAll() throws SQLException {
        List<Transport> list = new ArrayList<>();
        String sql = "SELECT * FROM transports ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public List<Transport> getAvailableTransports() throws SQLException {
        List<Transport> list = new ArrayList<>();
        String sql = "SELECT * FROM transports WHERE status = 'Свободен' ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public void add(Transport t) throws SQLException {
        String sql = "INSERT INTO transports (name, driver_name, driver_phone, plate_number, status) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, t.getName());
            pstmt.setString(2, t.getDriverName());
            pstmt.setString(3, t.getDriverPhone());
            pstmt.setString(4, t.getPlateNumber());
            pstmt.setString(5, t.getStatus());
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) t.setId(rs.getInt(1));
        }
    }

    public void update(Transport t) throws SQLException {
        String sql = "UPDATE transports SET name=?, driver_name=?, driver_phone=?, plate_number=?, status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, t.getName());
            pstmt.setString(2, t.getDriverName());
            pstmt.setString(3, t.getDriverPhone());
            pstmt.setString(4, t.getPlateNumber());
            pstmt.setString(5, t.getStatus());
            pstmt.setInt(6, t.getId());
            pstmt.executeUpdate();
        }
    }

    public void updateStatus(int transportId, String status) throws SQLException {
        String sql = "UPDATE transports SET status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, transportId);
            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM transports WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    private Transport map(ResultSet rs) throws SQLException {
        Transport t = new Transport();
        t.setId(rs.getInt("id"));
        t.setName(rs.getString("name"));
        t.setDriverName(rs.getString("driver_name"));
        t.setDriverPhone(rs.getString("driver_phone"));
        t.setPlateNumber(rs.getString("plate_number"));
        t.setStatus(rs.getString("status"));
        Date d = rs.getDate("created_date");
        if (d != null) t.setCreatedDate(d.toLocalDate());
        return t;
    }
}