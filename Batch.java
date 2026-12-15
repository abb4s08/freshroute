package com.freshroute;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A batch of one product with its own quantity and expiry date.
 * ENCAPSULATION: private fields; stock can only change through reduceStock(), which protects the rule
 * "quantity never goes below zero". COMPOSITION: a Batch HAS-A Product.
 */
public class Batch {
    private final int id;
    private final Product product;
    private final String code;
    private int quantity;
    private final LocalDate expiryDate;
    private final BigDecimal originalPrice;

    public Batch(int id, Product product, String code, int quantity,
                 LocalDate expiryDate, BigDecimal originalPrice) {
        this.id = id;
        this.product = product;
        this.code = code;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.originalPrice = originalPrice;
    }

    public int getId() { return id; }
    public Product getProduct() { return product; }
    public String getCode() { return code; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public BigDecimal getOriginalPrice() { return originalPrice; }

    public int daysLeft(LocalDate today) { return (int) ChronoUnit.DAYS.between(today, expiryDate); }
    public boolean isExpired(LocalDate today) { return daysLeft(today) < 0; }

    /** Uses the product's own window - this call is polymorphic (differs for Bakery vs Dairy). */
    public boolean isNearExpiry(LocalDate today) {
        int d = daysLeft(today);
        return d >= 0 && d <= product.getNearExpiryDays();
    }

    public String status(LocalDate today) {
        int d = daysLeft(today);
        if (d < 0) return "EXPIRED";
        if (d == 0) return "EXPIRES TODAY";
        return isNearExpiry(today) ? "NEAR EXPIRY" : "OK";
    }

    public void reduceStock(int amount) {
        if (amount <= 0 || amount > quantity) {
            throw new IllegalArgumentException("Quantity must be between 1 and available stock (" + quantity + ").");
        }
        quantity -= amount;
    }
}
