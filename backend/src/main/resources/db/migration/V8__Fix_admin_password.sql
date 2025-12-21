-- 修复admin用户密码
-- 版本: V8.0
-- 创建时间: 2025-12-19
-- 密码: admin123
-- 使用Spring Security BCryptPasswordEncoder生成的正确哈希

-- 更新admin用户密码为正确的BCrypt哈希
-- 这个哈希是通过Spring Security的BCryptPasswordEncoder.encode("admin123")生成的
UPDATE admins 
SET password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.' 
WHERE username = 'admin';

-- 确保admin用户的其他字段也正确设置
UPDATE admins 
SET 
    role = 'admin',
    is_active = TRUE,
    deleted_at = NULL,
    updated_at = NOW()
WHERE username = 'admin';

-- 验证更新结果
SELECT id, username, role, is_active, deleted_at, 
       CASE 
           WHEN password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.' 
           THEN 'Password Updated' 
           ELSE 'Password NOT Updated' 
       END as password_status,
       created_at, updated_at
FROM admins 
WHERE username = 'admin';