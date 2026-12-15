# FreshRoute - Viva Notes (every member should be able to explain these)

## OOP concepts and where to find them
| Concept | Where | One-line explanation |
|---|---|---|
| Encapsulation | `Product`, `Batch` | Private fields + getters. `Batch.reduceStock()` is the only way stock changes, so it can never go negative. |
| Abstraction | `Product`, `FoodTransaction` (abstract classes), `DiscountPolicy` (interface) | They define WHAT must be done; subclasses/implementations define HOW. |
| Inheritance | `BakeryProduct`, `DairyProduct`, `ProduceProduct`, `GeneralProduct` extend `Product`; `Sale`, `Donation` extend `FoodTransaction` | Children reuse parent code and add their own rules. |
| Polymorphism | `getNearExpiryDays()`, `getDiscountPercent()` | Same method call, different behaviour: `batch.isNearExpiry()` uses 2 days for bread but 4 for milk; a `FoodTransaction` variable holds a `Sale` or `Donation`. |
| Composition | `Batch` has-a `Product` | A batch is built from a product object. |
| Design patterns | Factory (`Product.create`), Template method (`FoodTransaction.getUnitPrice`), Strategy (`DiscountPolicy`), DAO (`*DAO`) | |

## DBMS concepts
- Tables: `product`, `batch`, `food_transaction`, `transaction_item`, `waste_record`.
- Constraints: PRIMARY KEY, FOREIGN KEY, UNIQUE (batch code, product name+category), NOT NULL, CHECK (quantity >= 0, discount 0-100), ENUM (SALE/DONATION).
- CRUD: Create (add product/batch), Read (list), Update (batch qty/price), Delete (batch/product).
- JOIN: `batch JOIN product` in `BatchDAO`; `food_transaction LEFT JOIN transaction_item` + GROUP BY in the summary report.
- Transactions: `TransactionDAO.record()` and `writeOffExpired()` use `setAutoCommit(false)`, `commit()`, `rollback()`. `SELECT ... FOR UPDATE` locks the batch row so two users cannot oversell.
- Discount records: each sale line stores `discount_percent` and the final `unit_price`.

## JDBC concepts
`DriverManager.getConnection` (in `Database`), `PreparedStatement` (prevents SQL injection), `ResultSet`, try-with-resources (auto-closes connections), `RETURN_GENERATED_KEYS`.

## Flow of a sale (good to demo)
1. App builds `new Sale(qty, customer, new TieredDiscountPolicy())`.
2. `TransactionDAO.record()` locks the batch and builds a `Batch` object from the row.
3. `tx.validate()` rejects expired food or too much quantity.
4. `tx.getUnitPrice()` asks the policy for the discount.
5. Insert `food_transaction` + `transaction_item`, reduce stock, COMMIT (or ROLLBACK on any error).

## Likely questions
- Why abstract class for Product but interface for DiscountPolicy? Product shares state (id, name); a policy is pure behaviour with no state.
- Why DAO classes? They keep SQL away from the UI/menu code.
- Why BigDecimal for money? double has rounding errors.
- What would you add next? Batch-wise multi-item bills, a `discount_rule` table, a GUI.
