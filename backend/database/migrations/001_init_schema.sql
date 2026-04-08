-- Photography Mall Database Schema
-- MySQL 5.7+ with UTF-8MB4 collation

CREATE DATABASE IF NOT EXISTS photography_mall;
USE photography_mall;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    mobile VARCHAR(20) UNIQUE NOT NULL COMMENT '手机号',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希值',
    nickname VARCHAR(100) COMMENT '昵称',
    avatar_url VARCHAR(500) COMMENT '头像URL',
    role ENUM('user', 'admin') DEFAULT 'user' COMMENT '用户角色',
    is_active TINYINT DEFAULT 1 COMMENT '是否激活',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_mobile (mobile),
    INDEX idx_role (role),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    icon_url VARCHAR(500) COMMENT '图标URL',
    description VARCHAR(500) COMMENT '分类描述',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    is_active TINYINT DEFAULT 1 COMMENT '是否激活',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_sort_order (sort_order),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务分类表';

-- Services Table
CREATE TABLE IF NOT EXISTS services (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '服务ID',
    category_id INT NOT NULL COMMENT '分类ID',
    name VARCHAR(200) NOT NULL COMMENT '服务名称',
    description TEXT COMMENT '服务描述',
    price DECIMAL(10, 2) NOT NULL COMMENT '服务价格',
    images JSON COMMENT '服务图片JSON数组',
    status ENUM('online', 'offline') DEFAULT 'offline' COMMENT '上线状态',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务商品表';

-- Appointments Table
CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    user_id INT NOT NULL COMMENT '用户ID',
    service_id INT NOT NULL COMMENT '服务ID',
    appointment_date DATE NOT NULL COMMENT '预约日期',
    appointment_time VARCHAR(5) NOT NULL COMMENT '预约时间(HH:MM)',
    customer_name VARCHAR(50) COMMENT '客户名称',
    customer_phone VARCHAR(20) COMMENT '客户手机',
    notes TEXT COMMENT '预约备注',
    status ENUM('pending', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '预约状态',
    cancel_reason VARCHAR(500) COMMENT '取消原因',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_service_id (service_id),
    INDEX idx_appointment_date (appointment_date),
    INDEX idx_status (status),
    UNIQUE KEY unique_appointment_slot (service_id, appointment_date, appointment_time, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约表';

-- Insert sample data
INSERT INTO categories (name, icon_url, description, sort_order, is_active) VALUES
('人像摄影', 'https://cdn.example.com/portrait.png', '专业人像摄影服务', 1, 1),
('婚礼摄影', 'https://cdn.example.com/wedding.png', '婚礼全程摄影服务', 2, 1),
('产品摄影', 'https://cdn.example.com/product.png', '商品产品摄影服务', 3, 1),
('活动摄影', 'https://cdn.example.com/event.png', '企业活动摄影服务', 4, 1);

INSERT INTO services (category_id, name, description, price, images, status, sort_order) VALUES
(1, '个人写真', '一小时个人写真服务，包含精修5张照片', 399.00, '["https://cdn.example.com/portrait1.jpg"]', 'online', 1),
(1, '证件照', '标准证件照拍摄', 99.00, '["https://cdn.example.com/id-photo.jpg"]', 'online', 2),
(2, '婚礼跟拍全天', '婚礼全天跟拍服务', 3999.00, '["https://cdn.example.com/wedding1.jpg"]', 'online', 1),
(3, '产品摄影套餐', '10-20件产品拍摄', 1299.00, '["https://cdn.example.com/product1.jpg"]', 'online', 1);

INSERT INTO users (mobile, password_hash, nickname, role, is_active) VALUES
('13800138000', '$2y$10$...', '测试用户', 'user', 1),
('13100131000', '$2y$10$...', '管理员', 'admin', 1);
