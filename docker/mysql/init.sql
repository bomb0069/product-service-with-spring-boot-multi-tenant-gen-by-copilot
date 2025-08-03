-- Initialize the database with proper charset and collation
CREATE DATABASE IF NOT EXISTS productdb 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Create user and grant privileges
CREATE USER IF NOT EXISTS 'productuser'@'%' IDENTIFIED BY 'productpass';
GRANT ALL PRIVILEGES ON productdb.* TO 'productuser'@'%';
FLUSH PRIVILEGES;

-- Use the database
USE productdb;

-- Create products table with proper indexes for multi-tenant setup
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    sku VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(100),
    brand VARCHAR(100),
    stock_quantity INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    weight DOUBLE,
    dimensions VARCHAR(100),
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes for multi-tenant queries
    INDEX idx_tenant_id (tenant_id),
    UNIQUE INDEX idx_tenant_sku (tenant_id, sku),
    INDEX idx_tenant_category (tenant_id, category),
    INDEX idx_tenant_brand (tenant_id, brand),
    INDEX idx_tenant_active (tenant_id, is_active),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
