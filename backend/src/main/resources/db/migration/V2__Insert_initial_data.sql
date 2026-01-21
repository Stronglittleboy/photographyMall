-- 插入初始数据
-- 版本: V2.0
-- 创建时间: 2025-01-04

-- 插入默认管理员账户
-- 密码: admin123
-- BCrypt哈希: $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.
INSERT INTO admins (username, password, real_name, email, phone, role, is_active, avatar, created_at, updated_at) VALUES 
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '系统管理员', 'admin@mansha.com', '13800138000', 'admin', TRUE, '/avatar.png', NOW(), NOW());

-- 插入默认店铺信息
INSERT INTO shops (name, tags, address, guide, parking, latitude, longitude, notice, business_hours, images, created_at, updated_at) VALUES 
('蔓莎公主摄影工作室',
 "写真, 证件照, 全家福, 情侣照",
 '北京市朝阳区XX路XX号', 
 '地铁1号线XX站A出口步行5分钟', 
 '门口免费停车位10个', 
 39.9042, 116.4074, 
 '营业时间：9:00-21:00，欢迎预约！', 
 '9:00-21:00', 
 "",
 NOW(), 
 NOW());

-- 插入默认服务分类
INSERT INTO service_categories (name, description, sort_order, is_active, created_at, updated_at) VALUES 
('证件照', '专业证件照拍摄服务', 1, TRUE, NOW(), NOW()),
('个人写真', '个人艺术写真拍摄', 2, TRUE, NOW(), NOW()),
('情侣写真', '情侣主题写真拍摄', 3, TRUE, NOW(), NOW()),
('全家福', '家庭合影拍摄服务', 4, TRUE, NOW(), NOW());

-- 插入默认服务项目
INSERT INTO service_items (category_id, name, description, price, original_price, duration, valid_time, is_active, created_at, updated_at) VALUES 
(1, '标准证件照', '1寸、2寸证件照拍摄，包含精修', 88.00, 128.00, 60, '周一至周五', TRUE, NOW(), NOW()),
(1, '精修证件照', '高端证件照拍摄，专业精修', 128.00, 168.00, 90, '全时段可用', TRUE, NOW(), NOW()),
(2, '基础写真套餐', '个人写真拍摄，包含5张精修照片', 288.00, 388.00, 120, '全时段可用', TRUE, NOW(), NOW()),
(2, '精品写真套餐', '个人写真拍摄，包含10张精修照片', 488.00, 588.00, 180, '全时段可用', TRUE, NOW(), NOW()),
(3, '情侣基础套餐', '情侣写真拍摄，包含8张精修照片', 588.00, 688.00, 150, '全时段可用', TRUE, NOW(), NOW()),
(4, '全家福套餐', '家庭合影拍摄，包含6张精修照片', 388.00, 488.00, 120, '全时段可用', TRUE, NOW(), NOW());

-- 插入示例优惠活动
INSERT INTO discounts (title, description, discount_type, discount_value, min_amount, valid_from, valid_to, usage_limit, is_active, created_at, updated_at) VALUES 
('证件照8折优惠', '证件照套餐限时8折优惠', 'percentage', 20.00, 0, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 100, TRUE, NOW(), NOW()),
('写真套餐满减', '写真套餐满300减50', 'fixed', 50.00, 300.00, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 50, TRUE, NOW(), NOW());