package com.freshroute;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DBMS side of batches: CRUD plus a JOIN query that is turned into Batch objects. */
public class BatchDAO {
    public void addBatch(int productId, String code, int quantity,
                         LocalDate expiry, BigDecimal price) throws SQLException {
        String sql = "INSERT INTO batch(product_id, batch_code, quantity, expiry_date, original_price) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setString(2, code);
            ps.setInt(3, quantity);
            ps.setDate(4, Date.valueOf(expiry));
            ps.setBigDecimal(5, price);
            ps.executeUpdate();
        }
    }

    private static final String SELECT_BATCHES = """
            SELECT b.batch_id, p.product_id, p.name, p.category, b.batch_code, b.quantity,
                   b.expiry_date, b.original_price
            FROM batch b JOIN product p ON b.product_id = p.product_id
            """;

    /** Maps one joined row to a Batch (with its Product subclass chosen by the factory). */
    static Batch mapRow(ResultSet rs) throws SQLException {
        Product product = Product.create(rs.getInt("product_id"), rs.getString("name"), rs.getString("category"));
        return new Batch(rs.getInt("batch_id"), product, rs.getString("batch_code"), rs.getInt("quantity"),
                rs.getDate("expiry_date").toLocalDate(), rs.getBigDecimal("original_price"));
    }

    public List<Batch> getAllBatches() throws SQLException {
        List<Batch> list = new ArrayList<>();
        String sql = SELECT_BATCHES + " ORDER BY b.expiry_date, p.name";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public void updateBatch(int batchId, int quantity, BigDecimal price) throws SQLException {
        String sql = "UPDATE batch SET quantity = ?, original_price = ? WHERE batch_id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setBigDecimal(2, price);
            ps.setInt(3, batchId);
            if (ps.executeUpdate() == 0) throw new SQLException("No batch found with that ID.");
        }
    }

    public boolean deleteBatch(int batchId) throws SQLException {
        String sql = "DELETE FROM batch WHERE batch_id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, batchId);
            return ps.executeUpdate() > 0;
        }
    }
}
