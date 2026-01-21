-- 创建预约表
USE photography_shop;

-- 创建预约表
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    appointment_no VARCHAR(50) NOT NULL UNIQUE COMMENT '预约号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    shop_id BIGINT NOT NULL DEFAULT 1 COMMENT '店铺ID',
    order_id BIGINT NULL COMMENT '关联订单ID',
    service_type VARCHAR(100) NOT NULL COMMENT '服务类型',
    appointment_time DATETIME NOT NULL COMMENT '预约时间',
    duration INT NOT NULL DEFAULT 60 COMMENT '预约时长(分钟)',
    status ENUM('pending', 'confirmed', 'completed', 'cancelled') NOT NULL DEFAULT 'pending' COMMENT '预约状态',
    customer_name VARCHAR(50) NOT NULL COMMENT '客户姓名',
    customer_phone VARCHAR(20) NOT NULL COMMENT '客户手机',
    notes TEXT NULL COMMENT '预约备注',
    deleted_at DATETIME NULL COMMENT '软删除时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by BIGINT NULL COMMENT '创建人ID',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by BIGINT NULL COMMENT '更新人ID',
    
    INDEX idx_user_id (user_id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_appointment_time (appointment_time),
    INDEX idx_status (status),
    INDEX idx_appointment_no (appointment_no),
    INDEX idx_deleted_at (deleted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约表';

-- 插入测试数据
INSERT INTO appointments (
    appointment_no, user_id, shop_id, service_type, appointment_time, 
    duration, status, customer_name, customer_phone, notes
) VALUES 
(
    'APT20260103001', 1, 1, '个人写真摄影', '2026-01-05 10:00:00', 
    60, 'pending', '李小姐', '13812345678', '希望拍摄清新风格'
),
(
    'APT20260103002', 2, 1, '情侣写真摄影', '2026-01-05 14:00:00', 
    90, 'confirmed', '王先生', '13987654321', '情侣写真拍摄'
),
(
    'APT20260103003', 1, 1, '商业摄影', '2026-01-06 16:00:00', 
    120, 'pending', '张总', '13666777888', '商业形象照拍摄'
);