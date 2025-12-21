---
inclusion: always
---

# 蔓莎公主摄影小程序项目规则

## 开发环境规则

### WSL环境配置
- **重要规则**: 所有构建和运行操作都必须在WSL环境中执行
- WSL账号: `hlw`
- WSL密码: `hlw`
- 项目路径: `/mnt/d/work/code/photographyMall/photographyMall`

### 构建和部署流程
1. **开发环境**: 使用本地Maven命令启动后端服务
   - 启动命令: `mvn spring-boot:run` 或 `java -jar target/photography-shop-1.0.0.jar`
   - 配置文件: `application-dev.yml`
   - **重要**: 开发阶段不使用WSL Docker启动后端服务
2. **生产部署**: 在WSL中执行 `./dev.sh` 选择生产环境部署
3. Docker配置: 使用 `docker compose` 命令（无需sudo，仅生产环境）
4. 前端开发: 使用 `npm run dev` 启动开发服务器（端口3000）
5. 后端服务: Java应用运行在端口8080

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

## 文件结构规范

### 后端文件结构
```
backend/
├── src/main/java/com/mansha/photography/
│   ├── config/          # 配置类
│   ├── controller/      # 控制器
│   ├── service/         # 服务层
│   ├── entity/          # 实体类
│   ├── dto/             # 数据传输对象
│   └── util/            # 工具类
└── src/main/resources/
    ├── static/admin/    # 前端构建文件
    └── application.yml  # 配置文件
```

### 前端文件结构
```
admin/
├── src/
│   ├── views/          # 页面组件
│   ├── components/     # 公共组件
│   ├── api/            # API接口
│   ├── router/         # 路由配置
│   └── layout/         # 布局组件
└── dist/               # 构建输出（自动生成到backend/src/main/resources/static/admin/）
```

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