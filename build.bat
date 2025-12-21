@echo off
echo 开始构建蔓莎公主摄影系统...

echo 1. 构建管理后台...
cd admin
call npm install --registry=https://registry.npmmirror.com
call npm run build
cd ..

echo 2. 复制管理后台到后端...
if not exist "backend\src\main\resources\static\admin" mkdir "backend\src\main\resources\static\admin"
xcopy "admin\dist\*" "backend\src\main\resources\static\admin\" /E /Y

echo 3. 构建Docker镜像...
docker build -t photographymall-photography-api ./backend

echo 构建完成！
echo 启动服务: docker-compose up -d
echo 访问小程序: 项目根目录
echo 访问管理后台: http://localhost:8080/admin

pause