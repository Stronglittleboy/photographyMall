#!/bin/bash

# 更新包声明和import语句的脚本

echo "开始更新分层架构的包声明和import语句..."

# 定义新旧路径映射
declare -A path_mappings=(
    # Controller层
    ["com.mansha.photography.controller"]="com.mansha.photography.web.controller"
    
    # 配置层
    ["com.mansha.photography.config"]="com.mansha.photography.web.config"
    
    # 切面层
    ["com.mansha.photography.aspect"]="com.mansha.photography.shared.aspect"
    
    # DTO层
    ["com.mansha.photography.dto"]="com.mansha.photography.application.dto"
    ["com.mansha.photography.L2_coordination.dto"]="com.mansha.photography.application.dto"
    
    # Service层
    ["com.mansha.photography.service"]="com.mansha.photography.application.service"
    ["com.mansha.photography.L3_molecular.service"]="com.mansha.photography.application.service"
    
    # Service实现层
    ["com.mansha.photography.service.impl"]="com.mansha.photography.domain.service"
    ["com.mansha.photography.L3_molecular.service.impl"]="com.mansha.photography.domain.service"
    
    # Entity层
    ["com.mansha.photography.entity"]="com.mansha.photography.infrastructure.persistence.entity"
    ["com.mansha.photography.L4_atomic.entity"]="com.mansha.photography.infrastructure.persistence.entity"
    
    # Mapper层
    ["com.mansha.photography.mapper"]="com.mansha.photography.infrastructure.persistence.mapper"
    ["com.mansha.photography.L4_atomic.mapper"]="com.mansha.photography.infrastructure.persistence.mapper"
    
    # 工具类层
    ["com.mansha.photography.util"]="com.mansha.photography.infrastructure.util"
    ["com.mansha.photography.L4_atomic.util"]="com.mansha.photography.shared.util"
    
    # L1层映射
    ["com.mansha.photography.L1_entry.controller"]="com.mansha.photography.web.controller"
    ["com.mansha.photography.L1_entry.config"]="com.mansha.photography.web.config"
    ["com.mansha.photography.L1_entry.aspect"]="com.mansha.photography.shared.aspect"
)

# 更新所有Java文件中的包声明
echo "更新包声明..."
for old_path in "${!path_mappings[@]}"; do
    new_path="${path_mappings[$old_path]}"
    echo "  更新包声明: $old_path -> $new_path"
    
    # 更新包声明
    find backend/src/main/java/com/mansha/photography -name "*.java" -type f -exec sed -i "s|package $old_path|package $new_path|g" {} \;
    
    # 更新import语句
    find backend/src/main/java/com/mansha/photography -name "*.java" -type f -exec sed -i "s|import $old_path|import $new_path|g" {} \;
done

echo "包声明和import语句更新完成！"