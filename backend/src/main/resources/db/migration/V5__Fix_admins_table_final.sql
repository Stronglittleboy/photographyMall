-- 最终修复admins表结构，确保与Admin实体类完全匹配
-- 版本: V5.0
-- 创建时间: 2025-12-19

-- 简单直接地添加缺失的deleted_at字段（如果不存在）
-- 由于V1脚本已经创建了admins表，我们只需要确保deleted_at字段存在

-- 检查deleted_at字段是否存在，如果不存在则添加
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'photography_shop' 
  AND TABLE_NAME = 'admins' 
  AND COLUMN_NAME = 'deleted_at';

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE admins ADD COLUMN deleted_at TIMESTAMP NULL COMMENT ''软删除时间''', 
    'SELECT ''deleted_at column already exists'' as message');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 为软删除字段添加索引（如果不存在）
SET @index_exists = 0;
SELECT COUNT(*) INTO @index_exists 
FROM INFORMATION_SCHEMA.STATISTICS 
WHERE TABLE_SCHEMA = 'photography_shop' 
  AND TABLE_NAME = 'admins' 
  AND INDEX_NAME = 'idx_admins_deleted_at';

SET @sql = IF(@index_exists = 0, 
    'CREATE INDEX idx_admins_deleted_at ON admins(deleted_at)', 
    'SELECT ''idx_admins_deleted_at index already exists'' as message');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 确保现有管理员记录的deleted_at字段为NULL（表示未删除）
UPDATE admins SET deleted_at = NULL WHERE deleted_at IS NOT NULL;