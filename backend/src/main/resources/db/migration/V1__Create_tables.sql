-- 蔓莎公主摄影小程序数据库初始化脚本
-- 版本: V1.0
-- 创建时间: 2024-12-20

-- 店铺表
CREATE TABLE shops (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  name VARCHAR(100) NOT NULL COMMENT '店铺名称',
  tags JSON COMMENT '拍摄标签',
  address TEXT COMMENT '店铺地址',
  guide TEXT COMMENT '到店指引',
  parking TEXT COMMENT '停车信息',
  latitude DECIMAL(10, 8) COMMENT '纬度',
  longitude DECIMAL(11, 8) COMMENT '经度',
  notice TEXT COMMENT '店铺公告',
  business_hours VARCHAR(200) COMMENT '营业时间',
  images JSON COMMENT '轮播图片URLs',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺信息表';

-- 用户表
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  xhs_open_id VARCHAR(100) UNIQUE NOT NULL COMMENT '小红书openId',
  nick_name VARCHAR(50) COMMENT '用户昵称',
  avatar_url TEXT COMMENT '头像URL',
  phone VARCHAR(20) COMMENT '手机号',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID'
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
  deleted_at TIMESTAMP NULL COMMENT '软删除时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 服务分类表
CREATE TABLE service_categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  description TEXT COMMENT '分类描述',
  icon_url VARCHAR(200) COMMENT '图标URL',
  sort_order INT DEFAULT 0 COMMENT '排序',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID'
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
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (category_id) REFERENCES service_categories(id) ON DELETE CASCADE,
  INDEX idx_category_id (category_id),
  INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目表';

-- 订单表
CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  order_no VARCHAR(32) UNIQUE NOT NULL COMMENT '订单号',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  shop_id BIGINT NOT NULL COMMENT '店铺ID',
  service_items JSON NOT NULL COMMENT '服务项目详情',
  total_amount DECIMAL(10, 2) NOT NULL COMMENT '订单总金额',
  paid_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '已支付金额',
  status ENUM('pending', 'paid', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '订单状态',
  payment_method VARCHAR(20) COMMENT '支付方式',
  payment_time TIMESTAMP NULL COMMENT '支付时间',
  notes TEXT COMMENT '订单备注',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE,
  INDEX idx_order_no (order_no),
  INDEX idx_user_id (user_id),
  INDEX idx_status (status),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 预约表
CREATE TABLE appointments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  appointment_no VARCHAR(32) UNIQUE NOT NULL COMMENT '预约号',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  shop_id BIGINT NOT NULL COMMENT '店铺ID',
  order_id BIGINT COMMENT '关联订单ID',
  service_type VARCHAR(50) NOT NULL COMMENT '服务类型',
  appointment_time DATETIME NOT NULL COMMENT '预约时间',
  duration INT DEFAULT 60 COMMENT '预约时长(分钟)',
  status ENUM('pending', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '预约状态',
  customer_name VARCHAR(50) COMMENT '客户姓名',
  customer_phone VARCHAR(20) COMMENT '客户手机',
  notes TEXT COMMENT '预约备注',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (shop_id) REFERENCES shops(id) ON DELETE CASCADE,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL,
  INDEX idx_appointment_no (appointment_no),
  INDEX idx_user_id (user_id),
  INDEX idx_appointment_time (appointment_time),
  INDEX idx_status (status)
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
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_valid_time (valid_from, valid_to),
  INDEX idx_is_active (is_active)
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
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_user_id (user_id),
  INDEX idx_status (status),
  INDEX idx_type (type)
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
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  INDEX idx_order_id (order_id),
  INDEX idx_payment_no (payment_no),
  INDEX idx_third_party_no (third_party_no),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 图片资源表 (优化的文件存储方案)
CREATE TABLE image_resources (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  category ENUM('shop_carousel', 'shop_logo', 'service_icon', 'service_image', 'user_avatar') NOT NULL COMMENT '图片类别',
  relative_path VARCHAR(500) NOT NULL COMMENT '小程序中的相对路径',
  original_name VARCHAR(200) COMMENT '原始文件名',
  file_size BIGINT COMMENT '文件大小(字节)',
  mime_type VARCHAR(50) COMMENT '文件类型',
  upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  sync_status ENUM('pending', 'synced', 'failed') DEFAULT 'pending' COMMENT '同步状态',
  sync_time TIMESTAMP NULL COMMENT '同步时间',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  updated_by BIGINT COMMENT '更新人ID',
  INDEX idx_category (category),
  INDEX idx_sync_status (sync_status),
  INDEX idx_relative_path (relative_path),
  INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图片资源表';

-- 插入初始数据

-- 插入默认管理员账户
INSERT INTO admins (username, password, real_name, role, is_active) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyF5bB4M4jM8nQ8tDg2OHRnDUW2', '系统管理员', 'admin', TRUE);
-- 默认密码: admin123

-- 插入默认店铺信息
INSERT INTO shops (name, tags, address, guide, parking, latitude, longitude, notice, business_hours, images) VALUES 
('蔓莎公主摄影工作室', 
 JSON_ARRAY('写真', '证件照', '全家福', '情侣照'), 
 '北京市朝阳区XX路XX号', 
 '地铁1号线XX站A出口步行5分钟', 
 '门口免费停车位10个', 
 39.9042, 116.4074, 
 '营业时间：9:00-21:00，欢迎预约！', 
 '9:00-21:00', 
 JSON_ARRAY());

-- 插入默认服务分类
INSERT INTO service_categories (name, description, sort_order, is_active) VALUES 
('证件照', '专业证件照拍摄服务', 1, TRUE),
('个人写真', '个人艺术写真拍摄', 2, TRUE),
('情侣写真', '情侣主题写真拍摄', 3, TRUE),
('全家福', '家庭合影拍摄服务', 4, TRUE);

-- 插入默认服务项目
INSERT INTO service_items (category_id, name, description, price, original_price, duration, valid_time, is_active) VALUES 
(1, '标准证件照', '1寸、2寸证件照拍摄，包含精修', 88.00, 128.00, 60, '周一至周五', TRUE),
(1, '精修证件照', '高端证件照拍摄，专业精修', 128.00, 168.00, 90, '全时段可用', TRUE),
(2, '基础写真套餐', '个人写真拍摄，包含5张精修照片', 288.00, 388.00, 120, '全时段可用', TRUE),
(2, '精品写真套餐', '个人写真拍摄，包含10张精修照片', 488.00, 588.00, 180, '全时段可用', TRUE),
(3, '情侣基础套餐', '情侣写真拍摄，包含8张精修照片', 588.00, 688.00, 150, '全时段可用', TRUE),
(4, '全家福套餐', '家庭合影拍摄，包含6张精修照片', 388.00, 488.00, 120, '全时段可用', TRUE);

-- 插入示例优惠活动
INSERT INTO discounts (title, description, discount_type, discount_value, min_amount, valid_from, valid_to, usage_limit, is_active) VALUES 
('证件照8折优惠', '证件照套餐限时8折优惠', 'percentage', 20.00, 0, '2024-12-01 00:00:00', '2024-12-31 23:59:59', 100, TRUE),
('写真套餐满减', '写真套餐满300减50', 'fixed', 50.00, 300.00, '2024-12-01 00:00:00', '2024-12-31 23:59:59', 50, TRUE);