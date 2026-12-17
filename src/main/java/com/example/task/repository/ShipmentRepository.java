package com.example.task.repository;

import com.example.task.exception.InvalidShipmentException;
import com.example.task.model.Shipment;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShipmentRepository {

    private final String jdbcUrl;
    private final String user;
    private final String password;

    public ShipmentRepository(String jdbcUrl, String user, String password) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
    }

    public List<RawShipmentRow> findAll() {
        List<RawShipmentRow> rows = new ArrayList<>();
        String sql = "SELECT tracking_code, weight_kg, destination FROM shipments ORDER BY id";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String trackingCode = rs.getString("tracking_code");
                double weightKg = rs.getDouble("weight_kg");
                String destination = rs.getString("destination");
                rows.add(new RawShipmentRow(trackingCode, weightKg, destination));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to read shipments", ex);
        }

        return rows;
    }

    public Optional<Shipment> findByTrackingCode(String trackingCode) {
        String sql = "SELECT tracking_code, weight_kg, destination "
                + "FROM shipments WHERE tracking_code = ?";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, trackingCode);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                String code = rs.getString("tracking_code");
                double weightKg = rs.getDouble("weight_kg");
                String destination = rs.getString("destination");
                return Optional.of(new Shipment(code, weightKg, destination));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to look up shipment", ex);
        }
    }

    public static class RawShipmentRow {
        public final String trackingCode;
        public final double weightKg;
        public final String destination;

        public RawShipmentRow(String trackingCode, double weightKg, String destination) {
            this.trackingCode = trackingCode;
            this.weightKg = weightKg;
            this.destination = destination;
        }

        public Optional<Shipment> toShipment() {
            try {
                return Optional.of(new Shipment(trackingCode, weightKg, destination));
            } catch (InvalidShipmentException ex) {
                return Optional.empty();
            }
        }
    }
}
