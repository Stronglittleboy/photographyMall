# 数据模型设计

## 核心原则

- **简洁性**：4 张核心表满足所有需求
- **可扩展性**：新功能通过添加字段或表实现
- **性能**：常用查询已优化了索引

---

## 数据表结构

### 1. users（用户表）

存储所有用户信息，包括管理员和普通用户。

```sql
CREATE TABLE users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  mobile VARCHAR(11) UNIQUE NOT NULL,          -- 手机号
  password_hash VARCHAR(255) NOT NULL,        -- 密码哈希
  nickname VARCHAR(50),                       -- 昵称
  role ENUM('user', 'admin') DEFAULT 'user',  -- 角色
  avatar_url VARCHAR(500),                    -- 头像
  is_active BOOLEAN DEFAULT TRUE,             -- 是否激活
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  INDEX idx_mobile (mobile),
  INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**说明**：
- `role` 决定用户权限：user 只能查看和预约，admin 可以管理服务和预约
- `mobile` 作为登录字段，唯一约束保证一个手机号一个账户
- 密码统一哈希存储，不存明文

---

### 2. categories（分类表）

服务分类，用户浏览时可按分类筛选。

```sql
CREATE TABLE categories (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL UNIQUE,           -- 分类名称
  icon_url VARCHAR(500),                      -- 分类图标
  sort_order INT DEFAULT 0,                   -- 排序权重
  is_active BOOLEAN DEFAULT TRUE,             -- 是否显示
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  INDEX idx_sort_order (sort_order),
  INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**说明**：
- `sort_order` 越大越靠前
- `is_active` 可以软删除分类而不丢失历史数据
- 示例：艺术写真、证件照、婚纱写真等

---

### 3. services（服务商品表）

核心业务表，存储所有摄影服务。

```sql
CREATE TABLE services (
  id INT PRIMARY KEY AUTO_INCREMENT,
  category_id INT NOT NULL,                   -- 所属分类
  name VARCHAR(100) NOT NULL,                 -- 服务名称
  description TEXT,                           -- 服务描述
  price DECIMAL(10, 2) NOT NULL,              -- 价格
  images JSON,                                -- 图片URL数组 ["url1", "url2", ...]
  status ENUM('online', 'offline') DEFAULT 'online', -- 上架状态
  sort_order INT DEFAULT 0,                   -- 排序权重
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  FOREIGN KEY fk_category (category_id) REFERENCES categories(id),
  INDEX idx_category_id (category_id),
  INDEX idx_status (status),
  INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**说明**：
- `images` 用 JSON 数组存储多张图片 URL（来自小红书云存储）
- `status` 允许管理员上架/下架而不删除
- `sort_order` 管理员可自定义展示顺序
- 示例：名称="艺术写真套系"，价格=299.00

---

### 4. appointments（预约表）

用户预约记录。

```sql
CREATE TABLE appointments (
  id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT NOT NULL,                       -- 用户ID
  service_id INT NOT NULL,                    -- 服务ID
  appointment_date DATE NOT NULL,             -- 预约日期
  appointment_time VARCHAR(10),               -- 预约时间（如 "10:00"）
  customer_phone VARCHAR(11),                 -- 客户手机（可能不同于登录号）
  customer_name VARCHAR(50),                  -- 客户名称
  notes TEXT,                                 -- 备注信息
  status ENUM('pending', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  FOREIGN KEY fk_user (user_id) REFERENCES users(id),
  FOREIGN KEY fk_service (service_id) REFERENCES services(id),
  INDEX idx_user_id (user_id),
  INDEX idx_service_id (service_id),
  INDEX idx_status (status),
  INDEX idx_appointment_date (appointment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**说明**：
- `status` 四个状态：
  - pending: 待确认
  - confirmed: 已确认
  - completed: 已完成
  - cancelled: 已取消
- `customer_phone` 和 `customer_name` 允许用户填写代人预约的场景
- 索引优化查询：用户查自己的预约、管理员查特定日期的预约

---

## 数据关系图

```
users (1) ─────── (多) appointments ─────────(多) services
                                                    │
                                                    │ (多)
                                                    │
                                                (1) categories

- users.id → appointments.user_id
- services.id → appointments.service_id  
- categories.id → services.category_id
```

---

## 初始化 SQL

### 创建所有表

```sql
-- 切换数据库
USE photography_mall;

-- 创建 users 表
CREATE TABLE users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  mobile VARCHAR(11) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  nickname VARCHAR(50),
  role ENUM('user', 'admin') DEFAULT 'user',
  avatar_url VARCHAR(500),
  is_active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_mobile (mobile),
  INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建 categories 表
CREATE TABLE categories (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL UNIQUE,
  icon_url VARCHAR(500),
  sort_order INT DEFAULT 0,
  is_active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_sort_order (sort_order),
  INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建 services 表
CREATE TABLE services (
  id INT PRIMARY KEY AUTO_INCREMENT,
  category_id INT NOT NULL,
  name VARCHAR(100) NOT NULL,
  description TEXT,
  price DECIMAL(10, 2) NOT NULL,
  images JSON,
  status ENUM('online', 'offline') DEFAULT 'online',
  sort_order INT DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY fk_category (category_id) REFERENCES categories(id),
  INDEX idx_category_id (category_id),
  INDEX idx_status (status),
  INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建 appointments 表
CREATE TABLE appointments (
  id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT NOT NULL,
  service_id INT NOT NULL,
  appointment_date DATE NOT NULL,
  appointment_time VARCHAR(10),
  customer_phone VARCHAR(11),
  customer_name VARCHAR(50),
  notes TEXT,
  status ENUM('pending', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY fk_user (user_id) REFERENCES users(id),
  FOREIGN KEY fk_service (service_id) REFERENCES services(id),
  INDEX idx_user_id (user_id),
  INDEX idx_service_id (service_id),
  INDEX idx_status (status),
  INDEX idx_appointment_date (appointment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 插入示例数据

```sql
-- 创建两个管理员
INSERT INTO users (mobile, password_hash, nickname, role) VALUES
('13800000001', SHA2('admin123', 256), '李管理', 'admin'),
('13800000002', SHA2('admin456', 256), '王管理', 'admin');

-- 创建测试用户
INSERT INTO users (mobile, password_hash, nickname, role) VALUES
('18600000001', SHA2('user123', 256), '小李', 'user'),
('18600000002', SHA2('user456', 256), '小王', 'user');

-- 创建分类
INSERT INTO categories (name, icon_url, sort_order) VALUES
('艺术写真', 'https://storage.example.com/icon-art.png', 1),
('证件照', 'https://storage.example.com/icon-id.png', 2),
('婚纱写真', 'https://storage.example.com/icon-wedding.png', 3);

-- 创建服务
INSERT INTO services (category_id, name, description, price, images, sort_order) VALUES
(1, '艺术写真套系', '专业摄影棚拍摄，包含50张精选照片', 299.00, 
 '["https://storage.example.com/photo1.jpg", "https://storage.example.com/photo2.jpg"]', 1),
(2, '证件照（5张）', '高质量证件照，支持多种背景', 59.00, 
 '["https://storage.example.com/id1.jpg"]', 2),
(3, '婚纱写真-套系A', '全天跟拍，包含200张精选照片', 2999.00, 
 '["https://storage.example.com/wedding1.jpg"]', 3);

-- 创建预约
INSERT INTO appointments (user_id, service_id, appointment_date, appointment_time, customer_name, customer_phone, notes) VALUES
(3, 1, '2026-04-15', '10:00', '小李', '18600000001', '希望天气好'),
(4, 2, '2026-04-20', '14:30', '小王', '18600000002', '需要多个背景');
```

---

## 常用查询优化

### 查询某个用户的所有预约
```sql
SELECT a.*, s.name as service_name, s.price
FROM appointments a
JOIN services s ON a.service_id = s.id
WHERE a.user_id = ?
ORDER BY a.appointment_date DESC;
```

### 查询某日期的所有预约（用于管理员）
```sql
SELECT a.*, s.name as service_name, u.nickname as user_nickname
FROM appointments a
JOIN services s ON a.service_id = s.id
JOIN users u ON a.user_id = u.id
WHERE a.appointment_date = ?
ORDER BY a.appointment_time;
```

### 查询在线服务列表（分类分页）
```sql
SELECT s.*, c.name as category_name
FROM services s
JOIN categories c ON s.category_id = c.id
WHERE s.status = 'online' AND c.is_active = TRUE
ORDER BY c.sort_order, s.sort_order
LIMIT ? OFFSET ?;
```

---

## 扩展字段（未来需求可添加）

如果需要扩展功能：

- **支付**: 在 appointments 表添加 `payment_status`、`payment_method`
- **评价**: 新建 reviews 表，关联 appointments
- **优惠券**: 新建 coupons 表，在 appointments 中添加 `coupon_id`
- **时间段管理**: 新建 available_slots 表，管理员设置可用时间

---

**版本**: SIMPLE-2.0  
**分支**: dev  
**最后更新**: 2026-04-08  
**相关文档**: [核心架构](ARCHITECTURE-SIMPLE.md) | [API规范](API-SPECIFICATION.md)
