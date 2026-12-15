package com.freshroute;

/**
 * ABSTRACTION: Product is an abstract concept - you never have just "a product",
 * you always have a bakery item, a dairy item, etc.
 * ENCAPSULATION: fields are private and final; they are read only through getters.
 * INHERITANCE: BakeryProduct, DairyProduct, ProduceProduct and GeneralProduct extend this class.
 */
public abstract class Product {
    private final int id;
    private final String name;
    private final String category;

    protected Product(int id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }

    /** Each product type decides how many days before expiry it counts as "near expiry". */
    public abstract int getNearExpiryDays();

    /** Each product type gives its own handling advice. */
    public abstract String getStorageTip();

    /** Factory: picks the right subclass from the category text stored in the database. */
    public static Product create(int id, String name, String category) {
        return switch (category.trim().toLowerCase()) {
            case "bakery" -> new BakeryProduct(id, name, category);
            case "dairy" -> new DairyProduct(id, name, category);
            case "produce" -> new ProduceProduct(id, name, category);
            default -> new GeneralProduct(id, name, category);
        };
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", name='" + name + "', category='" + category + "'}";
    }
}
