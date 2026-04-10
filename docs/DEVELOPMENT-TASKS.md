# 开发任务清单

## 阶段1: 基础搭建 (P0)

### 1.1: 创建后端项目结构
- **依赖**: 无
- **验证**: 目录完整，`php -v` 可用
- **任务**:
  - [ ] 创建 backend/ 目录结构 (config, app/{Controllers,Models,Middleware}, routes, database/migrations)
  - [ ] 创建 .env, composer.json

### 1.2: 初始化 MySQL 数据库
- **依赖**: 无 (可并行)
- **验证**: `SHOW TABLES;` 返回 4 个表
- **任务**:
  - [ ] 创建 photography_mall 数据库
  - [ ] 执行 DATA-MODEL.md 中的 SQL 脚本
  - [ ] 插入初始示例数据

### 1.3: 配置 Composer 和 PHP autoload
- **依赖**: 1.1
- **验证**: `composer install` 成功
- **任务**:
  - [ ] 编写 composer.json (require php ^7.4, guzzlehttp/guzzle ^7.0)
  - [ ] 配置 PSR-4 autoload: App\ → app/
  - [ ] 执行 `composer install`

### 1.4: 创建小程序项目结构
- **依赖**: 无 (可并行)
- **验证**: `ls photographyMall/pages/` 返回所有页面目录
- **任务**:
  - [ ] 创建 pages/ 目录 (index, services/{detail,booking}, appointments/list, admin/{services,appointments}, login)
  - [ ] 创建 components/ 目录 (service-card, appointment-form, permission-gate)
  - [ ] 创建 utils/ 目录 (api.js, auth.js, permission.js)
  - [ ] 创建 styles/common.css

---

## 阶段2: API 实现 (P0)

### 2.1: JWT 认证中间件
- **依赖**: 1.2, 1.3
- **验证**: `curl -H "Bearer invalid"` 返回 401
- **任务**:
  - [ ] 编写 app/Middleware/AuthMiddleware.php (JWT decode + verify)
  - [ ] 支持从 Authorization 头提取 token
  - [ ] 单元测试: 有效/无效 token

### 2.2: 登录 API (POST /auth/login)
- **依赖**: 2.1, 1.2
- **验证**: 返回 token 和用户信息
- **任务**:
  - [ ] 编写 app/Controllers/AuthController.php::login()
  - [ ] 验证 mobile + password
  - [ ] 生成 JWT token，返回用户信息
  - [ ] 单元测试: 成功/失败场景

### 2.3: 获取用户信息 API (GET /auth/profile)
- **依赖**: 2.1
- **验证**: 带 token 返回用户信息，无 token 返回 401
- **任务**:
  - [ ] 编写 AuthController::profile()
  - [ ] 单元测试: 认证通过/失败

### 2.4: 分类列表 API (GET /categories)
- **依赖**: 1.2
- **验证**: 返回按 sort_order 排序的分类数组
- **任务**:
  - [ ] 编写 app/Controllers/CategoryController.php::list()
  - [ ] 支持 ?is_active=true 筛选
  - [ ] 单元测试: 返回格式正确

### 2.5: 服务列表 API (GET /services)
- **依赖**: 1.2, 2.4
- **验证**: 支持分页、分类筛选、搜索
- **任务**:
  - [ ] 编写 app/Controllers/ServiceController.php::list()
  - [ ] 支持 ?category_id=X&page=Y&limit=Z&keyword=W
  - [ ] 返回 {total, page, limit, services}
  - [ ] 单元测试: 分页、筛选、搜索

### 2.6: 服务详情 API (GET /services/:id)
- **依赖**: 1.2
- **验证**: 返回完整服务信息 + images JSON
- **任务**:
  - [ ] 编写 ServiceController::detail()
  - [ ] 单元测试: 存在/不存在的服务

---

## 阶段3: 前端页面搭建 (P1)

### 3.1: 首页 - 服务列表
- **依赖**: 1.4, 2.4, 2.5
- **验证**: 显示分类热点和服务列表，支持分类切换
- **任务**:
  - [ ] 编写 pages/index/index.js (onLoad, loadCategories, loadServices)
  - [ ] 编写 pages/index/index.wxml 页面结构
  - [ ] 实现分类切换和无限滚动加载
  - [ ] 集成测试: 分类加载、服务列表加载

### 3.2: 服务详情页
- **依赖**: 2.6, 3.1
- **验证**: 显示服务详情 + "立即预约"按钮
- **任务**:
  - [ ] 编写 pages/services/detail/index.js (loadServiceDetail, onBookingTap)
  - [ ] 编写 pages/services/detail/index.wxml 页面结构
  - [ ] 集成测试: 详情加载、跳转到预约页

### 3.3: 预约表单页面
- **依赖**: 2.2, 3.2
- **验证**: 填写表单提交后返回预约成功提示
- **任务**:
  - [ ] 编写 pages/services/booking/index.js (表单验证、POST /appointments)
  - [ ] 编写 pages/services/booking/index.wxml 页面结构
  - [ ] 实现登录检查、日期选择、表单验证
  - [ ] 集成测试: 成功提交、验证失败、未登录提示

---

## 阶段4: 功能联调 (P2)

### 4.1: 我的预约页面
- **依赖**: 2.2, 3.3
- **验证**: 显示用户所有预约，支持取消
- **任务**:
  - [ ] 编写 pages/appointments/list/index.js (loadMyAppointments, onCancelTap)
  - [ ] 编写 pages/appointments/list/index.wxml 页面结构
  - [ ] 集成测试: 列表加载、预约取消

### 4.2: 登录页面
- **依赖**: 2.2
- **验证**: 登录成功保存 token，跳转首页
- **任务**:
  - [ ] 编写 pages/login/index.js (表单验证、POST /auth/login、token 存储)
  - [ ] 编写 pages/login/index.wxml 页面结构
  - [ ] 集成测试: 有效/无效凭证

### 4.3: 管理员接口实现
- **依赖**: 2.1
- **验证**: 仅 admin 角色可访问
- **任务**:
  - [ ] 编写 POST/PUT/DELETE /admin/services (CRUD)
  - [ ] 编写 GET/PUT /admin/appointments (列表、审核)
  - [ ] 编写 AdminMiddleware 权限检查
  - [ ] 单元测试: 权限验证、CRUD 操作

### 4.4: 管理员界面
- **依赖**: 4.3
- **验证**: 支持服务编辑和预约审核
- **任务**:
  - [ ] 编写 pages/admin/services/index.js 和 wxml (服务列表、编辑、删除)
  - [ ] 编写 pages/admin/appointments/index.js 和 wxml (预约列表、审核)
  - [ ] 实现权限检查 (permission-gate 组件)
  - [ ] 集成测试: 服务管理、预约审核

---

## 阶段5: 测试与部署 (P3)

### 5.1: 端到端测试
- **验证**: 用户流程 (浏览 → 预约 → 确认) 可用
- **任务**:
  - [ ] 编写 E2E 测试脚本 (注册 → 登录 → 浏览 → 预约)
  - [ ] 执行所有关键流程测试
  - [ ] 文档化已知问题

### 5.2: 性能优化
- **任务**:
  - [ ] 为 services 表添加查询索引
  - [ ] 实现小程序端图片缓存
  - [ ] 测试 API 响应时间 (<200ms)

### 5.3: 部署到虚拟主机
- **任务**:
  - [ ] 配置虚拟主机环境 (PHP 7.4+, MySQL)
  - [ ] 上传后端代码到 ftp6307633@host105
  - [ ] 上传小程序到小红书小程序平台
  - [ ] 配置七牛云 CDN 域名
  - [ ] 验证生产环境正常

---

## 依赖关系图

```
1.1 ──┐
      ├──→ 1.2 ──────→ 1.3 ──→ 2.1 ──┐
1.4 ──┘                               ├──→ 2.2 ──→ 2.3 ──┐
                        1.2 ──→ 2.4 ──┤                 ├──→ 3.1 ──→ 3.2 ──→ 3.3
                                      ├──→ 2.5 ────────┤
                                      └──→ 2.6 ────────┘

2.2 ──→ 4.1
2.2 ──→ 4.2
2.1 ──→ 4.3 ──→ 4.4

3.3 ──┐
4.2 ──┤
4.4 ──┼──→ 5.1 ──→ 5.2 ──→ 5.3
5.1 ──┘
```

---

**版本**: v2.0  
**最后更新**: 2026-04-08  
**相关文档**: [核心架构](ARCHITECTURE-SIMPLE.md) | [数据模型](DATA-MODEL.md) | [API规范](API-SPECIFICATION.md)
