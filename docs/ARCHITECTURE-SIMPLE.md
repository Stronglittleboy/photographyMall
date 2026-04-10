# 蔓莎公主摄影小程序 - 核心架构

## 项目定位

**核心功能**：展示 + 预约

蔓莎公主摄影小程序是基于小红书小程序平台的摄影服务预约平台。用户端浏览和预约摄影服务，管理端编辑和管理所有服务商品。两端集成在同一个小程序中，通过JWT+权限控制区分功能展示。

---

## 核心概念：服务商品

所有业务围绕"服务商品"这一概念：

```
服务商品
├── 名称、描述、价格
├── 分类标签
├── 图片展示
├── 上架/下架状态
└── 排序
```

---

## 两端功能划分

### 👤 用户端（权限：user）

1. **首页**：服务商品列表
   - 分类浏览
   - 搜索筛选

2. **详情页**：单个服务商品
   - 图片、描述、价格
   - "立即预约"按钮

3. **预约页**：填写预约信息
   - 选择日期/时间
   - 填写备注
   - 提交预约

4. **我的预约**：预约列表
   - 预约状态
   - 预约详情
   - 取消预约

### 👨‍💼 管理端（权限：admin）

1. **服务管理**：编辑服务商品
   - 创建新服务
   - 编辑现有服务（名称、价格、图片等）
   - 删除服务
   - 上架/下架
   - 排序

2. **预约管理**：审核和管理预约
   - 查看全部预约
   - 审核待机预约
   - 标记为完成/取消

---

## 系统架构

```
┌─────────────────────────────────────┐
│      小红书小程序                    │
│   （统一入口）                       │
│                                     │
│ ┌──────────────┐ ┌──────────────┐  │
│ │  用户界面    │ │  管理员界面  │  │
│ │ (权限:user) │ │ (权限:admin) │  │
│ └──────────────┘ └──────────────┘  │
└─────────────────┬───────────────────┘
                  │
            ┌─────▼─────┐
            │   PHP API   │
            │  (虚拟主机)  │
            │ JWT认证    │
            │ 权限检查   │
            └─────┬─────┘
                  │
         ┌────────┼────────┐
         │                 │
         ▼                 ▼
    ┌─────────┐      ┌──────────────┐
    │ MySQL   │      │小红书云存储   │
    │ 50M+    │      │   (CDN)      │
    └─────────┘      └──────────────┘
```

---

## API 设计概览

### 认证接口
```
POST   /auth/login              - 登录
GET    /auth/profile            - 获取用户信息
```

### 服务接口（用户端）
```
GET    /services                - 服务列表（分页、分类筛选）
GET    /services/:id            - 服务详情
GET    /categories              - 分类列表
```

### 预约接口（用户端）
```
POST   /appointments            - 创建预约
GET    /appointments            - 我的预约列表
PUT    /appointments/:id/cancel - 取消预约
```

### 管理接口（需admin权限）
```
POST   /admin/services          - 创建服务
PUT    /admin/services/:id      - 编辑服务
DELETE /admin/services/:id      - 删除服务
GET    /admin/appointments      - 全部预约
PUT    /admin/appointments/:id  - 审核预约
```

详见 [API-SPECIFICATION.md](API-SPECIFICATION.md)

---

## 前端目录结构

```
pages/
├── index/                      # 首页（服务列表）
├── services/
│   ├── detail/                # 服务详情
│   └── booking/               # 预约表单
├── appointments/
│   └── list/                  # 我的预约
├── admin/                     # 管理员模块
│   ├── services/              # 服务管理
│   └── appointments/          # 预约管理
└── login/                     # 登录

components/
├── service-card/              # 服务卡片
├── appointment-form/          # 预约表单
└── permission-gate/           # 权限检查

utils/
├── api.js                     # API调用
├── auth.js                    # 认证
└── permission.js              # 权限检查
```

---

## 后端目录结构

```
backend/
├── config/
│   ├── database.php
│   └── app.php
├── app/
│   ├── Controllers/
│   │   ├── AuthController.php
│   │   ├── ServiceController.php
│   │   └── AppointmentController.php
│   ├── Models/
│   │   ├── User.php
│   │   ├── Service.php
│   │   ├── Appointment.php
│   │   └── Category.php
│   └── Middleware/
│       ├── AuthMiddleware.php
│       └── AdminMiddleware.php
├── routes/
│   └── api.php
└── database/
    └── migrations/
```

---

## 开发流程

### 阶段1：基础搭建（Week 1）
- [ ] 数据库初始化
- [ ] 后端API框架搭建
- [ ] 前端小程序框架搭建

### 阶段2：核心功能（Week 2）
- [ ] JWT认证系统
- [ ] 服务商品CRUD API
- [ ] 用户端展示页、详情页

### 阶段3：预约功能（Week 3）
- [ ] 预约表单、提交API
- [ ] 预约列表、管理

### 阶段4：管理功能（Week 4）
- [ ] 管理端权限检查
- [ ] 服务编辑、预约审核
- [ ] 测试、部署

---

## 关键决策

### 1. 为什么用"服务商品"？
- 统一数据模型
- 管理员统一编辑
- 易于扩展

### 2. 为什么两端一个小程序？
- 减少代码重复
- 统一用户体验
- 权限隔离在后端

### 3. 为什么用免费虚拧主机？
- 完全免费
- MySQL 50M+ 足够
- 小红书云存储免费CDN

---

## 部署信息

| 组件 | 配置 |
|------|------|
| 小程序前端 | 小红书小程序平台 |
| PHP API | 虚拟主机（ftp6307633@host105） |
| MySQL | 50M+（sfydb_6307633） |
| 文件存储 | 小红书云存储 |
| CDN | 小红书免费CDN |

---

**相关文档**: [数据模型](DATA-MODEL.md) | [API规范](API-SPECIFICATION.md)

**版本**: SIMPLE-2.0  
**分支**: dev  
**最后更新**: 2026-04-08
