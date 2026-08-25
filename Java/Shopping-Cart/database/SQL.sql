-- ============================================================
-- DATABASE: shopping_cart_db
-- ============================================================

CREATE DATABASE db_shopping_cart;

USE db_shopping_cart;

-- ============================================================
-- USERS TABLE
-- ============================================================

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'CUSTOMER'
);

-- ============================================================
-- PRODUCTS TABLE
-- ============================================================

CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL
);

-- ============================================================
-- CART TABLE
-- ============================================================

CREATE TABLE cart (
    cart_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- ============================================================
-- CART ITEMS
-- ============================================================

CREATE TABLE cart_items (
    cart_item_id INT PRIMARY KEY AUTO_INCREMENT,
    cart_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,

    FOREIGN KEY (cart_id)
        REFERENCES cart(cart_id)
        ON DELETE CASCADE,

    FOREIGN KEY (product_id)
        REFERENCES products(product_id),

    UNIQUE(cart_id, product_id)
);

-- ============================================================
-- ORDERS
-- ============================================================

CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(30) DEFAULT 'PLACED',

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

-- ============================================================
-- ORDER ITEMS
-- ============================================================

CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (order_id)
        REFERENCES orders(order_id)
        ON DELETE CASCADE,

    FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);

-- ============================================================
-- DEFAULT ADMIN
-- ============================================================

INSERT INTO users(name, email, password, role)
VALUES ('Administrator', 'admin@gmail.com', 'admin123', 'ADMIN');

-- ============================================================
-- SAMPLE PRODUCTS
-- ============================================================

INSERT INTO products(name, description, price, stock)
VALUES
('Laptop', '15 inch laptop', 55000.00, 10),
('Mouse', 'Wireless mouse', 800.00, 30),
('Keyboard', 'Mechanical keyboard', 2500.00, 20),
('Monitor', '24 inch monitor', 12000.00, 15),
('Headphone', 'Wireless headphone', 3000.00, 25);