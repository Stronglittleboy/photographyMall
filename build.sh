#!/bin/bash

echo "开始构建蔓莎公主摄影系统..."

# 构建管理后台
echo "1. 构建管理后台..."
cd admin
npm install --registry=https://registry.npmmirror.com
npm run build
cd ..

# 复制构建结果到后端静态资源目录
echo "2. 复制管理后台到后端..."
mkdir -p backend/src/main/resources/static
cp -r admin/dist/* backend/src/main/resources/static/admin/

# 构建Docker镜像
echo "3. 构建Docker镜像..."
docker build -t photographymall-photography-api ./backend

echo "构建完成！"
echo "启动服务: docker-compose up -d"
echo "访问小程序: 项目根目录"
echo "访问管理后台: http://localhost:8080/admin"