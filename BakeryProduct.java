package com.freshroute;

/** INHERITANCE: bread and pastries go stale fast, so the near-expiry window is short. */
public class BakeryProduct extends Product {
    public BakeryProduct(int id, String name, String category) { super(id, name, category); }

    @Override public int getNearExpiryDays() { return 2; }
    @Override public String getStorageTip() { return "Keep dry at room temperature; sell same day if possible."; }
}
