CREATE TABLE IF NOT EXISTS product (
    product_id BIGINT PRIMARY KEY,
    name VARCHAR(255),
    cost DECIMAL(10,2),
    sell_price DECIMAL(10,2),
    category VARCHAR(100),
    in_stock BOOLEAN,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    invoice_id BIGINT,
    invoice_paid_date TIMESTAMP,
    ship_date TIMESTAMP,
    ship_mode VARCHAR(50)
);