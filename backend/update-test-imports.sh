#!/bin/bash

# 更新测试文件中的包声明和import语句的脚本

echo "开始更新测试文件的import语句..."

# 更新测试文件中的import语句
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.controller|com.mansha.photography.web.controller|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.config|com.mansha.photography.web.config|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.dto|com.mansha.photography.application.dto|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.service\.impl|com.mansha.photography.domain.service|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.service|com.mansha.photography.application.service|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.entity|com.mansha.photography.infrastructure.persistence.entity|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.mapper|com.mansha.photography.infrastructure.persistence.mapper|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.util|com.mansha.photography.shared.util|g' {} \;

# 更新L1-L4路径
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.L1_entry\.controller|com.mansha.photography.web.controller|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.L2_coordination\.dto|com.mansha.photography.application.dto|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.L3_molecular\.service\.impl|com.mansha.photography.domain.service|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.L3_molecular\.service|com.mansha.photography.application.service|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.L4_atomic\.entity|com.mansha.photography.infrastructure.persistence.entity|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.L4_atomic\.mapper|com.mansha.photography.infrastructure.persistence.mapper|g' {} \;
find backend/src/test/java -name "*.java" -type f -exec sed -i 's|com\.mansha\.photography\.L4_atomic\.util|com.mansha.photography.shared.util|g' {} \;

echo "测试文件import语句更新完成！"