package com.freshroute;

import java.math.BigDecimal;

/**
 * ABSTRACTION via an INTERFACE: says WHAT a discount policy must do, not HOW.
 * New policies (festival, clearance...) can be added without touching Sale or the DAOs.
 */
public interface DiscountPolicy {
    /** @return discount percentage (0-100) for a batch of the given product with this many days left */
    BigDecimal discountPercent(Product product, int daysLeft);
}
