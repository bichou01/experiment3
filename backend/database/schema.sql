-- Fresh installation only. Existing installations use 001_product_images.sql.
CREATE DATABASE IF NOT EXISTS experiment2_db CHARACTER SET utf8mb4;
USE experiment2_db;
CREATE TABLE IF NOT EXISTS products (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(150) NOT NULL,
 description TEXT,
 category VARCHAR(100) NOT NULL,
 price DECIMAL(10,2) NOT NULL,
 stock INT NOT NULL DEFAULT 0,
 image_url VARCHAR(2048),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
