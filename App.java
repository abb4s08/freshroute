package com.freshroute;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class App {
    private static final Scanner sc = new Scanner(System.in);
    private static final ProductDAO productDAO = new ProductDAO();
    private static final BatchDAO batchDAO = new BatchDAO();
    private static final TransactionDAO transactionDAO = new TransactionDAO();
    private static final DiscountPolicy discountPolicy = new TieredDiscountPolicy();

    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("       FreshRoute Food Rescue");
        System.out.println("====================================");

        try (var ignored = Database.getConnection()) {
            System.out.println("Database connection successful.");
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL.");
            System.out.println("Check that MySQL is running, schema.sql was executed, and login settings are correct.");
            System.out.println("Details: " + e.getMessage());
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> addProduct();
                    case 2 -> listProducts();
                    case 3 -> addBatch();
                    case 4 -> listBatches();
                    case 5 -> updateBatch();
                    case 6 -> deleteBatch();
                    case 7 -> showExpiryReport();
                    case 8 -> recordTransaction();
                    case 9 -> transactionDAO.showSummaryReport();
                    case 10 -> deleteProduct();
                    case 11 -> writeOffExpired();
                    case 0 -> {
                        running = false;
                        System.out.println("Thank you for using FreshRoute. Goodbye!");
                    }
                    default -> System.out.println("Invalid choice. Please choose from the menu.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println("Operation failed: " + e.getMessage());
                if (e instanceof SQLException && e.getMessage() != null &&
                        e.getMessage().contains("Duplicate entry")) {
                    System.out.println("That product/category or batch code may already exist.");
                }
            } catch (Exception e) {
                System.out.println("Something went wrong: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("""

                -------- MAIN MENU --------
                1. Add food product
                2. View all products
                3. Add product batch
                4. View all batches
                5. Update batch quantity/price
                6. Delete batch
                7. Check near-expiry / expired food
                8. Record sale or donation
                9. View sales and donation report
                10. Delete product
                11. Write off expired stock as waste
                0. Exit
                --------------------------
                """);
    }

    private static void addProduct() throws SQLException {
        String name = readText("Product name: ");
        String category = readText("Category (e.g., Bakery, Dairy, Produce): ");
        int id = productDAO.addProduct(name, category);
        System.out.println("Product added successfully. Product ID: " + id);
    }

    private static void listProducts() throws SQLException {
        var products = productDAO.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products found. Add a product first.");
            return;
        }
        System.out.printf("%-12s %-25s %-14s %-12s%n", "Product ID", "Name", "Category", "Alert window");
        System.out.println("------------------------------------------------------------------");
        for (Product product : products) {
            // getNearExpiryDays() runs the subclass version: polymorphism
            System.out.printf("%-12d %-25s %-14s %-12s%n", product.getId(), product.getName(),
                    product.getCategory(), product.getNearExpiryDays() + " day(s)");
        }
    }

    private static void addBatch() throws SQLException {
        System.out.println("First, use option 2 to find a product ID.");
        int productId = readInt("Product ID: ");
        String code = readText("Unique batch code (e.g., BRD-001): ");
        int quantity = readInt("Quantity: ");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        LocalDate expiry = readDate("Expiry date (YYYY-MM-DD): ");
        BigDecimal price = readMoney("Original unit price: ");
        if (price.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Price cannot be negative.");
        batchDAO.addBatch(productId, code, quantity, expiry, price);
        System.out.println("Batch added successfully.");
    }

    private static void updateBatch() throws SQLException {
        int id = readInt("Batch ID to update: ");
        int quantity = readInt("New quantity: ");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        BigDecimal price = readMoney("New original unit price: ");
        if (price.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Price cannot be negative.");
        batchDAO.updateBatch(id, quantity, price);
        System.out.println("Batch updated successfully.");
    }

    private static void deleteBatch() throws SQLException {
        int id = readInt("Batch ID to delete: ");
        try {
            if (batchDAO.deleteBatch(id)) System.out.println("Batch deleted.");
            else System.out.println("No batch found with that ID.");
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                System.out.println("Cannot delete a batch that already has sales/donation/waste records.");
            }
            throw e;
        }
    }

    private static void recordTransaction() throws SQLException {
        int batchId = readInt("Batch ID: ");
        int quantity = readInt("Quantity to record: ");
        System.out.print("Type (1 = SALE, 2 = DONATION): ");
        int typeChoice = readInt("");
        String type;
        if (typeChoice == 1) type = "SALE";
        else if (typeChoice == 2) type = "DONATION";
        else throw new IllegalArgumentException("Choose 1 for SALE or 2 for DONATION.");
        String recipient = readText(type.equals("SALE") ? "Customer name/reference: " : "Recipient organization/name: ");
        // One variable of the parent type holds either subclass: polymorphism
        FoodTransaction tx = type.equals("SALE")
                ? new Sale(quantity, recipient, discountPolicy)
                : new Donation(quantity, recipient);
        int id = transactionDAO.record(batchId, tx);
        System.out.println("Transaction ID: " + id);
    }

    private static void listBatches() throws SQLException {
        var batches = batchDAO.getAllBatches();
        if (batches.isEmpty()) {
            System.out.println("No batches found.");
            return;
        }
        LocalDate today = LocalDate.now();
        System.out.printf("%-8s %-20s %-14s %-14s %-6s %-12s %-10s %-14s%n",
                "BatchID", "Product", "Category", "Batch code", "Qty", "Expiry", "Price", "Status");
        System.out.println("-------------------------------------------------------------------------------------------------");
        for (Batch b : batches) {
            System.out.printf("%-8d %-20s %-14s %-14s %-6d %-12s %-10s %-14s%n",
                    b.getId(), b.getProduct().getName(), b.getProduct().getCategory(), b.getCode(),
                    b.getQuantity(), b.getExpiryDate(), b.getOriginalPrice(), b.status(today));
        }
    }

    private static void showExpiryReport() throws SQLException {
        LocalDate today = LocalDate.now();
        System.out.println("\n--- Expiry report (near-expiry window depends on product type) ---");
        boolean found = false;
        for (Batch b : batchDAO.getAllBatches()) {
            if (b.getQuantity() == 0 || !(b.isExpired(today) || b.isNearExpiry(today))) continue;
            found = true;
            System.out.printf("%s | batch %s | qty %d | expiry %s | %s (%d day(s)) | discount now: %s%% | %s%n",
                    b.getProduct().getName(), b.getCode(), b.getQuantity(), b.getExpiryDate(),
                    b.status(today), b.daysLeft(today),
                    discountPolicy.discountPercent(b.getProduct(), b.daysLeft(today)),
                    b.getProduct().getStorageTip());
        }
        if (!found) System.out.println("No batches need attention.");
    }

    private static void writeOffExpired() throws SQLException {
        int units = transactionDAO.writeOffExpired(batchDAO.getAllBatches());
        System.out.println(units == 0 ? "No expired stock to write off."
                : units + " expired unit(s) recorded as waste.");
    }

    private static void deleteProduct() throws SQLException {
        int id = readInt("Product ID to delete: ");
        try {
            if (productDAO.deleteProduct(id)) System.out.println("Product deleted.");
            else System.out.println("No product found with that ID.");
        } catch (SQLException e) {
            // SQLState 23xxx = integrity constraint violation (foreign key)
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                System.out.println("Cannot delete a product that still has batches. Delete its batches first.");
            }
            throw e;
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Input cannot be empty.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static BigDecimal readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount, e.g., 25.50.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println("Use YYYY-MM-DD format, e.g., 2026-10-25.");
            }
        }
    }
}
