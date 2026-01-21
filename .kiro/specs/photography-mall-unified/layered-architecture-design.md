# 蔓莎公主摄影小程序分层架构设计方案

## 设计理念

采用原子化分层架构思想，但使用语义化的目录命名，让代码结构更加直观和易于理解。每一层都有明确的职责边界，遵循单向依赖原则。

## 后端 (Backend) 分层架构设计

### 目录结构设计

```
backend/src/main/java/com/mansha/photography/
├── web/                    # 入口层 - Web交互入口
│   ├── controller/         # REST API控制器
│   ├── config/            # Web配置 (CORS, Security等)
│   ├── interceptor/       # 拦截器
│   └── filter/            # 过滤器
├── application/           # 应用层 - 业务流程编排
│   ├── service/           # 应用服务接口
│   ├── dto/              # 数据传输对象
│   ├── command/          # 命令对象
│   └── query/            # 查询对象
├── domain/               # 领域层 - 核心业务逻辑
│   ├── service/          # 领域服务
│   ├── model/            # 领域模型/实体
│   ├── repository/       # 仓储接口
│   └── event/            # 领域事件
├── infrastructure/       # 基础设施层 - 技术实现
│   ├── persistence/      # 数据持久化
│   │   ├── mapper/       # MyBatis Mapper
│   │   ├── entity/       # 数据库实体
│   │   └── repository/   # 仓储实现
│   ├── external/         # 外部服务集成
│   ├── cache/           # 缓存实现
│   └── util/            # 工具类
└── shared/              # 共享组件
    ├── constant/        # 常量定义
    ├── exception/       # 异常定义
    ├── util/           # 通用工具
    └── aspect/         # AOP切面
```

### 层级职责定义

**Web层 (入口层)**
- 处理HTTP请求和响应
- 参数验证和格式转换
- 路由分发和权限控制
- 全局异常处理

**Application层 (应用层)**
- 业务流程编排和协调
- 事务管理和数据转换
- 外部接口适配
- 应用服务实现

**Domain层 (领域层)**
- 核心业务逻辑实现
- 领域模型和业务规则
- 领域服务和实体操作
- 业务不变性保证

**Infrastructure层 (基础设施层)**
- 数据持久化实现
- 外部服务调用
- 技术组件封装
- 基础功能支持

## 前端管理后台 (Admin) 分层架构设计

### 目录结构设计

```
admin/src/
├── pages/                # 页面层 - 完整业务页面
│   ├── dashboard/        # 仪表板页面
│   ├── shop/            # 店铺管理页面
│   ├── service/         # 服务管理页面
│   ├── order/           # 订单管理页面
│   ├── appointment/     # 预约管理页面
│   └── auth/            # 认证相关页面
├── layouts/             # 布局层 - 页面布局模板
│   ├── default/         # 默认布局
│   ├── auth/           # 认证布局
│   └── components/     # 布局组件
├── components/          # 组件层 - 业务组件
│   ├── shop/           # 店铺相关组件
│   ├── service/        # 服务相关组件
│   ├── order/          # 订单相关组件
│   ├── appointment/    # 预约相关组件
│   └── common/         # 通用业务组件
├── widgets/            # 部件层 - 功能部件
│   ├── forms/          # 表单部件
│   ├── tables/         # 表格部件
│   ├── charts/         # 图表部件
│   └── modals/         # 弹窗部件
├── elements/           # 元素层 - 基础UI元素
│   ├── buttons/        # 按钮元素
│   ├── inputs/         # 输入元素
│   ├── icons/          # 图标元素
│   └── typography/     # 文字元素
├── services/           # 服务层 - API和业务服务
│   ├── api/           # API接口
│   ├── auth/          # 认证服务
│   └── utils/         # 服务工具
├── stores/            # 状态层 - 状态管理
│   ├── modules/       # 状态模块
│   └── types/         # 类型定义
├── router/            # 路由层 - 路由配置
├── styles/            # 样式层 - 样式系统
│   ├── base/          # 基础样式
│   ├── components/    # 组件样式
│   ├── themes/        # 主题样式
│   └── utils/         # 样式工具
└── assets/            # 资源层 - 静态资源
    ├── images/        # 图片资源
    ├── fonts/         # 字体资源
    └── icons/         # 图标资源
```

## 小红书小程序 (MiniProgram) 分层架构设计

### 目录结构设计

```
photographyMall/
├── pages/              # 页面层 - 小程序页面
│   ├── index/          # 首页
│   ├── services/       # 服务页面
│   ├── booking/        # 预约页面
│   ├── orders/         # 订单页面
│   ├── profile/        # 个人中心
│   └── auth/           # 认证页面
├── components/         # 组件层 - 自定义组件
│   ├── shop/          # 店铺组件
│   ├── service/       # 服务组件
│   ├── booking/       # 预约组件
│   └── common/        # 通用组件
├── widgets/           # 部件层 - 功能部件
│   ├── carousel/      # 轮播部件
│   ├── card/          # 卡片部件
│   ├── form/          # 表单部件
│   └── list/          # 列表部件
├── elements/          # 元素层 - 基础元素
│   ├── button/        # 按钮元素
│   ├── input/         # 输入元素
│   ├── image/         # 图片元素
│   └── text/          # 文本元素
├── services/          # 服务层 - 业务服务
│   ├── api/          # API服务
│   ├── auth/         # 认证服务
│   ├── storage/      # 存储服务
│   └── utils/        # 服务工具
├── stores/           # 状态层 - 状态管理
│   ├── modules/      # 状态模块
│   └── types/        # 类型定义
├── styles/           # 样式层 - 样式系统
│   ├── base/         # 基础样式
│   ├── components/   # 组件样式
│   ├── themes/       # 主题样式
│   └── mixins/       # 样式混入
├── utils/            # 工具层 - 通用工具
│   ├── request/      # 请求工具
│   ├── format/       # 格式化工具
│   ├── validate/     # 验证工具
│   └── helper/       # 辅助工具
└── assets/           # 资源层 - 静态资源
    ├── images/       # 图片资源
    ├── icons/        # 图标资源
    └── fonts/        # 字体资源
```

## 分层依赖关系

### 依赖方向 (自上而下)
```
Pages/Web → Layouts/Application → Components/Domain → Widgets/Infrastructure → Elements/Shared
```

### 依赖规则
1. **单向依赖**: 上层可以依赖下层，下层不能依赖上层
2. **同层隔离**: 同层组件之间不能直接依赖
3. **接口驱动**: 通过接口定义层间交互
4. **职责单一**: 每层只负责自己的职责范围

## 迁移策略

### 后端迁移步骤
1. **创建新目录结构**: 按照设计创建新的包结构
2. **迁移Controller**: `controller/` → `web/controller/`
3. **迁移Service**: `service/` → `application/service/` 和 `domain/service/`
4. **迁移Entity**: `entity/` → `infrastructure/persistence/entity/`
5. **迁移Mapper**: `mapper/` → `infrastructure/persistence/mapper/`
6. **更新导入引用**: 批量更新所有import语句
7. **验证编译**: 确保重构后代码正常编译运行

### 前端迁移步骤
1. **创建新目录结构**: 按照设计创建新的目录
2. **迁移页面组件**: `views/` → `pages/`
3. **拆分业务组件**: `components/` → `components/` + `widgets/` + `elements/`
4. **重组API服务**: `api/` → `services/api/`
5. **更新路由配置**: 更新所有组件引用路径
6. **验证功能**: 确保重构后功能正常

### 小程序迁移步骤
1. **创建新目录结构**: 按照设计创建新的目录
2. **保持页面结构**: 小程序页面结构相对固定
3. **重组组件层次**: 按照原子化思想重新组织组件
4. **迁移工具函数**: `utils/` → `services/` + `utils/`
5. **重组样式系统**: `styles/` → 分层样式结构
6. **验证小程序**: 确保重构后小程序正常运行

## 预期收益

### 代码质量提升
- **可维护性**: 清晰的层次结构，易于定位和修改
- **可测试性**: 每层职责单一，便于单元测试
- **可扩展性**: 新功能可以按层次有序添加

### 团队协作优化
- **并行开发**: 不同层次可以并行开发
- **代码冲突**: 减少因结构混乱导致的冲突
- **知识传递**: 新成员更容易理解代码结构

### 架构演进支持
- **微服务拆分**: 为未来微服务化做好准备
- **技术升级**: 分层隔离便于技术栈升级
- **业务扩展**: 支持复杂业务场景的扩展

---

**设计完成时间**: 2025年1月4日  
**设计人员**: Kiro  
**版本**: v1.0.0  
**状态**: 🔄 待确认