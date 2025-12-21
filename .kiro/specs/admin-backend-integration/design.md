# Admin前后端联调集成设计文档

## 概述

本设计文档描述了蔓莎公主摄影小程序管理后台与后端API的集成方案，包括开发环境配置、API接口对齐、错误处理机制和生产环境部署策略。

## 架构

### 系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                     开发环境                                  │
│                                                               │
│  ┌──────────────┐         ┌──────────────┐                  │
│  │  Admin前端   │  Proxy  │   后端API    │                  │
│  │  (Vue 3)     │ ──────> │ (Spring Boot)│                  │
│  │  Port: 3000  │         │  Port: 8080  │                  │
│  └──────────────┘         └──────────────┘                  │
│                                                               │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                     生产环境                                  │
│                                                               │
│  ┌──────────────────────────────────────────┐               │
│  │         Spring Boot Application          │               │
│  │                                           │               │
│  │  ┌────────────┐      ┌────────────┐     │               │
│  │  │  静态资源  │      │  REST API  │     │               │
│  │  │ /admin/*   │      │ /api/v1/*  │     │               │
│  │  └────────────┘      └────────────┘     │               │
│  │                                           │               │
│  └──────────────────────────────────────────┘               │
│                  Port: 8080                                   │
└─────────────────────────────────────────────────────────────┘
```

## 组件和接口

### 1. 前端API客户端配置

**文件**: `admin/src/api/request.js`

**关键配置**:
- baseURL: `/api/v1` - API基础路径
- timeout: 10000ms - 请求超时时间
- 请求拦截器: 自动添加Authorization头
- 响应拦截器: 统一处理响应和错误

**Token管理**:
- Access Token存储在localStorage
- Token过期自动刷新机制
- 刷新失败自动跳转登录页

### 2. Vite代理配置

**文件**: `admin/vite.config.js`

**代理规则**:
```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true,
    secure: false,
    ws: true
  }
}
```

### 3. 后端CORS配置

**文件**: `backend/src/main/java/com/mansha/photography/config/SecurityConfig.java`

**CORS策略**:
- 允许的来源: `http://localhost:3000`, `http://127.0.0.1:3000`
- 允许的方法: GET, POST, PUT, DELETE, OPTIONS
- 允许的头: Authorization, Content-Type等
- 允许携带凭证: true
- 预检请求缓存: 3600秒

### 4. API响应格式

**统一响应结构**:
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": "2025-12-19T16:41:55"
}
```

**错误响应结构**:
```json
{
  "success": false,
  "code": 400,
  "message": "参数验证失败",
  "data": null,
  "timestamp": "2025-12-19T16:41:55"
}
```

## 数据模型

### API接口映射表

| 前端API方法 | HTTP方法 | 后端路径 | 说明 |
|------------|---------|---------|------|
| getShopInfo() | GET | /api/v1/shop/info | 获取店铺信息 |
| updateShopInfo(data) | PUT | /api/v1/shop/info | 更新店铺信息 |
| uploadShopImage(data) | POST | /api/v1/shop/images | 添加轮播图 |
| deleteShopImage(imageUrl) | DELETE | /api/v1/shop/images | 删除轮播图 |
| updateNotice(notice) | PUT | /api/v1/shop/notice | 更新店铺公告 |
| adminLogin(credentials) | POST | /api/v1/auth/admin/login | 管理员登录 |
| refreshToken(token) | POST | /api/v1/auth/admin/refresh | 刷新Token |

### 店铺信息数据模型

```typescript
interface Shop {
  id: number
  name: string
  tags: string[]
  address: string
  guide: string
  parking: string
  latitude: number
  longitude: number
  notice: string
  businessHours: string
  images: string[]
  createdAt: string
  updatedAt: string
}
```

## 正确性属性

*属性是应该在系统所有有效执行中保持为真的特征或行为——本质上是关于系统应该做什么的正式陈述。属性作为人类可读规范和机器可验证正确性保证之间的桥梁。*

### 属性1: API代理转发正确性
*对于任何*前端发起的API请求，当请求路径以`/api`开头时，Vite代理应将请求正确转发到`http://localhost:8080`，并保持请求方法、头部和body不变
**验证需求: 1.1**

### 属性2: CORS响应头完整性
*对于任何*跨域API请求，后端响应应包含正确的CORS头部（Access-Control-Allow-Origin, Access-Control-Allow-Methods等），使浏览器允许前端访问响应数据
**验证需求: 1.2**

### 属性3: 响应格式一致性
*对于任何*后端API响应，响应体应符合统一的JSON格式，包含success、code、message、data和timestamp字段
**验证需求: 1.4, 2.4**

### 属性4: Token认证传递性
*对于任何*需要认证的API请求，前端应在请求头中包含`Authorization: Bearer {token}`，后端应正确验证Token并返回相应结果
**验证需求: 1.3**

### 属性5: 错误响应标准化
*对于任何*导致错误的API请求，后端应返回标准错误格式，前端应能正确解析并显示用户友好的错误消息
**验证需求: 2.4, 3.2**

### 属性6: 参数验证一致性
*对于任何*包含参数的API请求，前端发送的数据格式应与后端期望的格式完全匹配，验证失败时应返回明确的错误信息
**验证需求: 2.2, 5.1, 5.3**

### 属性7: 静态资源路径正确性
*对于任何*生产环境部署，前端构建的静态文件应位于`backend/src/main/resources/static/admin`目录，访问`/admin`路径应能正确加载应用
**验证需求: 4.1, 4.2**

### 属性8: Token刷新幂等性
*对于任何*Token过期场景，系统应能自动刷新Token，刷新过程中的并发请求应被正确排队处理，避免重复刷新
**验证需求: 3.3**

## 错误处理

### 前端错误处理策略

1. **网络错误** (ECONNABORTED, Network Error)
   - 显示: "网络错误，请检查网络连接"
   - 操作: 不自动重试，由用户手动重试

2. **401未授权**
   - 尝试刷新Token
   - 刷新成功: 重新发送原请求
   - 刷新失败: 清除认证信息，跳转登录页

3. **403禁止访问**
   - 显示: "没有权限访问"
   - 操作: 不重试

4. **404资源不存在**
   - 显示: "请求的资源不存在"
   - 操作: 不重试

5. **500服务器错误**
   - 显示: "服务器内部错误"
   - 操作: 不重试

### 后端错误处理

1. **参数验证错误** (ConstraintViolationException)
   - HTTP状态码: 400
   - 响应: `{ success: false, code: 400, message: "参数验证失败: {详细信息}" }`

2. **业务逻辑错误** (IllegalArgumentException)
   - HTTP状态码: 400
   - 响应: `{ success: false, code: 400, message: "{业务错误信息}" }`

3. **未授权访问** (AuthenticationException)
   - HTTP状态码: 401
   - 响应: `{ success: false, code: 401, message: "未授权访问" }`

4. **系统异常** (Exception)
   - HTTP状态码: 500
   - 响应: `{ success: false, code: 500, message: "系统内部错误" }`

## 测试策略

### 单元测试

**前端单元测试**:
- API客户端配置测试
- 请求/响应拦截器测试
- Token刷新逻辑测试
- 错误处理逻辑测试

**后端单元测试**:
- Controller层API接口测试
- 参数验证测试
- 错误处理测试
- CORS配置测试

### 集成测试

**前后端集成测试场景**:
1. 店铺信息获取和更新流程
2. 轮播图管理完整流程
3. 管理员登录和Token刷新流程
4. 错误场景处理验证
5. 并发请求处理验证

### 端到端测试

**E2E测试场景**:
1. 用户登录 → 查看店铺信息 → 更新店铺信息
2. 用户登录 → 管理轮播图 → 添加/删除图片
3. Token过期 → 自动刷新 → 继续操作
4. 网络异常 → 错误提示 → 重试成功

## 部署策略

### 开发环境

1. **启动MySQL数据库**: 在WSL环境中执行 `docker compose up -d mysql`
   - WSL账号: `hlw`
   - WSL密码: `hlw`
   - 项目路径: `/mnt/d/work/code/photographyMall/photographyMall`
   - MySQL容器端口: 3306
   - 数据库名: `photography_shop`
   - 用户名: `root`
   - 密码: `123456`
2. 启动后端服务: `mvn spring-boot:run` (端口8080)
3. 启动前端服务: `npm run dev` (端口3000)
4. 访问: `http://localhost:3000/admin`

### 生产环境

1. 构建前端: `npm run build` (输出到`backend/src/main/resources/static/admin`)
2. 构建后端: `mvn clean package`
3. 启动应用: `java -jar target/photography-shop-1.0.0.jar`
4. 访问: `http://localhost:8080/admin`

### 环境变量配置

**开发环境** (`application-dev.yml`):
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/photography_shop
```

**生产环境** (`application.yml`):
```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/photography_shop}
```

## 安全考虑

1. **CORS配置**: 生产环境应限制允许的来源
2. **Token安全**: 使用HttpOnly Cookie或安全的localStorage
3. **HTTPS**: 生产环境强制使用HTTPS
4. **XSS防护**: 前端输入验证和输出转义
5. **CSRF防护**: API使用Token认证，无需CSRF Token

## 性能优化

1. **API响应缓存**: 店铺信息等静态数据使用HTTP缓存
2. **请求合并**: 避免短时间内重复请求
3. **静态资源压缩**: Gzip压缩静态文件
4. **CDN加速**: 生产环境使用CDN分发静态资源
5. **懒加载**: 前端路由和组件按需加载