package com.freshroute;

import java.math.BigDecimal;

/** The closer to expiry, the bigger the discount - but only inside the product's near-expiry window. */
public class TieredDiscountPolicy implements DiscountPolicy {
    @Override
    public BigDecimal discountPercent(Product product, int daysLeft) {
        if (daysLeft < 0 || daysLeft > product.getNearExpiryDays()) return BigDecimal.ZERO;
        if (daysLeft == 0) return new BigDecimal("50");
        if (daysLeft == 1) return new BigDecimal("35");
        return new BigDecimal("20");
    }
}
