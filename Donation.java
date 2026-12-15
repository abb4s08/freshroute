package com.freshroute;

import java.math.BigDecimal;
import java.time.LocalDate;

/** INHERITANCE + POLYMORPHISM: a donation is a 100% discount, so the unit price becomes 0. */
public class Donation extends FoodTransaction {
    public Donation(int quantity, String recipient) { super(quantity, recipient); }

    @Override public String getType() { return "DONATION"; }

    @Override
    public BigDecimal getDiscountPercent(Batch batch, LocalDate today) { return BigDecimal.valueOf(100); }
}
