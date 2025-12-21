-- 创建数据库
CREATE DATABASE IF NOT EXISTS photography_shop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE photography_shop;

-- 管理员表
CREATE TABLE IF NOT EXISTS admins (
  id VARCHAR(36) PRIMARY KEY DEFAULT (UUID()),
  username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
  real_name VARCHAR(50) COMMENT '真实姓名',
  email VARCHAR(100) COMMENT '邮箱',
  phone VARCHAR(20) COMMENT '手机号',
  role ENUM('admin', 'operator') DEFAULT 'operator' COMMENT '角色',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 插入默认管理员账户
INSERT IGNORE INTO admins (id, username, password, real_name, role, is_active) VALUES 
('admin-001', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyF5bB4M4jM8nQ8tDg2OHRnDUW2', '系统管理员', 'admin', TRUE);
-- 默认密码: admin123