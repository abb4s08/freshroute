package com.freshroute;

/** INHERITANCE: default type for any other category (e.g. packaged goods). */
public class GeneralProduct extends Product {
    public GeneralProduct(int id, String name, String category) { super(id, name, category); }

    @Override public int getNearExpiryDays() { return 3; }
    @Override public String getStorageTip() { return "Store as per the package label."; }
}
