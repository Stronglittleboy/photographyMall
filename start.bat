@echo off
chcp 65001 >nul

echo 🚀 启动蔓莎公主摄影小程序后台服务...

REM 检查Docker是否安装
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Docker未安装，请先安装Docker Desktop
    pause
    exit /b 1
)

REM 检查docker-compose是否安装
docker-compose --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ docker-compose未安装，请先安装docker-compose
    pause
    exit /b 1
)

REM 创建必要的目录
echo 📁 创建必要的目录...
if not exist mysql-data mkdir mysql-data
if not exist uploads mkdir uploads
if not exist logs mkdir logs

REM 设置环境变量
if "%DB_PASSWORD%"=="" set DB_PASSWORD=123456
if "%JWT_SECRET%"=="" set JWT_SECRET=mySecretKey123456789012345678901234567890

echo 🔧 环境变量设置完成
echo    - 数据库密码: %DB_PASSWORD%
echo    - JWT密钥: %JWT_SECRET:~0,20%...

REM 启动服务
echo 🐳 启动Docker容器...
docker-compose up -d

REM 等待服务启动
echo ⏳ 等待服务启动...
timeout /t 10 /nobreak >nul

REM 检查服务状态
echo 🔍 检查服务状态...
docker-compose ps

echo.
echo ✅ 服务启动完成！
echo.
echo 📋 服务信息:
echo    - 后台API: http://localhost:8080/api/v1
echo    - 数据库: localhost:3306
echo    - 数据库名: photography_shop
echo    - 用户名: root
echo    - 密码: %DB_PASSWORD%
echo.
echo 🔗 API接口测试:
echo    curl http://localhost:8080/api/v1/shop/info
echo.
echo 📝 查看日志:
echo    docker-compose logs -f photography-api
echo.
echo 🛑 停止服务:
echo    docker-compose down
echo.
pause