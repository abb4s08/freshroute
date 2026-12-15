package com.freshroute;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

/** All stock-changing work: sales, donations, waste write-offs and reports. Each is one SQL transaction. */
public class TransactionDAO {

    /**
     * Records a sale or donation atomically: lock the batch row, validate, insert the transaction and item,
     * reduce stock - then COMMIT. Any failure triggers ROLLBACK so stock and records never disagree.
     * The price comes from the FoodTransaction object (polymorphism), not from if/else on the type.
     */
    public int record(int batchId, FoodTransaction tx) throws SQLException {
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            try {
                Batch batch = lockBatch(con, batchId);
                LocalDate today = LocalDate.now();

                tx.validate(batch, today);
                BigDecimal discount = tx.getDiscountPercent(batch, today);
                BigDecimal unitPrice = tx.getUnitPrice(batch, today);

                int transactionId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO food_transaction(transaction_type, recipient_or_customer) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, tx.getType());
                    ps.setString(2, tx.getParty());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Could not create transaction.");
                        transactionId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO transaction_item(transaction_id, batch_id, quantity, unit_price, discount_percent) "
                                + "VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, transactionId);
                    ps.setInt(2, batchId);
                    ps.setInt(3, tx.getQuantity());
                    ps.setBigDecimal(4, unitPrice);
                    ps.setBigDecimal(5, discount);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE batch SET quantity = quantity - ? WHERE batch_id = ? AND quantity >= ?")) {
                    ps.setInt(1, tx.getQuantity());
                    ps.setInt(2, batchId);
                    ps.setInt(3, tx.getQuantity());
                    if (ps.executeUpdate() != 1) throw new SQLException("Stock update failed.");
                }

                con.commit();
                System.out.println(tx.getType() + " recorded. Discount: " + discount + "%, unit price: " + unitPrice);
                return transactionId;
            } catch (Exception ex) {
                con.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                if (ex instanceof IllegalArgumentException iae) throw iae;
                throw new SQLException("Transaction failed: " + ex.getMessage(), ex);
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private Batch lockBatch(Connection con, int batchId) throws SQLException {
        String sql = """
                SELECT b.batch_id, p.product_id, p.name, p.category, b.batch_code, b.quantity,
                       b.expiry_date, b.original_price
                FROM batch b JOIN product p ON b.product_id = p.product_id
                WHERE b.batch_id = ? FOR UPDATE
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, batchId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Batch not found.");
                return BatchDAO.mapRow(rs);
            }
        }
    }

    /** Moves leftover stock of expired batches into waste_record and sets their stock to 0 (one transaction). */
    public int writeOffExpired(List<Batch> batches) throws SQLException {
        LocalDate today = LocalDate.now();
        int units = 0;
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            try {
                for (Batch b : batches) {
                    if (!b.isExpired(today) || b.getQuantity() == 0) continue;
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO waste_record(batch_id, quantity, reason) VALUES (?, ?, ?)")) {
                        ps.setInt(1, b.getId());
                        ps.setInt(2, b.getQuantity());
                        ps.setString(3, "Expired on " + b.getExpiryDate());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE batch SET quantity = 0 WHERE batch_id = ?")) {
                        ps.setInt(1, b.getId());
                        ps.executeUpdate();
                    }
                    units += b.getQuantity();
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
        return units;
    }

    /** GROUP BY + SUM over joined tables: units and revenue per transaction type, plus waste. */
    public void showSummaryReport() throws SQLException {
        String sql = """
                SELECT ft.transaction_type, COUNT(DISTINCT ft.transaction_id) AS transaction_count,
                       COALESCE(SUM(ti.quantity), 0) AS total_quantity,
                       COALESCE(SUM(ti.quantity * ti.unit_price), 0) AS revenue
                FROM food_transaction ft
                LEFT JOIN transaction_item ti ON ft.transaction_id = ti.transaction_id
                GROUP BY ft.transaction_type
                """;
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n--- Food Rescue Summary ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%s: %d transaction(s), %d unit(s), revenue %s%n",
                        rs.getString("transaction_type"), rs.getInt("transaction_count"),
                        rs.getInt("total_quantity"), rs.getBigDecimal("revenue"));
            }
            if (!found) System.out.println("No sales or donations recorded yet.");
        }
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COALESCE(SUM(quantity), 0) FROM waste_record");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) System.out.println("Wasted (written off as expired): " + rs.getInt(1) + " unit(s)");
        }
    }
}
