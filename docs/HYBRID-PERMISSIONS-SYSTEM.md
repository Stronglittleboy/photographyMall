# 混合权限控制系统设计

## 概述

混合权限系统支持平台内两类用户的差异化权限，确保不同用户只能访问各自授权的功能模块和数据。

## 权限体系

### 用户角色定义

#### 1. 普通用户 (ROLE_USER)

**权限范围**: 有限功能权限

```
用户功能权限
├── 账户管理
│   ├── 查看个人信息
│   ├── 编辑个人信息
│   ├── 修改密码
│   └── 登出
├── 服务浏览
│   ├── 查看店铺信息
│   ├── 查看服务分类
│   ├── 查看服务详情
│   └── 查看服务评价
├── 预约功能
│   ├── 创建预约
│   ├── 查看预约列表
│   ├── 取消预约 (待确认状态)
│   ├── 改期预约 (待确认状态)
│   └── 查看预约详情
├── 订单功能
│   ├── 查看订单列表
│   ├── 查看订单详情
│   ├── 支付订单 (待支付状态)
│   └── 申请退款 (特定时间内)
└── 个人设置
    ├── 修改通知偏好
    ├── 修改隐私设置
    └── 查看预约历史
```

#### 2. 管理员用户 (ROLE_ADMIN)

**权限范围**: 完全管理权限

```
管理功能权限
├── 店铺管理
│   ├── 编辑店铺信息
│   ├── 管理轮播图
│   ├── 设置营业时间
│   ├── 查看店铺统计
│   └── 管理店铺配置
├── 服务管理
│   ├── 创建服务分类
│   ├── 编辑服务分类
│   ├── 删除服务分类
│   ├── 创建服务项目
│   ├── 编辑服务项目
│   ├── 删除服务项目
│   ├── 上传服务图片
│   └── 管理价格与描述
├── 预约管理
│   ├── 查看所有预约
│   ├── 审核预约
│   ├── 拒绝预约
│   ├── 分配预约
│   ├── 标记完成
│   ├── 设置预约提醒
│   └── 导出预约报表
├── 订单管理
│   ├── 查看所有订单
│   ├── 处理订单
│   ├── 确认付款
│   ├── 处理退款
│   ├── 导出订单报表
│   └── 订单分析
├── 用户管理
│   ├── 查看用户列表
│   ├── 查看用户详情
│   ├── 禁用/启用用户
│   ├── 查看用户预约历史
│   └── 查看用户订单历史
├── 系统配置
│   ├── 管理管理员账号
│   ├── 设置系统参数
│   ├── 管理公告
│   └── 查看系统日志
└── 数据分析
    ├── 查看营收统计
    ├── 查看预约统计
    ├── 查看用户分析
    └── 导出数据报表
```

### 权限粒度

```
资源级权限
├── 对象级权限 (Object-level)
│   ├── 用户只能查看自己的预约
│   ├── 用户只能修改自己的订单
│   └── 按用户ID过滤
├── 字段级权限 (Field-level)
│   ├── 敏感字段隐藏 (支付流水号)
│   ├── 条件字段显示 (管理员手机号)
│   └── 按角色显示不同字段
└── 操作级权限 (Operation-level)
    ├── CREATE - 创建权限
    ├── READ - 查看权限
    ├── UPDATE - 编辑权限
    └── DELETE - 删除权限
```

## 技术实现

### JWT Token和权限标记

```javascript
// JWT Payload结构
{
  "sub": "user_id_123",           // 用户ID
  "email": "user@example.com",
  "roles": ["ROLE_USER"],         // 角色列表
  "permissions": [                // 权限列表
    "appointments:read",
    "appointments:create",
    "orders:read",
    "profile:edit"
  ],
  "iat": 1712575200,
  "exp": 1712661600,              // 12小时过期
  "iss": "photography-mall"
}
```

### 权限检查流程

```
┌─────────────┐
│ 请求到达    │
└─────┬───────┘
      │
      ▼
┌──────────────────┐
│ 提取JWT Token    │
│ 验证签名         │
└─────┬────────────┘
      │
      ▼
┌──────────────────┐
│ 检查Token有效期  │
└─────┬────────────┘
      │
      ▼
┌──────────────────┐
│ 提取用户角色     │
└─────┬────────────┘
      │
      ▼
┌──────────────────┐
│ 匹配路由权限     │
│ 要求            │
└─────┬────────────┘
      │
      ├─ 不匹配 → 返回403 Forbidden
      │
      ▼
┌──────────────────┐
│ 提取资源所有者   │
│ (对象级权限)     │
└─────┬────────────┘
      │
      ├─ 不符合 → 返回403 Forbidden
      │
      ▼
┌──────────────────┐
│ 请求被允许       │
│ 继续处理         │
└──────────────────┘
```

### 权限中间件实现

```php
// Laravel/PHP 权限检查中间件伪代码
class CheckPermission
{
    public function handle($request, $next, ...$permissions)
    {
        $user = auth()->user();
        
        // 1. 检查用户是否认证
        if (!$user) {
            return response('Unauthorized', 401);
        }
        
        // 2. 检查角色权限
        if (!$this->hasPermission($user, $permissions)) {
            return response('Forbidden', 403);
        }
        
        // 3. 检查对象级权限
        if ($resourceId = $request->route('id')) {
            if (!$this->hasResourceAccess($user, $resourceId)) {
                return response('Forbidden', 403);
            }
        }
        
        return $next($request);
    }
    
    private function hasPermission($user, $required)
    {
        return $user->hasAnyPermission($required);
    }
    
    private function hasResourceAccess($user, $resourceId)
    {
        // 根据资源类型检查所有权
        // 例如: 预约只能由创建者或管理员访问
    }
}
```

## 权限存储

### 权限表结构

```sql
-- 角色表
CREATE TABLE roles (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) UNIQUE,           -- ROLE_USER, ROLE_ADMIN
    display_name VARCHAR(100),         -- 显示名称
    description TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- 权限表
CREATE TABLE permissions (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) UNIQUE,          -- appointments:read
    display_name VARCHAR(100),
    description TEXT,
    module VARCHAR(50),                -- 模块: appointments, orders, shop
    action VARCHAR(50),                -- 动作: read, create, update, delete
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- 角色权限关联表
CREATE TABLE role_permissions (
    role_id BIGINT,
    permission_id BIGINT,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

-- 用户角色关联表
CREATE TABLE user_roles (
    user_id BIGINT,
    role_id BIGINT,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);
```

### 权限初始化

```sql
-- 初始化默认权限
INSERT INTO roles (name, display_name) VALUES 
('ROLE_USER', 'User'),
('ROLE_ADMIN', 'Administrator');

INSERT INTO permissions (name, module, action) VALUES
-- 用户权限
('appointments:read', 'appointments', 'read'),
('appointments:create', 'appointments', 'create'),
('orders:read', 'orders', 'read'),
('profile:edit', 'profile', 'edit'),
-- 管理员权限
('appointments:manage', 'appointments', 'manage'),
('orders:manage', 'orders', 'manage'),
('shop:manage', 'shop', 'manage'),
('services:manage', 'services', 'manage'),
('users:manage', 'users', 'manage'),
('system:admin', 'system', 'admin');
```

## 权限检查场景

### 场景1: 预约操作权限

```
┌──────────────────────────────────────┐
│ 用户操作: 创建预约                   │
└──────────────────┬───────────────────┘
                   │
                   ▼
    检查: appointments:create ✓
                   │
                   ▼
    预约创建成功，自动关联用户ID

┌──────────────────────────────────────┐
│ 用户操作: 查看预约详情               │
└──────────────────┬───────────────────┘
                   │
                   ▼
    检查: appointments:read ✓
                   │
                   ▼
    检查: 预约属于当前用户 ✓
                   │
                   ▼
    返回预约详情

┌──────────────────────────────────────┐
│ 管理员操作: 审核预约                 │
└──────────────────┬───────────────────┘
                   │
                   ▼
    检查: appointments:manage ✓
                   │
                   ▼
    返回所有预约列表
```

### 场景2: 店铺管理权限

```
┌──────────────────────────────────────┐
│ 普通用户: 查看店铺信息               │
└──────────────────┬───────────────────┘
                   │
                   ▼
    检查: shop:read ✓
                   │
                   ▼
    返回公开信息

┌──────────────────────────────────────┐
│ 管理员: 编辑店铺信息                 │
└──────────────────┬───────────────────┘
                   │
                   ▼
    检查: shop:manage ✓
                   │
                   ▼
    允许编辑所有字段
    - 名称、描述
    - 营业时间
    - 联系方式
```

### 场景3: 字段级权限

```
预约详情数据:
{
  "id": "apt_123",
  "user": {
    "id": "user_456",
    "name": "张三",
    "phone": "138****5678"  -- 格式化显示
  },
  "service": {...},
  "status": "confirmed",
  "notes": "用户备注"
}

对于普通用户 (是预约创建者):
  返回完整信息，phone显示格式化

对于普通用户 (非预约创建者):
  返回403 Forbidden

对于管理员:
  返回完整信息，phone显示原始号码
  + 管理员备注字段
```

## 权限更新流程

### 权限变更场景

1. **新用户注册**:
   ```
   创建用户 → 分配 ROLE_USER → 获得用户基础权限
   ```

2. **晋升为管理员**:
   ```
   管理员操作 → 为用户添加 ROLE_ADMIN → 刷新用户权限缓存
   ```

3. **权限新增/修改**:
   ```
   系统管理 → 更新 permissions 表 → 清空权限缓存 → 用户重新登录生效
   ```

## 权限缓存策略

### 缓存层次

```
用户权限缓存
├── 一级缓存: Redis (5分钟过期)
│   Key: "user_permissions:{user_id}"
│   Value: 用户的权限列表
├── 二级缓存: JWT Token (12小时)
│   在Token中存储权限列表
└── 数据库查询
    当缓存失效时查询数据库
```

### 缓存失效处理

```
场景1: 权限被修改
  ↓
删除Redis缓存
  ↓ (用户发起请求)
从数据库重新加载
  ↓
生成新Token
  ↓
用户后续请求使用新Token

场景2: 用户主动登出
  ↓
删除Redis缓存
  ↓
使Token失效
  ↓
用户需要重新登录

场景3: Token过期
  ↓
自动删除缓存
  ↓
用户使用refresh_token刷新
  ↓
获得新Token和新权限缓存
```

## 审计与日志

### 权限操作审计

```sql
CREATE TABLE permission_audit_logs (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,                    -- 操作者
    target_user_id BIGINT,             -- 目标用户
    action VARCHAR(50),                -- grant, revoke, modify
    resource_type VARCHAR(50),
    resource_id BIGINT,
    old_permission TEXT,               -- JSON
    new_permission TEXT,               -- JSON
    reason TEXT,                       -- 操作原因
    created_at TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_target (target_user_id),
    INDEX idx_created (created_at)
);
```

### 权限访问日志

```sql
CREATE TABLE permission_access_logs (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,
    endpoint VARCHAR(200),
    method VARCHAR(10),
    required_permission VARCHAR(100),
    result VARCHAR(20),                -- allowed, denied
    reason VARCHAR(200),               -- 拒绝原因
    created_at TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_result (result)
);
```

## 安全考虑

### 权限验证最佳实践

1. **最小权限原则**:
   - 每个用户只分配必要的权限
   - 定期审计用户权限

2. **防止权限提升攻击**:
   - 服务端验证，不信任客户端权限信息
   - Token验证签名

3. **防止权限遗漏**:
   - 所有API端点都需要权限检查
   - 默认deny策略

4. **权限冲突处理**:
   - 多角色场景采用并集(OR)
   - 记录权限冲突

## 前端权限管理

### 小红书小程序中的权限检查

```javascript
// 小红书小程序权限管理 (getApp中引入)
const app = getApp();

// 权限检查模块
export const PermissionManager = {
  // 从本地存储或Token中获取权限
  getPermissions() {
    const userInfo = wx.getStorageSync('userInfo') || {};
    return userInfo.permissions || [];
  },
  
  getRoles() {
    const userInfo = wx.getStorageSync('userInfo') || {};
    return userInfo.roles || [];
  },
  
  // 检查单个权限
  hasPermission(permission) {
    return this.getPermissions().includes(permission);
  },
  
  // 检查单个角色
  hasRole(role) {
    return this.getRoles().includes(role);
  },
  
  // 检查任意一个权限
  hasAnyPermission(permissions) {
    return permissions.some(p => this.hasPermission(p));
  },
  
  // 检查所有权限
  hasAllPermissions(permissions) {
    return permissions.every(p => this.hasPermission(p));
  },
  
  // 是否是管理员
  isAdmin() {
    return this.hasRole('ROLE_ADMIN');
  }
};

// 在页面中使用
Page({
  onLoad() {
    const { PermissionManager } = getApp();
    
    if (PermissionManager.isAdmin()) {
      // 显示管理员功能
      this.setData({
        showAdminOptions: true
      });
    } else {
      // 显示普通用户功能
      this.setData({
        showAdminOptions: false
      });
    }
  }
});
```

### 条件渲染（WXML中）

```html
<!-- 普通用户可见 -->
<view wx:if="{{!isAdmin}}">
  <button bindtap="handleBooking">我要预约</button>
</view>

<!-- 管理员可见 -->
<view wx:if="{{isAdmin}}">
  <button bindtap="handleApproval">审核预约</button>
  <button bindtap="handleManagement">店铺管理</button>
</view>
```

### 权限检查Hook（自定义组件）

```javascript
// custom-components/permission-gate.js
Component({
  properties: {
    permission: String,  // 所需权限
    role: String        // 或 所需角色
  },
  
  methods: {
    checkPermission() {
      const { PermissionManager } = getApp();
      const { permission, role } = this.data;
      
      if (permission) {
        return PermissionManager.hasPermission(permission);
      }
      if (role) {
        return PermissionManager.hasRole(role);
      }
      return true;
    }
  },
  
  lifetimes: {
    attached() {
      this.setData({
        hasAccess: this.checkPermission()
      });
    }
  }
});
```

使用方式：
```html
<!-- pages/appointments.wxml -->
<permission-gate role="ROLE_ADMIN">
  <!-- 只有管理员可见此内容 -->
  <view>管理员审核区域</view>
</permission-gate>
```

## 实现清单

- [ ] 角色权限表设计
- [ ] 权限中间件开发
- [ ] JWT权限字段集成
- [ ] 权限检查函数库
- [ ] 权限缓存系统
- [ ] 前端权限Hook
- [ ] 权限审计日志
- [ ] 权限管理后台
- [ ] 权限文档
- [ ] 权限测试用例

---

**版本**: 1.0
**最后更新**: 2026年4月8日
**状态**: 设计阶段
