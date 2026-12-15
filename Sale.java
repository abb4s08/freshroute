package com.freshroute;

import java.math.BigDecimal;
import java.time.LocalDate;

/** INHERITANCE + POLYMORPHISM: a sale asks its DiscountPolicy how much to reduce the price. */
public class Sale extends FoodTransaction {
    private final DiscountPolicy policy;

    public Sale(int quantity, String customer, DiscountPolicy policy) {
        super(quantity, customer);
        this.policy = policy;
    }

    @Override public String getType() { return "SALE"; }

    @Override
    public BigDecimal getDiscountPercent(Batch batch, LocalDate today) {
        return policy.discountPercent(batch.getProduct(), batch.daysLeft(today));
    }
}
