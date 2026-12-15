CREATE DATABASE IF NOT EXISTS freshroute;
USE freshroute;

CREATE TABLE IF NOT EXISTS product (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(60) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_product_name_category (name, category)
);

CREATE TABLE IF NOT EXISTS batch (
    batch_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    batch_code VARCHAR(50) NOT NULL UNIQUE,
    quantity INT NOT NULL,
    expiry_date DATE NOT NULL,
    original_price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_batch_product FOREIGN KEY (product_id)
        REFERENCES product(product_id),
    CONSTRAINT chk_batch_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_batch_price CHECK (original_price >= 0)
);

CREATE TABLE IF NOT EXISTS food_transaction (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_type ENUM('SALE', 'DONATION') NOT NULL,
    recipient_or_customer VARCHAR(120) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transaction_item (
    transaction_item_id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_id INT NOT NULL,
    batch_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_item_transaction FOREIGN KEY (transaction_id)
        REFERENCES food_transaction(transaction_id),
    CONSTRAINT fk_item_batch FOREIGN KEY (batch_id)
        REFERENCES batch(batch_id),
    CONSTRAINT chk_item_quantity CHECK (quantity > 0),
    CONSTRAINT chk_item_price CHECK (unit_price >= 0),
    CONSTRAINT chk_item_discount CHECK (discount_percent BETWEEN 0 AND 100)
);

CREATE TABLE IF NOT EXISTS waste_record (
    waste_id INT AUTO_INCREMENT PRIMARY KEY,
    batch_id INT NOT NULL,
    quantity INT NOT NULL,
    reason VARCHAR(200) NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_waste_batch FOREIGN KEY (batch_id)
        REFERENCES batch(batch_id),
    CONSTRAINT chk_waste_quantity CHECK (quantity > 0)
);
