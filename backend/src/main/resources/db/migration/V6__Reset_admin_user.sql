-- 重置admin用户数据
-- 版本: V6.0
-- 创建时间: 2025-12-19

-- 删除现有的admin用户（如果存在）
DELETE FROM admins WHERE username = 'admin';

-- 重新插入正确的admin用户，使用BCrypt加密的密码
-- 密码: admin123
-- BCrypt哈希: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyF5bB4M4jM8nQ8tDg2OHRnDUW2
INSERT INTO admins (username, password, real_name, email, role, is_active, created_at, updated_at) 
VALUES (
    'admin', 
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyF5bB4M4jM8nQ8tDg2OHRnDUW2', 
    '系统管理员', 
    'admin@mansha.com', 
    'admin', 
    TRUE, 
    NOW(), 
    NOW()
);

-- 验证插入结果
SELECT id, username, real_name, role, is_active, created_at 
FROM admins 
WHERE username = 'admin';