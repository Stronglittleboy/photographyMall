# 蔓莎公主摄影小程序项目规则

## 开发环境规则

### WSL/Ubuntu环境配置
- **重要规则**: 所有构建和运行操作都必须在WSL/Ubuntu环境中执行
- **默认执行环境**: Ubuntu系统，所有命令默认在Ubuntu环境中执行
- WSL账号: `whh`
- 当前工作目录: `~/workProject/photographyMall`
- 后端项目路径: `~/workProject/photographyMall/backend`
- **环境**: Linux DESKTOP-MQ8QRL9 (WSL2 Ubuntu)

### 构建和部署流程
1. **开发环境**: 使用本地Maven命令启动后端服务
   - 启动命令: `mvn spring-boot:run` 或 `java -jar target/photography-shop-1.0.0.jar`
   - 配置文件: `application.yml`
   - **重要**: 开发阶段不使用WSL Docker启动后端服务
2. **生产部署**: 在WSL中执行 `./dev.sh` 选择生产环境部署
3. Docker配置: 使用 `docker compose` 命令（无需sudo，仅生产环境）
4. 前端开发: 使用 `npm run dev` 启动开发服务器（端口3000）
5. 后端服务: Java应用运行在端口8080

### 版本兼容性约束
- **当前实际版本**: JDK 11 + Spring Boot 2.7.18 + MyBatis Plus 3.5.5
- **目标升级版本**: JDK 17 + Spring Boot 3.2.0 + MyBatis Plus 3.5.5
- Maven版本: 3.9.x
- **重要**: 当前使用MyBatis Plus 3.5.5提供强大的ORM功能和代码生成能力

## 技术栈规范

### 后端技术栈（当前实际配置）
- Spring Boot 2.7.18 (目标升级到3.2.0)
- Spring Security (已配置)
- MyBatis Plus 3.5.5 + Flyway数据库迁移
- MySQL 8.0
- JWT Token认证 (已实现)
- Maven 3.9.x构建工具
- 优秀工具类库: Hutool 5.8.22, Guava 32.1.3, Apache Commons, FastJSON2 2.0.43, MapStruct 1.5.5
- Spring AOP日志增强 (已实现ApiLoggingAspect)
- Caffeine本地缓存 (已配置)

### 前端技术栈（当前实际配置）
- Vue 3.3.4 + Composition API
- Element Plus 2.3.8 UI组件库
- Vite 4.4.5构建工具
- Axios 1.4.0 HTTP客户端
- Pinia 2.1.6状态管理
- SASS 1.64.1样式预处理

### 数据库规范
- 使用MySQL 8.0
- 数据库名: `photography_shop`
- 默认用户: `root`
- 默认密码: `123456`
- 字符集: utf8mb4
- 排序规则: utf8mb4_unicode_ci

## 认证和授权规范

### JWT Token规范
- 使用JWT进行用户认证 (已实现JwtUtil)
- Token包含自动刷新机制
- Access Token有效期: 24小时 (86400000ms)
- Token存储在localStorage中
- JWT密钥: 通过环境变量JWT_SECRET配置

### 管理员认证
- 管理员信息存储在admins表中 (已创建)
- 密码使用BCrypt加密 (已实现)
- 支持多管理员账户
- 默认管理员账户: admin/admin123 (已初始化)
- 角色系统: admin(管理员), operator(操作员)

## API接口规范

### 接口路径规范
- 后端API基础路径: `/api/v1`
- 管理员认证接口: `/api/v1/auth/admin`
- 前端管理页面: `/admin`
- 文件上传接口: `/api/v1/files`
- 健康检查接口: `/actuator/health`

### 响应格式规范 (已实现ApiResponse)
```json
{
  "success": true,
  "data": {},
  "message": "操作成功",
  "timestamp": "2025-01-01T10:20:30"
}
```

## 安全配置规范

### Spring Security配置 (已实现SecurityConfig)
- 禁用CSRF保护（前后端分离）
- 配置CORS允许跨域
- API接口使用JWT自定义认证
- 静态资源路径放开访问权限

### 路径访问权限
- `/api/v1/**` - 允许所有请求
- `/admin/**` - 允许静态资源访问
- `/static/**` - 允许静态资源访问
- `/uploads/**` - 允许文件上传访问
- `/actuator/health` - 允许健康检查

## 文件结构规范

### 后端文件结构 (当前实际结构)
```
backend/
├── src/main/java/com/mansha/photography/
│   ├── aspect/          # AOP切面 (ApiLoggingAspect)
│   ├── config/          # 配置类 (SecurityConfig, WebConfig等)
│   ├── controller/      # 控制器 (ShopController, AdminController等)
│   ├── service/         # 服务层 (ShopService, AdminService等)
│   ├── entity/          # 实体类 (Shop, Admin, User等)
│   ├── mapper/          # MyBatis映射器
│   ├── dto/             # 数据传输对象 (ApiResponse, ShopInfoDTO等)
│   ├── util/            # 工具类 (JwtUtil)
│   └── migration/       # 数据迁移工具
└── src/main/resources/
    ├── static/admin/    # 前端构建文件
    ├── application.yml  # 配置文件
    └── init-db.sql      # 数据库初始化脚本
```

### 前端文件结构 (当前实际结构)
```
admin/
├── src/
│   ├── views/          # 页面组件
│   ├── components/     # 公共组件
│   ├── api/            # API接口
│   ├── router/         # 路由配置
│   └── layout/         # 布局组件
├── package.json        # 依赖配置
└── dist/               # 构建输出（自动生成到backend/src/main/resources/static/admin/）
```

## 开发调试规范

### 本地开发
- 前端开发服务器: `http://localhost:3000`
- 后端服务器: `http://localhost:8080`
- 数据库连接: `localhost:3306`
- 日志文件: `logs/photography-shop.log`

### 容器部署
- 使用docker-compose进行容器化部署
- MySQL容器端口: 3306
- 应用容器端口: 8080
- 前端通过Nginx代理访问

## 错误处理规范

### 全局异常处理 (已实现GlobalExceptionHandler)
- 403 Forbidden: 检查Spring Security配置和路径权限
- 404 Not Found: 检查前端路由配置和静态资源路径
- 500 Internal Server Error: 检查数据库连接和业务逻辑
- 参数验证错误: 返回具体字段错误信息

### 日志规范 (已配置)
- 使用SLF4J + Logback进行日志记录
- 开发环境日志级别: DEBUG
- 生产环境日志级别: INFO
- 日志文件路径: `logs/photography-shop.log`
- AOP日志切面: 自动记录API请求响应，过滤敏感数据

## API测试规范

### Postman配置
- **工作空间**: "蔓莎公主摄影小程序API测试" (ID: 14f78ca8-a35f-4f3a-bc90-d1717353cd54)
- **测试集合**: "Photography API Test" (ID: 3dcfb747-4b9d-4e15-8057-82855946983d)
- **测试环境**: "本地开发环境" (ID: 272c2efe-2f7e-4612-90c4-0020960aaa07)
- **API Key**: 已配置在 ~/.kiro/settings/mcp.json
- **服务器**: https://mcp.postman.com/minimal

### API测试端点 (已实现)
- `GET /api/v1/shop/info` - 获取店铺信息
- `GET /api/v1/services/discounts` - 获取优惠信息
- `GET /api/v1/services/categories` - 获取服务分类
- `GET /api/v1/services/booking` - 获取预约服务
- `GET /actuator/health` - 健康检查

### 测试执行方式
1. **Postman Web界面**: https://app.postman.com
2. **本地测试脚本**: `./test-apis.sh`
3. **集合文件导入**: `postman-collection.json` + `postman-environment.json`
4. **自动化Hook**: `.kiro/hooks/api-testing.kiro.hook`

### 测试验证标准
- 响应时间: < 2秒
- 成功率: 100%
- 响应格式: 符合项目API规范
- 数据完整性: 必填字段不为空

## 基本交互规则

### 1. 文件管理规则
- **临时文件及时清理**：执行过程中产生的临时文件、测试文件、调试文件必须及时清理
- 不保留不必要的中间文件，保持项目目录整洁
- 完成任务后检查并清理相关临时文件

### 2. 文档维护规则
- **及时更新部署脚本和文档**：
  - 对现有的部署脚本（build.sh, dev.sh, start.sh等）进行修改时，必须同步更新相关文档
  - 修改配置文件时，必须更新对应的说明文档
  - 新增功能时，必须更新README.md和相关技术文档
  - 确保文档与实际代码保持一致

### 3. 任务执行确认规则
- **执行前必须获得用户确认**：
  - 在执行任何任务之前，必须详细说明要执行的具体内容
  - 明确说明将要修改的文件、实现的功能、采用的技术方案
  - 解释实现逻辑和关键技术细节
  - 等待用户确认细节和逻辑正确后，才可以开始执行
  - 如果用户提出修改意见，必须先调整方案再重新确认

## 任务执行流程

### 执行前确认模板
在执行任务前，必须按以下格式向用户确认：

```
## 任务执行确认

**任务名称**：[具体任务名称]

**执行内容**：
1. [具体要做的事情1]
2. [具体要做的事情2]
3. [...]

**涉及文件**：
- [要修改的文件1] - [修改内容说明]
- [要修改的文件2] - [修改内容说明]

**技术方案**：
- [采用的技术栈]
- [关键实现逻辑]
- [重要技术细节]

**预期结果**：
[完成后的预期效果]

请确认以上方案是否正确，是否可以开始执行？
```

### 执行后清理检查
每个任务完成后必须进行：
1. 检查是否有临时文件需要清理
2. 确认相关文档是否需要更新
3. 验证功能是否按预期工作
4. 向用户报告完成情况

## 代码质量要求

### 中文注释规范
- 所有代码注释必须使用中文
- 函数和类的说明必须用中文描述功能
- 复杂逻辑必须有中文注释说明

### 文档更新要求
- 修改API接口时，必须更新API文档
- 新增配置项时，必须更新配置说明
- 修改数据库结构时，必须更新数据库文档
- 部署流程变更时，必须更新部署文档

## 项目特定规则

### WSL环境规则
- 所有构建和运行操作都必须在WSL环境中执行
- 使用项目规则中定义的技术栈和版本
- 遵循现有的目录结构和命名规范

### 安全规则
- 不在代码中硬编码敏感信息
- 及时清理包含敏感信息的临时文件
- 确保日志文件不包含用户隐私数据

这些规则适用于整个项目开发过程，必须严格遵守。
## 任务执行流程

### 执行前确认模板
在执行任务前，必须按以下格式向用户确认：

```
## 任务执行确认

**任务名称**：[具体任务名称]

**执行内容**：
1. [具体要做的事情1]
2. [具体要做的事情2]
3. [...]

**涉及文件**：
- [要修改的文件1] - [修改内容说明]
- [要修改的文件2] - [修改内容说明]

**技术方案**：
- [采用的技术栈]
- [关键实现逻辑]
- [重要技术细节]

**预期结果**：
[完成后的预期效果]

请确认以上方案是否正确，是否可以开始执行？
```

### 执行后清理检查
每个任务完成后必须进行：
1. 检查是否有临时文件需要清理
2. 确认相关文档是否需要更新
3. 验证功能是否按预期工作
4. 向用户报告完成情况

## 代码质量要求

### 中文注释规范
- 所有代码注释必须使用中文
- 函数和类的说明必须用中文描述功能
- 复杂逻辑必须有中文注释说明

### 文档更新要求
- 修改API接口时，必须更新API文档
- 新增配置项时，必须更新配置说明
- 修改数据库结构时，必须更新数据库文档
- 部署流程变更时，必须更新部署文档

## 项目特定规则

### 数据库变更管理规范
- **强制规则**: 所有数据库结构变更必须通过Flyway迁移脚本执行
- **禁止操作**: 严禁直接执行SQL脚本修改数据库结构
- **迁移文件命名**: 使用格式 `V{版本号}__{描述}.sql`，如 `V1.1__Add_deleted_at_column.sql`
- **版本控制**: 迁移脚本必须纳入版本控制，确保团队同步
- **回滚策略**: 重要变更需要提供对应的回滚脚本
- **测试要求**: 迁移脚本在生产环境执行前必须在开发和测试环境验证

### 实体类和数据库一致性规则
- **ID类型统一**: 数据库使用BIGINT AUTO_INCREMENT，实体类使用Long类型
- **软删除支持**: 所有业务表必须包含deleted_at字段和@TableLogic注解
- **字段映射**: 使用MyBatis Plus的驼峰命名自动映射
- **审计字段**: 所有表必须包含created_at, updated_at字段

### Spring Boot版本升级规则
- **当前版本**: Spring Boot 2.7.18 + JDK 11
- **目标版本**: Spring Boot 3.2.0 + JDK 17
- **升级策略**: 渐进式升级，先升级JDK，再升级Spring Boot
- **兼容性验证**: 升级前必须验证所有依赖的兼容性
- **测试要求**: 升级后必须执行完整的回归测试

### WSL环境规则
- 所有构建和运行操作都必须在WSL环境中执行
- 使用项目规则中定义的技术栈和版本
- 遵循现有的目录结构和命名规范

### 安全规则
- 不在代码中硬编码敏感信息，使用环境变量
- 及时清理包含敏感信息的临时文件
- 确保日志文件不包含用户隐私数据
- JWT密钥通过环境变量JWT_SECRET配置
- 密码使用BCrypt加密存储

### API开发规则
- 所有API必须使用统一的ApiResponse格式
- 必须实现全局异常处理
- 必须添加API日志记录（已实现ApiLoggingAspect）
- 敏感数据（如图片二进制数据）必须在日志中过滤
- 所有API必须有对应的Postman测试用例

### 前端开发规则
- 使用Vue 3 Composition API
- 使用Element Plus组件库
- 使用Pinia进行状态管理
- 使用Axios进行HTTP请求
- 构建输出必须自动部署到backend/src/main/resources/static/admin/

这些规则适用于整个项目开发过程，必须严格遵守。

## 项目归档和维护规则

### 自动化文档更新规则
- **README.md自动更新**: 当项目中新增文件时，自动更新README.md中的项目结构和功能描述
- **项目规则自动更新**: 当项目规则发生变化时，自动更新kirorules.md文档
- **Hook触发机制**: 通过Git hooks或文件监听机制自动触发文档更新

### 代码清理规则
- **需求完成后清理**: 每个需求完成后，自动清理无用的代码、文档、脚本
- **最小化原则**: 保留最小必要的代码和文档，删除冗余内容
- **引用关系检查**: 清理前检查文件引用关系，避免删除被引用的文件
- **备份机制**: 清理前创建备份，确保可以恢复重要文件

### 项目归档规则
- **版本标记**: 项目完成后创建版本标记和发布说明
- **文档完整性**: 确保README.md、API文档、部署文档完整准确
- **代码质量**: 确保所有代码都有中文注释，符合项目规范
- **测试覆盖**: 确保核心功能有完整的测试覆盖

### Hook管理规则
- **Hook配置**: 所有自动化hooks配置在.kiro/hooks/目录下
- **Hook测试**: 新增hook前必须测试其功能正确性
- **Hook文档**: 每个hook都要有详细的功能说明和使用方法
- **Hook维护**: 定期检查和更新hooks，确保其正常工作

### 项目完成标准
- **功能完整性**: 所有需求都已实现并测试通过
- **代码质量**: 代码规范、注释完整、架构清晰
- **文档完整**: README.md、API文档、部署文档齐全
- **测试覆盖**: 单元测试、集成测试、端到端测试完整
- **部署就绪**: 生产环境部署配置完成，可以一键部署