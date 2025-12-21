-- 检查Flyway迁移历史和admin用户状态
-- 版本: V7.0
-- 创建时间: 2025-12-19

-- 查看Flyway迁移历史
SELECT version, description, success, installed_on 
FROM flyway_schema_history 
ORDER BY installed_rank;

-- 查看admin用户信息
SELECT id, username, password, real_name, role, is_active, deleted_at, created_at 
FROM admins 
WHERE username = 'admin';