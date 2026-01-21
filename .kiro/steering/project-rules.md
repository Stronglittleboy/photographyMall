---
inclusion: always
---

# 蔓莎公主摄影小程序项目规则

## 中文开发规范

### 代码注释规范
- **所有Java类、方法、字段必须使用中文注释**
- 类注释格式：`/** 类功能描述 @author Kiro @since 日期 */`
- 方法注释格式：`/** 方法功能描述 @param 参数说明 @return 返回值说明 */`
- 字段注释格式：`/** 字段说明 */`
- 复杂业务逻辑必须添加中文行内注释

### 日志记录规范
- **所有日志消息必须使用中文**
- 错误日志格式：`log.error("操作失败: {}", 错误信息, 异常对象);`
- 信息日志格式：`log.info("操作成功: {}", 操作描述);`
- 调试日志格式：`log.debug("调试信息: {}", 详细信息);`

### 异常消息规范
- **所有异常消息必须使用中文**
- 用户友好的错误提示，避免技术术语
- 示例：`throw new IllegalArgumentException("文件大小超过限制: " + maxSize);`

### API响应消息规范
- **所有API响应消息必须使用中文**
- 成功消息：`"操作成功"`, `"获取成功"`, `"保存成功"`
- 错误消息：`"参数错误"`, `"数据不存在"`, `"操作失败"`

## 开发环境规则

### WSL/Ubuntu环境配置
- **重要规则**: 所有构建和运行操作都必须在WSL/Ubuntu环境中执行
- WSL账号: `whh`
- 当前工作目录: `~/workProject/photographyMall`
- 后端项目路径: `~/workProject/photographyMall/backend`
- **环境**: Linux DESKTOP-MQ8QRL9 (WSL2 Ubuntu)

### 构建和部署流程
1. **开发环境**: 使用Ubuntu/WSL中的Maven命令启动后端服务
   - 工作目录: `cd backend` (相对路径)
   - 启动命令: `mvn spring-boot:run` 或 `java -jar target/photography-shop-1.0.0.jar`
   - 配置文件: `application.yml` (默认) 或 `application-dev.yml`
   - **重要**: 开发阶段在WSL Ubuntu环境中直接使用Maven启动
2. **生产部署**: 在WSL中执行 `./dev.sh` 选择生产环境部署
3. Docker配置: 使用 `docker compose` 命令（无需sudo，仅生产环境）
4. 前端开发: 使用 `npm run dev` 启动开发服务器（端口3000）
5. 后端服务: Java应用运行在端口8080

### 命令执行规范
- **Shell环境**: 使用bash shell (Ubuntu/WSL2)
- **路径格式**: Unix路径格式 `~/workProject/photographyMall`
- **命令分隔符**: 使用 `&&` 连接多个命令
- **文件权限**: 可能需要 `chmod +x` 给脚本执行权限

### 版本兼容性约束
- JDK版本: 17 (LTS版本)
- Maven版本: 3.9.x
- Spring Boot版本: 3.2.0
- MyBatis版本: 3.0.3 (Spring Boot Starter)
- **重要**: 使用MyBatis Plus 3.5.5以提供更强大的ORM功能和代码生成能力

## 技术栈规范

### 后端技术栈
- Spring Boot 3.2.0
- Spring Security 6.2.0
- MyBatis Plus 3.5.5 + PageHelper 2.1.0 (使用MyBatis Plus提供更强大的功能)
- MySQL 8.0
- JWT Token认证
- Maven 3.9.x构建工具
- 优秀工具类库: Hutool 5.8.22, Guava, Apache Commons, FastJSON2, MapStruct
- Spring AOP日志增强 (自动过滤图片二进制数据)

### 前端技术栈
- Vue 3 + Composition API
- Element Plus UI组件库
- Vite构建工具
- Axios HTTP客户端

### 数据库规范
- 使用MySQL 8.0
- 数据库名: `photography_shop`
- 默认用户: `root`
- 默认密码: `123456`

## 认证和授权规范

### JWT Token规范
- 使用JWT进行用户认证
- Token包含自动刷新机制
- Access Token有效期: 24小时
- Refresh Token有效期: 7天
- Token存储在localStorage中

### 管理员认证
- 管理员信息存储在数据库中
- 密码使用BCrypt加密
- 支持多管理员账户
- 默认管理员账户通过DataInitializer创建

## API接口规范

### 接口路径规范
- 后端API基础路径: `/api/v1`
- 管理员认证接口: `/api/v1/auth/admin`
- 前端管理页面: `/admin`

### 响应格式规范
```json
{
  "success": true,
  "data": {},
  "message": "操作成功",
  "timestamp": "2025-12-18T10:20:30"
}
```

## 安全配置规范

### Spring Security配置
- 禁用CSRF保护（前后端分离）
- 配置CORS允许跨域
- API接口无需认证（使用JWT自定义认证）
- 静态资源路径放开访问权限

### 路径访问权限
- `/api/v1/**` - 允许所有请求
- `/admin/**` - 允许静态资源访问
- `/static/**` - 允许静态资源访问
- `/uploads/**` - 允许文件上传访问

## 架构设计规范

### 原子化分层架构（Atomic Layered Architecture）

**架构理念**: 采用分层架构模式结合原子设计系统的思想，实现严格分层、原子化设计、职责分离的架构体系。

#### 🏗️ 架构特征
- **严格分层**: 每层只能向下调用，禁止跨层和反向依赖
- **原子化设计**: 最小功能单元，高内聚低耦合
- **职责分离**: 每层有明确的职责边界
- **依赖倒置**: 上层依赖下层的抽象接口

#### 📋 四层架构结构

```
L1 入口层 (Entry Layer)
├── 用户交互入口 - Controller层，处理HTTP请求
├── 路由分发 - RequestMapping路由配置
└── 全局异常处理 - GlobalExceptionHandler

L2 协调层 (Coordination Layer)  
├── 指挥官 (Commander) - 业务流程编排，复杂业务逻辑协调
├── 数据员 (Data Manager) - 数据流管理，缓存策略
├── 外交官 (External Interface) - 外部服务集成，第三方API调用
└── 原子API文档 - 接口规范定义

L3 分子层 (Molecular Layer)
├── 业务组件组装 - Service层，业务逻辑实现
├── 复合功能实现 - 多个原子功能的组合
└── 原子功能编排 - 原子层功能的协调调用

L4 原子层 (Atomic Layer)
├── 最小功能单元 - Mapper、Entity、Util等基础组件
├── 纯函数实现 - 无副作用的工具方法
└── 无依赖设计 - 独立可测试的原子功能
```

#### 🎯 设计原则
1. **单向依赖**: L1→L2→L3→L4，严禁反向调用
2. **同层隔离**: 同层组件间禁止直接调用
3. **接口驱动**: 通过接口定义层间交互
4. **原子完整**: 每个原子必须是完整的功能单元

#### 💡 实施策略
- **复杂业务系统**: 适用于多模块、多功能的复杂业务场景
- **高可维护性**: 便于代码维护、测试和扩展
- **团队协作**: 支持多人并行开发，减少代码冲突
- **微服务准备**: 为未来微服务拆分做好架构准备

## 文件结构规范

### 后端文件结构（原子化分层）
```
backend/
├── src/main/java/com/mansha/photography/
│   ├── L1-entry/           # 入口层
│   │   ├── controller/     # 控制器 - 用户交互入口
│   │   ├── config/         # 配置类 - 路由和异常处理
│   │   └── aspect/         # 切面 - 全局异常处理
│   ├── L2-coordination/    # 协调层
│   │   ├── commander/      # 指挥官 - 业务流程编排
│   │   ├── manager/        # 数据员 - 数据流管理
│   │   ├── external/       # 外交官 - 外部服务集成
│   │   └── dto/            # API文档 - 数据传输对象
│   ├── L3-molecular/       # 分子层
│   │   ├── service/        # 业务服务 - 业务组件组装
│   │   └── service/impl/   # 服务实现 - 复合功能实现
│   └── L4-atomic/          # 原子层
│       ├── entity/         # 实体类 - 数据原子
│       ├── mapper/         # 数据映射 - 数据访问原子
│       └── util/           # 工具类 - 功能原子
└── src/main/resources/
    ├── static/admin/       # 前端构建文件
    ├── mapper/             # MyBatis映射文件
    └── application.yml     # 配置文件
```

### 前端文件结构（原子化组件）
```
admin/
├── src/
│   ├── L1-pages/          # 页面层 - 完整页面组件
│   │   └── views/         # 页面视图
│   ├── L2-templates/      # 模板层 - 页面模板
│   │   └── layout/        # 布局组件
│   ├── L3-organisms/      # 组织层 - 复合组件
│   │   └── components/    # 业务组件
│   ├── L4-molecules/      # 分子层 - 功能组件
│   │   └── widgets/       # 小部件
│   ├── L5-atoms/          # 原子层 - 基础组件
│   │   ├── buttons/       # 按钮原子
│   │   ├── inputs/        # 输入原子
│   │   └── icons/         # 图标原子
│   ├── api/               # API接口层
│   ├── router/            # 路由配置
│   └── utils/             # 工具函数
└── dist/                  # 构建输出
```

### 架构优化目标
1. **现有代码重构**: 逐步将现有代码按照四层架构重新组织
2. **接口标准化**: 定义清晰的层间接口规范
3. **原子化拆分**: 将复杂功能拆分为可复用的原子单元
4. **依赖管理**: 建立严格的依赖关系，避免循环依赖
5. **测试覆盖**: 每个原子单元都要有对应的单元测试

## 开发调试规范

### 本地开发
- 前端开发服务器: `http://localhost:3000`
- 后端服务器: `http://localhost:8080`
- 数据库连接: `localhost:3306`

### 容器部署
- 使用docker-compose进行容器化部署
- MySQL容器端口: 3306
- 应用容器端口: 8080
- 前端通过Nginx代理访问

## 错误处理规范

### 常见错误处理
- 403 Forbidden: 检查Spring Security配置和路径权限
- 404 Not Found: 检查前端路由配置和静态资源路径
- 500 Internal Server Error: 检查数据库连接和业务逻辑

### 日志规范
- 使用SLF4J + Logback进行日志记录
- 开发环境日志级别: DEBUG
- 生产环境日志级别: INFO
- 日志文件路径: `logs/photography-shop.log`

## API测试规范

### Postman配置
- **工作空间**: "蔓莎公主摄影小程序API测试" (ID: 14f78ca8-a35f-4f3a-bc90-d1717353cd54)
- **测试集合**: "Photography API Test" (ID: 3dcfb747-4b9d-4e15-8057-82855946983d)
- **测试环境**: "本地开发环境" (ID: 272c2efe-2f7e-4612-90c4-0020960aaa07)
- **API Key**: 已配置在 ~/.kiro/settings/mcp.json
- **服务器**: https://mcp.postman.com/minimal

### API测试端点
- `GET /api/v1/shop/info` - 获取店铺信息
- `GET /api/v1/services/discounts` - 获取优惠信息
- `GET /api/v1/services/categories` - 获取服务分类
- `GET /api/v1/services/booking` - 获取预约服务
- `GET /actuator/health` - 健康检查

### 测试执行方式
1. **Postman Web界面**: https://app.postman.com
2. **本地测试脚本**: `.\test-apis-simple.ps1`
3. **集合文件导入**: `postman-collection.json` + `postman-environment.json`
4. **自动化Hook**: `.kiro/hooks/api-testing.kiro.hook`

### 测试验证标准
- 响应时间: < 2秒
- 成功率: 100%
- 响应格式: 符合项目API规范
- 数据完整性: 必填字段不为空