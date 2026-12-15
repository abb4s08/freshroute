package com.freshroute;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * ABSTRACTION + TEMPLATE METHOD: the steps shared by every transaction (validate, price) live here;
 * the part that differs - the discount - is left abstract for Sale and Donation to decide.
 */
public abstract class FoodTransaction {
    private final int quantity;
    private final String party;   // customer or recipient

    protected FoodTransaction(int quantity, String party) {
        this.quantity = quantity;
        this.party = party;
    }

    public int getQuantity() { return quantity; }
    public String getParty() { return party; }

    /** Value stored in the database ENUM column. */
    public abstract String getType();

    /** Discount percentage (0-100) this kind of transaction gives for the batch. */
    public abstract BigDecimal getDiscountPercent(Batch batch, LocalDate today);

    /** Shared rules for every transaction type. */
    public void validate(Batch batch, LocalDate today) {
        if (batch.isExpired(today)) {
            throw new IllegalArgumentException("Expired food cannot be sold or donated.");
        }
        if (quantity <= 0 || quantity > batch.getQuantity()) {
            throw new IllegalArgumentException(
                    "Quantity must be between 1 and available stock (" + batch.getQuantity() + ").");
        }
    }

    /** Final unit price = original price reduced by the discount. Same code, different result per subclass. */
    public BigDecimal getUnitPrice(Batch batch, LocalDate today) {
        BigDecimal factor = BigDecimal.valueOf(100).subtract(getDiscountPercent(batch, today))
                .divide(BigDecimal.valueOf(100));
        return batch.getOriginalPrice().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }
}
