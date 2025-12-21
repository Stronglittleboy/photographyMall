-- 创建可工作的admin用户
-- 版本: V10.0
-- 创建时间: 2025-12-19
-- 使用经过验证的BCrypt哈希

-- 删除所有现有的admin用户
DELETE FROM admins WHERE username = 'admin';

-- 插入新的admin用户，使用经过验证的BCrypt哈希
-- 密码: admin123
-- BCrypt哈希: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyF5bB4M4jM8nQ8tDg2OHRnDUW2 (这是V1脚本中使用的原始哈希)
INSERT INTO admins (
    username, 
    password, 
    real_name, 
    email, 
    phone, 
    role, 
    is_active, 
    avatar,
    last_login_time,
    deleted_at,
    created_at, 
    created_by,
    updated_at, 
    updated_by
) VALUES (
    'admin',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyF5bB4M4jM8nQ8tDg2OHRnDUW2',
    '系统管理员',
    'admin@mansha.com',
    '13800138000',
    'admin',
    TRUE,
    '/avatar.png',
    NULL,
    NULL,
    NOW(),
    NULL,
    NOW(),
    NULL
);

-- 验证插入结果
SELECT 
    id, 
    username, 
    real_name, 
    role, 
    is_active, 
    deleted_at,
    created_at,
    SUBSTRING(password, 1, 20) as password_prefix
FROM admins 
WHERE username = 'admin';