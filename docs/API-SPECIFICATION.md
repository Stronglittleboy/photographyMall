# API 规范

## 基础信息

- **基础 URL**: `https://api.yourdomain.com/api`
- **请求格式**: JSON
- **响应格式**: JSON
- **认证**：JWT Token（Authorization: Bearer {token}）
- **字符集**: UTF-8

---

## 统一响应格式

所有接口返回同一格式（成功时 code=0）：

```json
{
  "code": 0,
  "message": "success",
  "data": { /* 实际数据 */ }
}
```

错误响应：
```json
{
  "code": 400,
  "message": "请求参数错误"
}
```

---

## 常见状态码

| 状态码 | 含义 |
|--------|------|
| 0 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权（需要登录） |
| 403 | 禁止访问（权限不足） |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

---

## 认证接口

### 1. 登录

**端点**: `POST /auth/login`

**描述**: 用户用手机号和密码登录

**请求参数**:
```json
{
  "mobile": "18600000001",
  "password": "user123"
}
```

**成功响应** (200):
```json
{
  "code": 0,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 3,
      "mobile": "18600000001",
      "nickname": "小李",
      "role": "user",
      "avatar_url": "https://storage.example.com/avatar.jpg"
    }
  }
}
```

**示例 curl**:
```bash
curl -X POST https://api.yourdomain.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "mobile": "18600000001",
    "password": "user123"
  }'
```

---

### 2. 获取用户信息

**端点**: `GET /auth/profile`

**描述**: 获取当前登录用户信息

**认证**: 必需（Bearer Token）

**成功响应** (200):
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 3,
    "mobile": "18600000001",
    "nickname": "小李",
    "role": "user",
    "avatar_url": "https://storage.example.com/avatar.jpg",
    "is_active": true
  }
}
```

**示例 curl**:
```bash
curl -X GET https://api.yourdomain.com/api/auth/profile \
  -H "Authorization: Bearer {token}"
```

---

## 服务接口（用户端）

### 3. 获取分类列表

**端点**: `GET /categories`

**描述**: 获取所有服务分类

**认证**: 无

**查询参数**:
- `is_active` (可选): `true` 只返回启用的分类

**成功响应** (200):
```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "艺术写真",
      "icon_url": "https://storage.example.com/icon-art.png",
      "sort_order": 1
    },
    {
      "id": 2,
      "name": "证件照",
      "icon_url": "https://storage.example.com/icon-id.png",
      "sort_order": 2
    }
  ]
}
```

**示例 curl**:
```bash
curl -X GET "https://api.yourdomain.com/api/categories?is_active=true"
```

---

### 4. 获取服务列表

**端点**: `GET /services`

**描述**: 获取在线服务列表，支持分类筛选和分页

**认证**: 无

**查询参数**:
- `category_id` (可选): 按分类筛选
- `page` (可选, 默认1): 页码
- `limit` (可选, 默认10): 每页数量
- `keyword` (可选): 按名称搜索

**成功响应** (200):
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 15,
    "page": 1,
    "limit": 10,
    "services": [
      {
        "id": 1,
        "category_id": 1,
        "category_name": "艺术写真",
        "name": "艺术写真套系",
        "description": "专业摄影棚拍摄，包含50张精选照片",
        "price": 299.00,
        "images": [
          "https://storage.example.com/photo1.jpg",
          "https://storage.example.com/photo2.jpg"
        ],
        "sort_order": 1
      }
    ]
  }
}
```

**示例 curl**:
```bash
curl -X GET "https://api.yourdomain.com/api/services?category_id=1&page=1&limit=10"
```

---

### 5. 获取服务详情

**端点**: `GET /services/:id`

**描述**: 获取单个服务的详细信息

**认证**: 无

**URL参数**:
- `id` (必需): 服务 ID

**成功响应** (200):
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 1,
    "category_id": 1,
    "category_name": "艺术写真",
    "name": "艺术写真套系",
    "description": "专业摄影棚拍摄，包含50张精选照片。\n\n包含内容：\n- 专业棚拍\n- 50张精选照片\n- 5张修图高清版\n- 电子相册",
    "price": 299.00,
    "images": [
      "https://storage.example.com/photo1.jpg",
      "https://storage.example.com/photo2.jpg",
      "https://storage.example.com/photo3.jpg"
    ]
  }
}
```

**示例 curl**:
```bash
curl -X GET "https://api.yourdomain.com/api/services/1"
```

---

## 预约接口（需登录）

### 6. 创建预约

**端点**: `POST /appointments`

**描述**: 用户创建新的预约

**认证**: 必需（Bearer Token）

**请求体**:
```json
{
  "service_id": 1,
  "appointment_date": "2026-04-15",
  "appointment_time": "10:00",
  "customer_name": "小李",
  "customer_phone": "18600000001",
  "notes": "希望天气好"
}
```

**成功响应** (201):
```json
{
  "code": 0,
  "message": "预约成功",
  "data": {
    "id": 1,
    "user_id": 3,
    "service_id": 1,
    "service_name": "艺术写真套系",
    "appointment_date": "2026-04-15",
    "appointment_time": "10:00",
    "customer_name": "小李",
    "customer_phone": "18600000001",
    "notes": "希望天气好",
    "status": "pending",
    "created_at": "2026-04-08T10:30:00Z"
  }
}
```

**示例 curl**:
```bash
curl -X POST https://api.yourdomain.com/api/appointments \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "service_id": 1,
    "appointment_date": "2026-04-15",
    "appointment_time": "10:00",
    "customer_name": "小李",
    "customer_phone": "18600000001",
    "notes": "希望天气好"
  }'
```

---

### 7. 获取我的预约列表

**端点**: `GET /appointments`

**描述**: 获取当前用户的所有预约

**认证**: 必需（Bearer Token）

**查询参数**:
- `status` (可选): 筛选状态 (pending/confirmed/completed/cancelled)
- `page` (可选, 默认1): 页码
- `limit` (可选, 默认10): 每页数量

**成功响应** (200):
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 5,
    "page": 1,
    "limit": 10,
    "appointments": [
      {
        "id": 1,
        "service_id": 1,
        "service_name": "艺术写真套系",
        "appointment_date": "2026-04-15",
        "appointment_time": "10:00",
        "customer_name": "小李",
        "status": "pending",
        "created_at": "2026-04-08T10:30:00Z"
      }
    ]
  }
}
```

**示例 curl**:
```bash
curl -X GET "https://api.yourdomain.com/api/appointments?status=pending" \
  -H "Authorization: Bearer {token}"
```

---

### 8. 取消预约

**端点**: `PUT /appointments/:id/cancel`

**描述**: 用户取消自己的预约

**认证**: 必需（Bearer Token）

**URL参数**:
- `id` (必需): 预约 ID

**请求体** (可选):
```json
{
  "reason": "有其他安排"
}
```

**成功响应** (200):
```json
{
  "code": 0,
  "message": "预约已取消",
  "data": {
    "id": 1,
    "status": "cancelled",
    "updated_at": "2026-04-08T11:00:00Z"
  }
}
```

**示例 curl**:
```bash
curl -X PUT https://api.yourdomain.com/api/appointments/1/cancel \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "有其他安排"
  }'
```

---

## 管理接口（需admin权限）

### 9. 创建服务

**端点**: `POST /admin/services`

**描述**: 管理员创建新服务

**认证**: 必需 + Admin 权限

**请求体**:
```json
{
  "category_id": 1,
  "name": "全日婚纱写真",
  "description": "全天跟拍，包含200张精选照片",
  "price": 2999.00,
  "images": [
    "https://storage.example.com/wedding1.jpg",
    "https://storage.example.com/wedding2.jpg"
  ]
}
```

**成功响应** (201):
```json
{
  "code": 0,
  "message": "服务创建成功",
  "data": {
    "id": 4,
    "category_id": 1,
    "name": "全日婚纱写真",
    "description": "全天跟拍，包含200张精选照片",
    "price": 2999.00,
    "images": ["https://storage.example.com/wedding1.jpg"],
    "status": "online",
    "sort_order": 0,
    "created_at": "2026-04-08T10:30:00Z"
  }
}
```

**示例 curl**:
```bash
curl -X POST https://api.yourdomain.com/api/admin/services \
  -H "Authorization: Bearer {admin-token}" \
  -H "Content-Type: application/json" \
  -d '{
    "category_id": 1,
    "name": "全日婚纱写真",
    "description": "全天跟拍，包含200张精选照片",
    "price": 2999.00,
    "images": ["https://storage.example.com/wedding1.jpg"]
  }'
```

---

### 10. 编辑服务

**端点**: `PUT /admin/services/:id`

**描述**: 管理员编辑服务信息

**认证**: 必需 + Admin 权限

**URL参数**:
- `id` (必需): 服务 ID

**请求体** (可选字段):
```json
{
  "name": "艺术写真套系（升级版）",
  "price": 399.00,
  "status": "online",
  "sort_order": 2
}
```

**成功响应** (200):
```json
{
  "code": 0,
  "message": "服务更新成功",
  "data": {
    "id": 1,
    "name": "艺术写真套系（升级版）",
    "price": 399.00,
    "status": "online",
    "sort_order": 2,
    "updated_at": "2026-04-08T11:00:00Z"
  }
}
```

**示例 curl**:
```bash
curl -X PUT https://api.yourdomain.com/api/admin/services/1 \
  -H "Authorization: Bearer {admin-token}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "艺术写真套系（升级版）",
    "price": 399.00
  }'
```

---

### 11. 删除服务

**端点**: `DELETE /admin/services/:id`

**描述**: 管理员删除服务

**认证**: 必需 + Admin 权限

**URL参数**:
- `id` (必需): 服务 ID

**成功响应** (200):
```json
{
  "code": 0,
  "message": "服务已删除"
}
```

**示例 curl**:
```bash
curl -X DELETE https://api.yourdomain.com/api/admin/services/1 \
  -H "Authorization: Bearer {admin-token}"
```

---

### 12. 获取所有预约（管理员）

**端点**: `GET /admin/appointments`

**描述**: 管理员查看所有用户的预约

**认证**: 必需 + Admin 权限

**查询参数**:
- `status` (可选): 筛选状态
- `appointment_date` (可选): 按日期筛选
- `page` (可选, 默认1): 页码
- `limit` (可选, 默认20): 每页数量

**成功响应** (200):
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 25,
    "page": 1,
    "limit": 20,
    "appointments": [
      {
        "id": 1,
        "user_id": 3,
        "user_nickname": "小李",
        "service_id": 1,
        "service_name": "艺术写真套系",
        "appointment_date": "2026-04-15",
        "appointment_time": "10:00",
        "customer_name": "小李",
        "customer_phone": "18600000001",
        "status": "pending",
        "notes": "希望天气好",
        "created_at": "2026-04-08T10:30:00Z"
      }
    ]
  }
}
```

**示例 curl**:
```bash
curl -X GET "https://api.yourdomain.com/api/admin/appointments?appointment_date=2026-04-15" \
  -H "Authorization: Bearer {admin-token}"
```

---

### 13. 审核预约

**端点**: `PUT /admin/appointments/:id`

**描述**: 管理员审核（确认或拒绝）预约

**认证**: 必需 + Admin 权限

**URL参数**:
- `id` (必需): 预约 ID

**请求体**:
```json
{
  "status": "confirmed",
  "admin_notes": "已确认，请按时到达"
}
```

**成功响应** (200):
```json
{
  "code": 0,
  "message": "预约已更新",
  "data": {
    "id": 1,
    "status": "confirmed",
    "admin_notes": "已确认，请按时到达",
    "updated_at": "2026-04-08T11:00:00Z"
  }
}
```

**示例 curl**:
```bash
curl -X PUT https://api.yourdomain.com/api/admin/appointments/1 \
  -H "Authorization: Bearer {admin-token}" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "confirmed",
    "admin_notes": "已确认，请按时到达"
  }'
```

---

## 错误示例

### 未授权
```json
{
  "code": 401,
  "message": "请登录后继续"
}
```

### 权限不足（非Admin）
```json
{
  "code": 403,
  "message": "您没有权限执行此操作"
}
```

### 资源不存在
```json
{
  "code": 404,
  "message": "服务不存在"
}
```

---

## 速率限制

- 普通用户：100 请求/小时
- 管理员：500 请求/小时

响应头包含：
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1649999999
```

---

**版本**: SIMPLE-2.0  
**分支**: dev  
**最后更新**: 2026-04-08  
**相关文档**: [核心架构](ARCHITECTURE-SIMPLE.md) | [数据模型](DATA-MODEL.md)
