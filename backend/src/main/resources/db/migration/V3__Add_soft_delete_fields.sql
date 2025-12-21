-- 添加软删除字段到所有表
-- 版本: V3.0
-- 创建时间: 2024-12-20

-- 为shops表添加软删除字段
ALTER TABLE shops ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为users表添加软删除字段
ALTER TABLE users ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为admins表添加软删除字段
ALTER TABLE admins ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为service_categories表添加软删除字段
ALTER TABLE service_categories ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为service_items表添加软删除字段
ALTER TABLE service_items ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为orders表添加软删除字段
ALTER TABLE orders ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为appointments表添加软删除字段
ALTER TABLE appointments ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为discounts表添加软删除字段
ALTER TABLE discounts ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为user_feedback表添加软删除字段
ALTER TABLE user_feedback ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为payment_records表添加软删除字段
ALTER TABLE payment_records ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为image_resources表添加软删除字段
ALTER TABLE image_resources ADD COLUMN deleted_at TIMESTAMP NULL COMMENT '软删除时间';

-- 为软删除字段添加索引以提高查询性能
CREATE INDEX idx_shops_deleted_at ON shops(deleted_at);
CREATE INDEX idx_users_deleted_at ON users(deleted_at);
CREATE INDEX idx_admins_deleted_at ON admins(deleted_at);
CREATE INDEX idx_service_categories_deleted_at ON service_categories(deleted_at);
CREATE INDEX idx_service_items_deleted_at ON service_items(deleted_at);
CREATE INDEX idx_orders_deleted_at ON orders(deleted_at);
CREATE INDEX idx_appointments_deleted_at ON appointments(deleted_at);
CREATE INDEX idx_discounts_deleted_at ON discounts(deleted_at);
CREATE INDEX idx_user_feedback_deleted_at ON user_feedback(deleted_at);
CREATE INDEX idx_payment_records_deleted_at ON payment_records(deleted_at);
CREATE INDEX idx_image_resources_deleted_at ON image_resources(deleted_at);