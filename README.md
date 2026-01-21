# 蔓莎公主摄影小程序

> 一个综合性的摄影服务预约和管理平台，包含小红书小程序客户端、Vue.js管理后台和Java后端服务

## 🎯 项目概述

蔓莎公主摄影小程序是一个完整的摄影业务管理系统，支持用户浏览服务、在线预约、订单管理，以及管理员进行店铺信息、服务项目、预约订单的全面管理。

### ✨ 核心功能

- 🏪 **店铺管理** - 店铺信息、轮播图、地理位置管理
- 📱 **小红书小程序** - 用户端服务浏览和预约
- 🖥️ **管理后台** - Vue.js管理界面，实时预览功能
- 📅 **预约系统** - 智能预约管理，冲突检测
- 💳 **订单支付** - 完整的订单和支付流程
- 🎨 **设计系统** - 统一的摄影主题UI组件库

## 🏗️ 技术架构

### 原子化分层架构

项目采用**原子化分层架构（Atomic Layered Architecture）**，实现严格分层、职责分离：

```
L1 入口层 (Entry Layer)    - Controller层，处理HTTP请求
L2 协调层 (Coordination)   - 业务流程编排，数据管理
L3 分子层 (Molecular)      - 业务组件组装，复合功能
L4 原子层 (Atomic)         - 最小功能单元，基础组件
```

### 技术栈

**后端服务**
- Java 17 + Spring Boot 3.2.0
- MyBatis Plus 3.5.5 + MySQL 8.0
- JWT认证 + Spring Security 6.2.0
- Caffeine本地缓存

**前端应用**
- 小红书小程序原生框架
- Vue.js 3 + Element Plus + TypeScript
- 摄影主题设计系统

**开发工具**
- Maven 3.9.x + Vite
- Docker + Docker Compose
- WSL2 Ubuntu开发环境

## 🚀 快速开始

### 环境要求

- JDK 17+
- Node.js 16+
- MySQL 8.0
- WSL2 Ubuntu (推荐)

### 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

### 启动管理后台

```bash
cd admin
npm install
npm run dev
```

### 小程序开发

使用小红书开发者工具打开 `photographyMall` 目录

## 📁 项目结构

```
photographyMall/
├── backend/                 # Java后端服务
│   ├── src/main/java/      # Java源码
│   │   └── com/mansha/photography/
│   │       ├── web/        # L1入口层 - Controllers
│   │       ├── application/ # L2协调层 - DTOs, Services
│   │       ├── domain/     # L3分子层 - Business Logic
│   │       ├── infrastructure/ # L4原子层 - Entities, Mappers
│   │       └── shared/     # 共享组件 - Utils, Aspects
│   └── src/main/resources/ # 配置文件和静态资源
├── admin/                  # Vue.js管理后台
│   ├── src/
│   │   ├── views/         # 页面组件
│   │   ├── components/    # UI组件
│   │   ├── api/          # API接口
│   │   └── styles/       # 样式系统
│   └── dist/             # 构建输出
├── photographyMall/        # 小红书小程序
│   ├── pages/            # 小程序页面
│   ├── utils/            # 工具函数
│   └── styles/           # 样式文件
├── .kiro/                # 项目规格和配置
│   ├── specs/            # 需求和设计文档
│   ├── hooks/            # 自动化hooks
│   └── steering/         # 开发规范
└── docs/                 # 项目文档
```

## 🎨 设计系统

项目包含完整的摄影主题设计系统：

- **设计令牌** - 统一的颜色、字体、间距变量
- **组件库** - PhotographyButton、PhotographyCard、PhotographyCarousel
- **响应式设计** - 多设备适配
- **深色模式** - 主题切换支持

## 📋 API文档

### 核心接口

- `GET /api/v1/shop/info` - 获取店铺信息
- `POST /api/v1/auth/login` - 用户登录
- `POST /api/v1/services/booking` - 创建预约
- `GET /api/v1/services/categories` - 获取服务分类
- `GET /api/v1/services/discounts` - 获取优惠活动

### 管理员接口

- `POST /api/v1/auth/admin/login` - 管理员登录
- `PUT /api/v1/shop/info` - 更新店铺信息
- `POST /api/v1/files/upload` - 文件上传

## 🧪 测试

### 运行测试

```bash
# 后端单元测试
cd backend && mvn test

# 前端测试
cd admin && npm run test

# API集成测试
./test-apis.sh
```

### 测试覆盖

- 单元测试覆盖率 > 80%
- 集成测试覆盖核心业务流程
- 属性测试验证系统正确性

## 🚢 部署

### 开发环境

```bash
# 启动所有服务
./dev.sh
```

### 生产环境

```bash
# Docker部署
docker-compose -f docker-compose-pro.yml up -d
```

## 📖 开发规范

### 代码规范

- **中文注释** - 所有代码必须使用中文注释
- **分层架构** - 严格遵循四层架构原则
- **命名规范** - 使用语义化命名

### 提交规范

- feat: 新功能
- fix: 修复问题
- docs: 文档更新
- style: 样式调整
- refactor: 代码重构

## 🤝 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 📞 联系方式

- 项目维护者: Kiro
- 邮箱: [项目邮箱]
- 项目链接: [项目仓库地址]

## 🙏 致谢

感谢所有为这个项目做出贡献的开发者和设计师。

---

**项目状态**: ✅ 生产就绪 | **版本**: 1.0.0 | **最后更新**: 2025年1月20日