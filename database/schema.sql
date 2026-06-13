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
    image_path VARCHAR(255),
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
    cashier_name VARCHAR(100),
    subtotal DECIMAL(10,2) NOT NULL,
    tax DECIMAL(10,2) NOT NULL DEFAULT 0,
    discount DECIMAL(10,2) DEFAULT 0,
    total DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_reference VARCHAR(100),
    amount_paid DECIMAL(10,2) DEFAULT 0,
    change_amount DECIMAL(10,2) DEFAULT 0,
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
    total_price DECIMAL(10,2) NOT NULL,
    sugar_level VARCHAR(20) DEFAULT '100',
    size VARCHAR(10) DEFAULT 'M',
    ice_level VARCHAR(20) DEFAULT 'Normal'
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
CREATE INDEX idx_inventory_product ON inventory_transactions(product_id);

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
-- TEST DATA - Café Menu
-- ============================================

-- Users (password: admin123 and cash123)
INSERT INTO users (username, password_hash, full_name, role) VALUES
('admin', '$2a$10$ew1SnO7W26zuIXp4da6vxu7w3nG6sOntQISYmI7Oajv7A5z.v2Mm2', 'Administrator', 'admin'),
('cashier', '$2a$10$tJ12UMRQEJ/.sCbr./3CPe9sBY..HAt8FvreuUa.zXxAUXCuRBGBC', 'Cashier User', 'cashier');

-- Categories
INSERT INTO categories (name, description) VALUES
('Cold Drinks', 'Iced beverages and cold coffee'),
('Hot Drinks', 'Warm beverages and hot coffee'),
('Frappe', 'Blended iced drinks'),
('Soda', 'Carbonated specialty drinks');

-- ===== COLD DRINKS =====
INSERT INTO products (name, barcode, image_path, price, cost, stock, min_stock, category_id) VALUES
('Palm Cream Coffee', '1001', '/icons/palm_cream_coffee.png', 2.00, 0.80, 100, 10, 1),
('Passion Cream', '1002', '/icons/passion_cream.png', 2.00, 0.80, 100, 10, 1),
('Ice Latte', '1003', '/icons/ice_latte.png', 1.50, 0.60, 100, 10, 1),
('Ice Americano', '1004', '/icons/ice_americano.png', 1.50, 0.50, 100, 10, 1),
('Ice Mocha', '1005', '/icons/ice_mocha.png', 1.50, 0.60, 100, 10, 1);

-- ===== HOT DRINKS =====
INSERT INTO products (name, barcode, image_path, price, cost, stock, min_stock, category_id) VALUES
('Hot Latte', '2001', '/icons/hot_latte.png', 1.50, 0.60, 100, 10, 2),
('Hot Americano', '2002', '/icons/hot_americano.png', 1.50, 0.50, 100, 10, 2),
('Hot Cappuccino', '2003', '/icons/hot_cappuccino.png', 1.50, 0.60, 100, 10, 2),
('Hot Chocolate', '2004', '/icons/hot_chocolate.png', 1.50, 0.60, 100, 10, 2),
('Hot Matcha Latte', '2005', '/icons/hot_matcha_latte.png', 1.50, 0.70, 100, 10, 2);

-- ===== FRAPPE =====
INSERT INTO products (name, barcode, image_path, price, cost, stock, min_stock, category_id) VALUES
('Strawberry Frappe', '3001', '/icons/strawberry_frappe.png', 2.00, 0.80, 100, 10, 3),
('Blueberry Frappe', '3002', '/icons/blueberry_frappe.png', 2.00, 0.80, 100, 10, 3),
('Green Tea Frappe', '3003', '/icons/green_tea_frappe.png', 2.00, 0.80, 100, 10, 3),
('Mocha Frappe', '3004', '/icons/mocha_frappe.png', 2.00, 0.80, 100, 10, 3),
('Chocolate Frappe', '3005', '/icons/chocolate_frappe.png', 2.00, 0.80, 100, 10, 3);

-- ===== SODA =====
INSERT INTO products (name, barcode, image_path, price, cost, stock, min_stock, category_id) VALUES
('Strawberry Soda', '4001', '/icons/strawberry_soda.png', 2.00, 0.70, 100, 10, 4),
('Blueberry Soda', '4002', '/icons/blueberry_soda.png', 2.00, 0.70, 100, 10, 4),
('Bluehawaii Soda', '4003', '/icons/bluehawaii_soda.png', 2.00, 0.70, 100, 10, 4);