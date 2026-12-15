# FreshRoute — Terminal Food Rescue System

A beginner-friendly Java OOP + JDBC + MySQL mini-project.

## Features
- Add and list food products
- Add batches with quantity, price, and expiry date
- Update batch quantity and price
- Delete a batch
- Identify near-expiry and expired batches (window depends on product type)
- Record sales (auto discount by days left) or donations (free)
- Write off expired stock into a waste record
- View a simple summary report
- Uses JDBC, PreparedStatement, foreign keys, and SQL transactions for stock changes

## Requirements
- JDK 17 or newer
- MySQL Server
- Maven

## 1. Create the database
Open MySQL Workbench or the MySQL command line and run the script in `sql/schema.sql`.

Example:
```bash
mysql -u root -p < sql/schema.sql
```

## 2. Configure the database login
The app reads these environment variables:
- `FRESHROUTE_DB_URL` (default: `jdbc:mysql://localhost:3306/freshroute`)
- `FRESHROUTE_DB_USER` (default: `root`)
- `FRESHROUTE_DB_PASSWORD` (default: empty)

Windows Command Prompt example (replace the password with your own):
```bat
set FRESHROUTE_DB_URL=jdbc:mysql://localhost:3306/freshroute
set FRESHROUTE_DB_USER=root
set FRESHROUTE_DB_PASSWORD=your_mysql_password
```
These settings apply only to the current Command Prompt window. If your MySQL root account has no password, leave the password variable unset.

## 3. Run the project
Open Command Prompt in the `FreshRoute` folder:
```bash
mvn compile
mvn exec:java
```
The first run needs an internet connection so Maven can download the JDBC driver and build plugin.

## Suggested demo
1. Add a product (e.g., Bread, Bakery).
2. Add a batch with a future expiry date and quantity.
3. View products and batches.
4. Check near-expiry items.
5. Record a sale or donation and verify the stock decreases.
6. Open the report.

## Notes
- Near-expiry window depends on the product category (Bakery 2 days, Dairy 4, Produce 3, others 3). Discounts: 20% / 35% / 50% as expiry gets closer. These are demo rules, not food-safety advice.
- Re-run `sql/schema.sql` on a fresh database; it adds a `discount_percent` column to `transaction_item`.
- See `VIVA_NOTES.md` for the concept explanations every team member should know.
- Expired batches are flagged and blocked from sale/donation by the application.
- This is an educational mini-project, not a production inventory system.
