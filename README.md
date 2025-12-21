# 蔓莎公主摄影小程序

基于小红书小程序的摄影工作室管理系统，包含前端管理后台和后端API服务。

## 🚀 快速开始

### 环境要求
- WSL2 (Ubuntu 20.04+)
- Node.js 16+
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### 一键启动

```bash
# 进入WSL环境
wsl -u hlw
cd /mnt/d/work/code/photographyMall/photographyMall

# 配置Docker无需sudo权限（首次运行）
chmod +x scripts/setup-docker.sh
./scripts/setup-docker.sh

# 启动开发环境
chmod +x dev.sh
./dev.sh
```

选择 `1) 🚀 开发环境启动` 即可一键启动所有服务。

## 📁 项目结构

```
photographyMall/
├── admin/                  # Vue3 管理后台
├── backend/                # Spring Boot 后端服务
├── pages/                  # 小红书小程序页面
├── utils/                  # 工具类
├── scripts/                # 脚本文件
├── logs/                   # 日志文件
├── dev.sh                  # 统一管理脚本
└── docker-compose.yml      # Docker配置
```

## 🛠 技术栈

### 后端技术栈
- Spring Boot 3.2.0
- Spring Security 6.2.0
- Spring Data JPA
- MySQL 8.0
- JWT Token认证

### 前端技术栈
- Vue 3 + Composition API
- Element Plus UI组件库
- Vite构建工具
- Axios HTTP客户端

## 🌐 访问地址

### 开发环境
- 前端开发服务器: http://localhost:3000
- 后端API服务: http://localhost:8080/api/v1
- 管理后台: http://localhost:3000

### 生产环境
- 管理后台: http://localhost:8080/admin/
- API接口: http://localhost:8080/api/v1

## 🔑 默认账号

- 用户名: `admin`
- 密码: `admin123`

## 📋 功能特性

### 管理后台功能
- 🏪 店铺信息管理
- 🛍️ 服务项目管理
- 📦 订单管理
- 📅 预约管理
- 💬 用户反馈管理
- 📊 数据统计分析

### 小红书小程序功能
- 🎨 服务展示
- 📱 在线预约
- 📋 订单管理
- 💭 用户反馈

### 系统特性
- 🔐 JWT Token认证 + 自动刷新
- 🌍 完整的CORS跨域支持
- 🐳 Docker容器化部署
- 📝 完整的日志记录
- 🔄 热重载开发环境

## 🎯 开发模式

### 开发环境启动
```bash
./dev.sh
# 选择 1) 开发环境启动
```

开发环境特点：
- 前端: Vite开发服务器 (http://localhost:3000)
- 后端: Java应用 (http://localhost:8080)
- 数据库: Docker MySQL容器
- 热重载: 前端代码修改自动刷新
- 代理: 前端自动代理API请求到后端

### 生产环境部署
```bash
./dev.sh
# 选择 2) 生产环境部署
```

生产环境特点：
- 前端: 构建后嵌入Spring Boot静态资源
- 后端: Docker容器运行
- 数据库: Docker MySQL容器
- 访问: http://localhost:8080/admin/

## 🔧 常用命令

```bash
# 查看服务状态
./dev.sh  # 选择 5) 查看服务状态

# 测试API接口
./dev.sh  # 选择 4) 测试API接口

# 查看日志
./dev.sh  # 选择 8) 查看日志

# 停止所有服务
./dev.sh  # 选择 6) 停止所有服务

# 清理环境
./dev.sh  # 选择 9) 清理环境
```

## 🐛 故障排除

### 常见问题

1. **Docker权限问题**
   ```bash
   ./scripts/setup-docker.sh
   # 然后重新登录WSL
   ```

2. **端口占用**
   ```bash
   # 检查端口占用
   netstat -tulpn | grep :8080
   netstat -tulpn | grep :3000
   netstat -tulpn | grep :3306
   ```

3. **数据库连接失败**
   ```bash
   # 检查MySQL容器状态
   docker compose ps mysql
   docker compose logs mysql
   ```

### 日志查看

- 后端日志: `logs/backend.log`
- Docker日志: `docker compose logs -f`
- 前端开发日志: 控制台输出

## 🔒 安全配置

- JWT Token认证机制
- BCrypt密码加密
- CORS跨域配置
- Spring Security安全配置
- 请求头验证

## 📚 API文档

### 认证接口
- `POST /api/v1/auth/admin/login` - 管理员登录
- `POST /api/v1/auth/admin/refresh` - 刷新Token
- `GET /api/v1/auth/admin/info` - 获取用户信息
- `POST /api/v1/auth/admin/logout` - 退出登录

### 业务接口
- 店铺管理: `/api/v1/shop/**`
- 服务管理: `/api/v1/services/**`
- 订单管理: `/api/v1/orders/**`
- 预约管理: `/api/v1/appointments/**`

## 📄 许可证

MIT License

---

**重要提醒**: 所有开发和部署操作都必须在WSL环境中执行，使用hlw用户账号。