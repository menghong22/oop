-- ============================================
-- POS SYSTEM - Complete Database Schema
-- Run this ONCE in Supabase SQL Editor
-- ============================================

-- ===== CLEAR EVERYTHING (safe to run first) =====
DROP TABLE IF EXISTS sale_items CASCADE;
DROP TABLE IF EXISTS sales CASCADE;
DROP TABLE IF EXISTS inventory_transactions CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP SEQUENCE IF EXISTS invoice_seq CASCADE;
DROP VIEW IF EXISTS daily_sales_summary CASCADE;
DROP FUNCTION IF EXISTS update_updated_at_column() CASCADE;
DROP FUNCTION IF EXISTS update_stock_on_sale() CASCADE;

-- ===== USERS TABLE =====
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'cashier',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- ===== CATEGORIES TABLE =====
CREATE TABLE categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    parent_id INTEGER REFERENCES categories(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===== PRODUCTS TABLE =====
CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    barcode VARCHAR(50) UNIQUE,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    cost DECIMAL(10,2) CHECK (cost >= 0),
    stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    min_stock INTEGER DEFAULT 5,
    category_id INTEGER REFERENCES categories(id),
    is_active BOOLEAN DEFAULT true,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===== SALES TABLE =====
CREATE TABLE sales (
    id SERIAL PRIMARY KEY,
    invoice_number VARCHAR(20) UNIQUE NOT NULL,
    user_id INTEGER REFERENCES users(id),
    subtotal DECIMAL(10,2) NOT NULL,
    tax DECIMAL(10,2) NOT NULL DEFAULT 0,
    discount DECIMAL(10,2) DEFAULT 0,
    total DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_reference VARCHAR(100),
    sale_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'completed'
);

-- ===== SALE ITEMS TABLE =====
CREATE TABLE sale_items (
    id SERIAL PRIMARY KEY,
    sale_id INTEGER REFERENCES sales(id) ON DELETE CASCADE,
    product_id INTEGER REFERENCES products(id),
    product_name VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL
);

-- ===== INVENTORY TRANSACTIONS TABLE =====
CREATE TABLE inventory_transactions (
    id SERIAL PRIMARY KEY,
    product_id INTEGER REFERENCES products(id),
    quantity_change INTEGER NOT NULL,
    reason VARCHAR(50) NOT NULL,
    user_id INTEGER REFERENCES users(id),
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===== INVOICE SEQUENCE =====
CREATE SEQUENCE invoice_seq START 1000;

-- ===== INDEXES =====
CREATE INDEX idx_products_barcode ON products(barcode);
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_sales_date ON sales(sale_time);
CREATE INDEX idx_sale_items_sale ON sale_items(sale_id);
CREATE INDEX idx_inventory_product ON inventory_transactions(product_id
-- ===== AUTO-UPDATE TIMESTAMP TRIGGER =====
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    NEW.version = OLD.version + 1;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_products_updated_at
    BEFORE UPDATE ON products
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ===== STOCK UPDATE TRIGGER ON SALE =====
CREATE OR REPLACE FUNCTION update_stock_on_sale()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE products
    SET stock = stock - NEW.quantity
    WHERE id = NEW.product_id
    AND stock >= NEW.quantity;

    INSERT INTO inventory_transactions (product_id, quantity_change, reason, user_id)
    VALUES (NEW.product_id, -NEW.quantity, 'sale',
            (SELECT user_id FROM sales WHERE id = NEW.sale_id));

    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER trigger_update_stock
    AFTER INSERT ON sale_items
    FOR EACH ROW
    EXECUTE FUNCTION update_stock_on_sale();

-- ===== DAILY SALES VIEW =====
CREATE VIEW daily_sales_summary AS
SELECT
    DATE(sale_time) as sale_date,
    COUNT(*) as transaction_count,
    SUM(total) as total_sales,
    SUM(tax) as total_tax,
    AVG(total) as average_transaction
FROM sales
WHERE status = 'completed'
GROUP BY DATE(sale_time)
ORDER BY sale_date DESC;

-- ============================================
-- TEST DATA
-- ============================================

-- Users (password: admin123 and cash123)
INSERT INTO users (username, password_hash, full_name, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrator', 'admin'),
('cashier', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Cashier User', 'cashier');

-- Categories
INSERT INTO categories (name, description) VALUES
('Beverages', 'Drinks and beverages'),
('Snacks', 'Light snacks and chips'),
('Groceries', 'Daily grocery items');

-- Products
INSERT INTO products (name, barcode, price, cost, stock, min_stock, category_id) VALUES
('Coffee', '1001', 2.50, 1.00, 100, 10, 1),
('Tea', '1002', 1.80, 0.70, 80, 10, 1),
('Water Bottle', '1003', 0.99, 0.30, 200, 20, 1),
('Orange Juice', '1004', 3.00, 1.50, 60, 10, 1),
('Potato Chips', '2001', 1.50, 0.60, 150, 15, 2),
('Chocolate Bar', '2002', 2.00, 1.20, 75, 10, 2),
('Cookies', '2003', 1.80, 0.90, 100, 10, 2),
('Rice 1kg', '3001', 3.50, 2.00, 50, 5, 3),
('Bread', '3002', 1.20, 0.50, 30, 5, 3),
('Milk 1L', '3003', 2.20, 1.10, 40, 8, 3);

-- Add missing columns to sales table
ALTER TABLE sales 
ADD COLUMN IF NOT EXISTS cashier_name VARCHAR(100),
ADD COLUMN IF NOT EXISTS amount_paid DECIMAL(10,2) DEFAULT 0,
ADD COLUMN IF NOT EXISTS change_amount DECIMAL(10,2) DEFAULT 0;

SELECT column_name, data_type 
FROM information_schema.columns 
WHERE table_name = 'sales' 
ORDER BY ordinal_position;