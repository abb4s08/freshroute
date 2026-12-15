package com.freshroute;

/** INHERITANCE: fruit and vegetables. */
public class ProduceProduct extends Product {
    public ProduceProduct(int id, String name, String category) { super(id, name, category); }

    @Override public int getNearExpiryDays() { return 3; }
    @Override public String getStorageTip() { return "Store cool and ventilated; check for bruising."; }
}
