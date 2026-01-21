-- 蔓莎公主摄影小程序数据库初始化脚本
-- 版本: V1.0
-- 创建时间: 2025-01-04
-- 包含所有表结构和is_deleted逻辑删除字段

-- 店铺表
CREATE TABLE shops (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  name VARCHAR(100) NOT NULL COMMENT '店铺名称',
  tags VARCHAR(500) COMMENT '拍摄标签(逗号分隔)',
  address TEXT COMMENT '店铺地址',
  guide TEXT COMMENT '到店指引',
  parking TEXT COMMENT '停车信息',
  latitude DECIMAL(10, 8) COMMENT '纬度',
  longitude DECIMAL(11, 8) COMMENT '经度',
  notice TEXT COMMENT '店铺公告',
  business_hours VARCHAR(200) COMMENT '营业时间',
  images VARCHAR(1000) COMMENT '轮播图片URLs(逗号分隔)',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺信息表';

-- 用户表
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  xhs_open_id VARCHAR(100) UNIQUE NOT NULL COMMENT '小红书openId',
  nick_name VARCHAR(50) COMMENT '用户昵称',
  avatar_url TEXT COMMENT '头像URL',
  phone VARCHAR(20) COMMENT '手机号',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 管理员表
CREATE TABLE admins (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
  real_name VARCHAR(50) COMMENT '真实姓名',
  email VARCHAR(100) COMMENT '邮箱',
  phone VARCHAR(20) COMMENT '手机号',
  role ENUM('admin', 'operator') DEFAULT 'operator' COMMENT '角色',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  avatar VARCHAR(500) COMMENT '头像URL',
  last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 服务分类表
CREATE TABLE service_categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  description TEXT COMMENT '分类描述',
  icon_url VARCHAR(200) COMMENT '图标URL',
  sort_order INT DEFAULT 0 COMMENT '排序',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务分类表';

-- 服务项目表
CREATE TABLE service_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  name VARCHAR(100) NOT NULL COMMENT '服务名称',
  description TEXT COMMENT '服务描述',
  price DECIMAL(10, 2) NOT NULL COMMENT '价格',
  original_price DECIMAL(10, 2) COMMENT '原价',
  duration INT COMMENT '服务时长(分钟)',
  image_url VARCHAR(500) COMMENT '服务图片URL',
  valid_time VARCHAR(100) COMMENT '有效时间',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (category_id) REFERENCES service_categories(id) ON DELETE CASCADE,
  INDEX idx_category_id (category_id),
  INDEX idx_is_active (is_active),
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目表';

-- 订单表
CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  order_no VARCHAR(32) UNIQUE NOT NULL COMMENT '订单号',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  shop_id BIGINT NOT NULL COMMENT '店铺ID',
  service_items VARCHAR(2000) NOT NULL COMMENT '服务项目详情(逗号分隔)',
  total_amount DECIMAL(10, 2) NOT NULL COMMENT '订单总金额',
  paid_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '已支付金额',
  status ENUM('pending', 'paid', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '订单状态',
  payment_method VARCHAR(20) COMMENT '支付方式',
  payment_time TIMESTAMP NULL COMMENT '支付时间',
  notes TEXT COMMENT '订单备注',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE,
  INDEX idx_order_no (order_no),
  INDEX idx_user_id (user_id),
  INDEX idx_status (status),
  INDEX idx_created_at (created_at),
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 预约表
CREATE TABLE appointments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  appointment_no VARCHAR(32) UNIQUE NOT NULL COMMENT '预约号',
  user_id BIGINT COMMENT '用户ID（可空，支持匿名预约）',
  shop_id BIGINT COMMENT '店铺ID（可空）',
  order_id BIGINT COMMENT '关联订单ID',
  service_type VARCHAR(50) NOT NULL COMMENT '服务类型',
  appointment_time DATETIME NOT NULL COMMENT '预约时间',
  duration INT DEFAULT 60 COMMENT '预约时长(分钟)',
  status ENUM('pending', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '预约状态',
  customer_name VARCHAR(50) COMMENT '客户姓名',
  customer_phone VARCHAR(20) COMMENT '客户手机',
  notes TEXT COMMENT '预约备注',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
  FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE SET NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL,
  INDEX idx_appointment_no (appointment_no),
  INDEX idx_user_id (user_id),
  INDEX idx_appointment_time (appointment_time),
  INDEX idx_status (status),
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 优惠活动表
CREATE TABLE discounts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  title VARCHAR(100) NOT NULL COMMENT '活动标题',
  description TEXT COMMENT '活动描述',
  discount_type ENUM('percentage', 'fixed', 'gift') NOT NULL COMMENT '优惠类型',
  discount_value DECIMAL(10, 2) NOT NULL COMMENT '优惠值',
  min_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '最低消费金额',
  valid_from DATETIME NOT NULL COMMENT '生效时间',
  valid_to DATETIME NOT NULL COMMENT '失效时间',
  usage_limit INT DEFAULT 0 COMMENT '使用次数限制(0为无限制)',
  used_count INT DEFAULT 0 COMMENT '已使用次数',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_valid_time (valid_from, valid_to),
  INDEX idx_is_active (is_active),
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠活动表';

-- 用户反馈表
CREATE TABLE user_feedback (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  type ENUM('complaint', 'suggestion', 'praise', 'other') NOT NULL COMMENT '反馈类型',
  content TEXT NOT NULL COMMENT '反馈内容',
  contact_info VARCHAR(100) COMMENT '联系方式',
  status ENUM('pending', 'processing', 'resolved', 'closed') DEFAULT 'pending' COMMENT '处理状态',
  admin_reply TEXT COMMENT '管理员回复',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_user_id (user_id),
  INDEX idx_status (status),
  INDEX idx_type (type),
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- 支付记录表
CREATE TABLE payment_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  payment_no VARCHAR(64) UNIQUE NOT NULL COMMENT '支付流水号',
  third_party_no VARCHAR(64) COMMENT '第三方支付流水号',
  payment_method ENUM('wechat', 'alipay') NOT NULL COMMENT '支付方式',
  amount DECIMAL(10, 2) NOT NULL COMMENT '支付金额',
  status ENUM('pending', 'success', 'failed', 'refunded') DEFAULT 'pending' COMMENT '支付状态',
  paid_at TIMESTAMP NULL COMMENT '支付完成时间',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  INDEX idx_order_id (order_id),
  INDEX idx_payment_no (payment_no),
  INDEX idx_third_party_no (third_party_no),
  INDEX idx_status (status),
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 图片资源表
CREATE TABLE image_resources (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  category ENUM('shop_carousel', 'shop_logo', 'service_icon', 'service_image', 'user_avatar') NOT NULL COMMENT '图片类别',
  relative_path VARCHAR(500) NOT NULL COMMENT '小程序中的相对路径',
  original_name VARCHAR(200) COMMENT '原始文件名',
  file_size BIGINT COMMENT '文件大小(字节)',
  mime_type VARCHAR(50) COMMENT '文件类型',
  description TEXT COMMENT '图片描述',
  upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  sync_status ENUM('pending', 'synced', 'failed') DEFAULT 'pending' COMMENT '同步状态',
  sync_time TIMESTAMP NULL COMMENT '同步时间',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  is_deleted TINYINT(1) DEFAULT 0 COMMENT '是否删除(0-未删除,1-已删除)',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_category (category),
  INDEX idx_sync_status (sync_status),
  INDEX idx_relative_path (relative_path),
  INDEX idx_is_active (is_active),
  INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图片资源表';