-- 创建数据库
CREATE DATABASE IF NOT EXISTS ecommerce_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ecommerce_db;

-- 设置时区
SET time_zone = '+08:00';

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER, ADMIN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 创建商品表
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    description TEXT COMMENT '商品描述',
    price DECIMAL(10, 2) NOT NULL COMMENT '价格',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存',
    category VARCHAR(50) COMMENT '分类',
    image_url VARCHAR(500) COMMENT '图片URL',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_name (name),
    INDEX idx_category (category),
    INDEX idx_price (price),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX idx_fulltext (name, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 创建订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10, 2) NOT NULL COMMENT '订单总金额',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态：PENDING, PAID, SHIPPED, DELIVERED, CANCELLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 创建订单项表
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '数量',
    price DECIMAL(10, 2) NOT NULL COMMENT '单价',
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单项表';

-- 插入测试用户数据
INSERT INTO users (username, password, email, role, created_at) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C', 'admin@example.com', 'ADMIN', NOW()),
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C', 'user1@example.com', 'USER', NOW()),
('user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C', 'user2@example.com', 'USER', NOW());

-- 注意：密码是 'password123' 的BCrypt加密值

-- 插入测试商品数据
INSERT INTO products (name, description, price, stock, category, image_url, created_at) VALUES
('iPhone 15 Pro', 'Apple iPhone 15 Pro 256GB 深空黑色', 8999.00, 50, '手机', 'https://example.com/images/iphone15pro.jpg', NOW()),
('MacBook Pro 14', 'Apple MacBook Pro 14英寸 M3芯片 16GB内存 512GB存储', 15999.00, 30, '电脑', 'https://example.com/images/macbookpro.jpg', NOW()),
('AirPods Pro', 'Apple AirPods Pro 第二代 主动降噪无线耳机', 1899.00, 100, '耳机', 'https://example.com/images/airpodspro.jpg', NOW()),
('iPad Air', 'Apple iPad Air 11英寸 M2芯片 256GB', 4999.00, 40, '平板', 'https://example.com/images/ipadair.jpg', NOW()),
('Apple Watch Series 9', 'Apple Watch Series 9 GPS 45mm 午夜色', 3299.00, 60, '智能手表', 'https://example.com/images/applewatch.jpg', NOW()),
('Magic Mouse', 'Apple Magic Mouse 无线鼠标', 699.00, 80, '配件', 'https://example.com/images/magicmouse.jpg', NOW()),
('Magic Keyboard', 'Apple Magic Keyboard 无线键盘', 899.00, 70, '配件', 'https://example.com/images/magickeyboard.jpg', NOW()),
('Studio Display', 'Apple Studio Display 27英寸 5K Retina显示器', 11499.00, 20, '显示器', 'https://example.com/images/studiodisplay.jpg', NOW()),
('HomePod mini', 'Apple HomePod mini 智能音箱', 749.00, 90, '智能家居', 'https://example.com/images/homepodmini.jpg', NOW()),
('AirTag', 'Apple AirTag 蓝牙追踪器 4件装', 799.00, 150, '配件', 'https://example.com/images/airtag.jpg', NOW());

-- 插入测试订单数据
INSERT INTO orders (user_id, total_amount, status, created_at) VALUES
(2, 8999.00, 'PAID', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(2, 1899.00, 'SHIPPED', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, 15999.00, 'DELIVERED', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(3, 4999.00, 'PENDING', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 插入测试订单项数据
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 1, 8999.00),
(2, 3, 1, 1899.00),
(3, 2, 1, 15999.00),
(4, 4, 1, 4999.00);
