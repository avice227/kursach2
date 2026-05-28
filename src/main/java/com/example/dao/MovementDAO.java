package com.example.dao;

import com.example.model.ContainerMovement;
import com.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovementDAO {

    public List<ContainerMovement> getAll() throws SQLException {
        List<ContainerMovement> list = new ArrayList<>();
        String sql = "SELECT m.*, " +
                "c.code as container_code, " +
                "f.name as from_name, " +
                "t.name as to_name, " +
                "tr.name as transport_name, " +
                "tr.plate_number as transport_plate " +
                "FROM container_movements m " +
                "JOIN containers c ON m.container_id = c.id " +
                "JOIN contractors f ON m.from_contractor_id = f.id " +
                "JOIN contractors t ON m.to_contractor_id = t.id " +
                "LEFT JOIN transports tr ON m.transport_id = tr.id " +
                "ORDER BY m.movement_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public List<ContainerMovement> getMovementsByContainerId(int containerId) throws SQLException {
        List<ContainerMovement> list = new ArrayList<>();
        String sql = "SELECT m.*, " +
                "c.code as container_code, " +
                "f.name as from_name, " +
                "t.name as to_name, " +
                "tr.name as transport_name, " +
                "tr.plate_number as transport_plate " +
                "FROM container_movements m " +
                "JOIN containers c ON m.container_id = c.id " +
                "JOIN contractors f ON m.from_contractor_id = f.id " +
                "JOIN contractors t ON m.to_contractor_id = t.id " +
                "LEFT JOIN transports tr ON m.transport_id = tr.id " +
                "WHERE m.container_id = ? " +
                "ORDER BY m.movement_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, containerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public void add(ContainerMovement m) throws SQLException {
        String sql = "INSERT INTO container_movements " +
                "(container_id, from_contractor_id, to_contractor_id, movement_date, reason, quantity, status, transport_id) " +
                "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, m.getContainerId());
            pstmt.setInt(2, m.getFromContractorId());
            pstmt.setInt(3, m.getToContractorId());
            pstmt.setDate(4, Date.valueOf(m.getMovementDate()));
            pstmt.setString(5, m.getReason());
            pstmt.setInt(6, m.getQuantity());
            pstmt.setString(7, m.getStatus());
            if (m.getTransportId() > 0) {
                pstmt.setInt(8, m.getTransportId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                m.setId(rs.getInt(1));
            }
        }
    }

    public void updateStatus(int movementId, String newStatus) throws SQLException {
        String sql = "UPDATE container_movements SET status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, movementId);
            pstmt.executeUpdate();
        }
    }

    public void updateTransport(int movementId, int transportId) throws SQLException {
        String sql = "UPDATE container_movements SET transport_id=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (transportId > 0) {
                pstmt.setInt(1, transportId);
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setInt(2, movementId);
            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM container_movements WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    private ContainerMovement map(ResultSet rs) throws SQLException {
        ContainerMovement m = new ContainerMovement();
        m.setId(rs.getInt("id"));
        m.setContainerId(rs.getInt("container_id"));
        m.setContainerCode(rs.getString("container_code"));
        m.setFromContractorId(rs.getInt("from_contractor_id"));
        m.setFromContractorName(rs.getString("from_name"));
        m.setToContractorId(rs.getInt("to_contractor_id"));
        m.setToContractorName(rs.getString("to_name"));
        m.setMovementDate(rs.getDate("movement_date").toLocalDate());
        m.setReason(rs.getString("reason"));
        m.setQuantity(rs.getInt("quantity"));
        m.setStatus(rs.getString("status"));

        // Транспорт
        int transportId = rs.getInt("transport_id");
        if (!rs.wasNull()) {
            m.setTransportId(transportId);
            m.setTransportName(rs.getString("transport_name"));
            m.setTransportPlateNumber(rs.getString("transport_plate"));
        }

        return m;
    }
}