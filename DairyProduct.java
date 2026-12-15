package com.freshroute;

/** INHERITANCE: chilled items get a longer warning window so they can be rescued in time. */
public class DairyProduct extends Product {
    public DairyProduct(int id, String name, String category) { super(id, name, category); }

    @Override public int getNearExpiryDays() { return 4; }
    @Override public String getStorageTip() { return "Keep refrigerated at all times."; }
}
