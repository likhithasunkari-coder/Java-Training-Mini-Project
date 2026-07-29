-- =====================================================================
-- SmartMart Sales & Inventory Management System
-- Database schema and sample seed data
-- =====================================================================

CREATE DATABASE IF NOT EXISTS smartmart_db;
USE smartmart_db;

-- ---------------------------------------------------------------------
-- Table: Customers
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS Order_Items;
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS Products;
DROP TABLE IF EXISTS Customers;

CREATE TABLE Customers (
    customer_id   INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    phone         VARCHAR(20),
    email         VARCHAR(100),
    city          VARCHAR(50)
);

-- ---------------------------------------------------------------------
-- Table: Products
-- ---------------------------------------------------------------------
CREATE TABLE Products (
    product_id   INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category     VARCHAR(50),
    price        DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    stock        INT NOT NULL DEFAULT 0
);

-- ---------------------------------------------------------------------
-- Table: Orders
-- ---------------------------------------------------------------------
CREATE TABLE Orders (
    order_id    INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES Customers(customer_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Table: Order_Items
-- ---------------------------------------------------------------------
CREATE TABLE Order_Items (
    item_id    INT AUTO_INCREMENT PRIMARY KEY,
    order_id   INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    price      DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_items_order FOREIGN KEY (order_id)
        REFERENCES Orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_items_product FOREIGN KEY (product_id)
        REFERENCES Products(product_id)
);

-- ---------------------------------------------------------------------
-- Sample seed data
-- ---------------------------------------------------------------------
INSERT INTO Customers (customer_name, phone, email, city) VALUES
('Ananya Rao', '9876543210', 'ananya.rao@example.com', 'Hyderabad'),
('Vikram Singh', '9876500011', 'vikram.singh@example.com', 'Bengaluru'),
('Priya Nair', '9876500022', 'priya.nair@example.com', 'Chennai'),
('Rahul Mehta', '9876500033', 'rahul.mehta@example.com', 'Mumbai');

INSERT INTO Products (product_name, category, price, stock) VALUES
('Wireless Mouse', 'Electronics', 499.00, 50),
('Bluetooth Speaker', 'Electronics', 1499.00, 30),
('Notebook A5', 'Stationery', 60.00, 200),
('Ceramic Mug', 'Home', 250.00, 80),
('LED Desk Lamp', 'Home', 899.00, 25);

-- A couple of sample orders so reports have data to show out of the box.
INSERT INTO Orders (customer_id, order_date) VALUES
(1, NOW()),
(2, NOW());

INSERT INTO Order_Items (order_id, product_id, quantity, price) VALUES
(1, 1, 2, 499.00),
(1, 3, 5, 60.00),
(2, 2, 1, 1499.00);

-- Reflect the seed orders in stock levels.
UPDATE Products SET stock = stock - 2 WHERE product_id = 1;
UPDATE Products SET stock = stock - 5 WHERE product_id = 3;
UPDATE Products SET stock = stock - 1 WHERE product_id = 2;
