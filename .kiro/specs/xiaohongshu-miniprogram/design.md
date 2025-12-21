# 设计文档

## 概述

小红书店铺小程序系统是一个双端应用，包含面向消费者的小红书小程序和面向商家的Web后台管理系统。系统采用前后端分离架构，通过RESTful API进行数据交互，支持实时数据同步和多端状态管理。

## 架构

### 整体架构

```mermaid
graph TB
    A[小红书小程序客户端] --> B[API网关]
    C[后台管理Web端] --> B
    B --> D[Java业务服务层]
    D --> E[数据访问层JPA]
    E --> F[MySQL数据库]
    D --> G[本地缓存Caffeine]
    D --> H[文件存储优先级]
    H --> I[小红书免费存储空间]
    H --> J[服务端本地存储]
    H --> K[OSS备选方案]
    L[高德地图API] --> A
    M[聚合支付API] --> A
    N[小红书登录API] --> A
```

### 技术栈选择

**前端技术栈:**
- 小程序端: 小红书小程序原生框架 + 小红书UI组件库
- 管理端: Vue.js 3 + Element Plus + TypeScript

**后端技术栈:**
- 服务端: Java 17 + Spring Boot 3.2.0 + Spring Security 6.2.0
- 构建工具: Maven 3.9.x
- 数据访问: MyBatis Plus 3.5.5 + Flyway数据库迁移 (使用MyBatis Plus提供更强大的ORM功能和代码生成能力)
- 代码简化: Lombok 1.18.30 (减少样板代码)
- 工具类库: 
  - Hutool 5.8.22 (常用工具类，JSON处理，日期处理等)
  - Apache Commons Lang3 (字符串和对象工具)
  - Guava (集合和缓存工具)
  - FastJSON2 2.0.43 (高性能JSON处理)
  - MapStruct 1.5.5.Final (高性能Bean映射)
- 数据库: MySQL 8.0
- 缓存: Caffeine本地缓存
- 日志增强: Spring AOP + 自定义日志切面
- 文件存储: 小红书免费存储 > 服务端本地存储 > OSS
- 支付: 聚合支付(微信支付+支付宝，选择低手续费方案)

**版本兼容性约束:**
- JDK版本: 17 (LTS版本)
- Maven版本: 3.9.x
- Spring Boot版本: 3.2.0
- MyBatis Plus版本: 3.5.5 (Spring Boot 3.x兼容版本)
- 确保所有依赖版本与Spring Boot 3.2.0兼容

## POM依赖优化设计

### 核心依赖管理原则
1. **版本统一管理**: 使用Spring Boot BOM统一管理版本
2. **依赖最小化**: 只引入必需的依赖，避免依赖冲突
3. **工具类优化**: 选择轻量级、功能强大的工具库
4. **性能优先**: 优先选择性能优秀的实现

### 优化后的依赖结构

```xml
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    
    <!-- 工具库版本管理 -->
    <hutool.version>5.8.22</hutool.version>
    <guava.version>32.1.3-jre</guava.version>
    <commons-lang3.version>3.13.0</commons-lang3.version>
    <commons-collections4.version>4.4</commons-collections4.version>
    <fastjson2.version>2.0.43</fastjson2.version>
    <mapstruct.version>1.5.5.Final</mapstruct.version>
</properties>

<dependencies>
    <!-- Spring Boot 核心依赖 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-aop</artifactId>
    </dependency>
    
    <!-- 数据访问层 -->
    <dependency>
        <groupId>org.mybatis.spring.boot</groupId>
        <artifactId>mybatis-spring-boot-starter</artifactId>
        <version>3.0.3</version>
    </dependency>
    
    <dependency>
        <groupId>com.github.pagehelper</groupId>
        <artifactId>pagehelper-spring-boot-starter</artifactId>
        <version>2.1.0</version>
    </dependency>
    
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>
    
    <!-- 缓存支持 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-cache</artifactId>
    </dependency>
    
    <dependency>
        <groupId>com.github.ben-manes.caffeine</groupId>
        <artifactId>caffeine</artifactId>
    </dependency>
    
    <!-- JWT认证 -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.11.5</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.11.5</version>
        <scope>runtime</scope>
    </dependency>
    
    <!-- 优秀工具类库 -->
    <!-- Hutool: 国产优秀工具类，功能全面 -->
    <dependency>
        <groupId>cn.hutool</groupId>
        <artifactId>hutool-all</artifactId>
        <version>${hutool.version}</version>
    </dependency>
    
    <!-- Google Guava: 集合、缓存、并发工具 -->
    <dependency>
        <groupId>com.google.guava</groupId>
        <artifactId>guava</artifactId>
        <version>${guava.version}</version>
    </dependency>
    
    <!-- Apache Commons Lang3: 字符串、数组、对象工具 -->
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-lang3</artifactId>
        <version>${commons-lang3.version}</version>
    </dependency>
    
    <!-- Apache Commons Collections4: 集合工具增强 -->
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-collections4</artifactId>
        <version>${commons-collections4.version}</version>
    </dependency>
    
    <!-- FastJSON2: 高性能JSON处理 -->
    <dependency>
        <groupId>com.alibaba.fastjson2</groupId>
        <artifactId>fastjson2</artifactId>
        <version>${fastjson2.version}</version>
    </dependency>
    
    <!-- MapStruct: 高性能Bean映射 -->
    <dependency>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct</artifactId>
        <version>${mapstruct.version}</version>
    </dependency>
    
    <!-- Lombok: 减少样板代码 -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- 监控和健康检查 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    
    <!-- 测试依赖 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- Testcontainers: 集成测试 -->
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>mysql</artifactId>
        <scope>test</scope>
    </dependency>
    
    <!-- jqwik: 属性测试 -->
    <dependency>
        <groupId>net.jqwik</groupId>
        <artifactId>jqwik</artifactId>
        <version>1.7.4</version>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
            <configuration>
                <excludes>
                    <exclude>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                    </exclude>
                </excludes>
            </configuration>
        </plugin>
        
        <!-- MapStruct编译器插件 -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.11.0</version>
            <configuration>
                <source>17</source>
                <target>17</target>
                <annotationProcessorPaths>
                    <path>
                        <groupId>org.mapstruct</groupId>
                        <artifactId>mapstruct-processor</artifactId>
                        <version>${mapstruct.version}</version>
                    </path>
                    <path>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                        <version>${lombok.version}</version>
                    </path>
                    <path>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok-mapstruct-binding</artifactId>
                        <version>0.2.0</version>
                    </path>
                </annotationProcessorPaths>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### 工具类库选择说明

**1. Hutool (cn.hutool:hutool-all)**
- **优势**: 国产优秀工具库，API设计友好，功能全面
- **功能**: 日期时间、字符串、集合、IO、加密、HTTP客户端等
- **使用场景**: 日常开发中的各种工具方法

**2. Google Guava (com.google.guava:guava)**
- **优势**: Google出品，性能优秀，API设计精良
- **功能**: 集合增强、缓存、并发工具、字符串处理
- **使用场景**: 高性能集合操作、本地缓存、并发编程

**3. Apache Commons Lang3**
- **优势**: Apache基金会维护，稳定可靠
- **功能**: 字符串、数组、对象、反射工具
- **使用场景**: 字符串处理、对象操作、类型转换

**4. FastJSON2 (com.alibaba.fastjson2:fastjson2)**
- **优势**: 阿里巴巴出品，性能极高，安全性好
- **功能**: JSON序列化/反序列化
- **使用场景**: API响应、数据存储、缓存序列化

**5. MapStruct (org.mapstruct:mapstruct)**
- **优势**: 编译时生成映射代码，性能优秀，类型安全
- **功能**: Bean到Bean的映射转换
- **使用场景**: DTO与Entity转换、API数据转换

### 依赖冲突解决策略

**1. 版本统一管理**
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>3.2.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

**2. 排除冲突依赖**
```xml
<dependency>
    <groupId>some.group</groupId>
    <artifactId>some-artifact</artifactId>
    <exclusions>
        <exclusion>
            <groupId>conflicting.group</groupId>
            <artifactId>conflicting-artifact</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

**3. 依赖分析命令**
```bash
# 查看依赖树
mvn dependency:tree

# 分析依赖冲突
mvn dependency:analyze

# 解决依赖冲突
mvn dependency:resolve-sources
```

**部署架构:**

**开发环境:**
- MySQL服务: 本地安装或Docker独立启动
- 后端服务: 使用本地Maven命令启动Spring Boot应用 (端口8080)
  - 启动命令: `mvn spring-boot:run` 或 `java -jar target/photography-shop-1.0.0.jar`
  - 开发配置: `application-dev.yml`
- Admin管理端: Vue.js开发服务器独立启动 (端口3000)
- 支持服务间独立启动和联调测试
- **重要**: 开发阶段不使用WSL Docker启动后端服务，直接使用本地Maven

**生产环境:**
- 容器化部署: Docker + Docker Compose
- 数据库: Docker MySQL容器 + 本地数据映射
- 服务部署: 优先使用免费云服务或低成本VPS
- 前端构建: Admin管理端构建后集成到后端静态资源

## 组件和接口

### 小程序端组件架构

```mermaid
graph TD
    A[App.js 应用入口] --> B[Pages 页面层]
    B --> C[Components 组件层]
    C --> D[Utils 工具层]
    D --> E[Services API服务层]
    
    B --> F[首页 index]
    B --> G[优惠页 discount]
    B --> H[商品分类页 category]
    B --> I[预约页 booking]
    B --> J[商家信息页 merchant]
    B --> K[个人中心页 profile]
    B --> L[订单页 orders]
    B --> M[预约记录页 appointments]
```

### 页面设计示意图

**首页布局设计:**
```
┌─────────────────────────────────────┐
│           小红书小程序首页            │
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐ │
│  │        轮播背景图片区域          │ │
│  │     (店铺环境展示，自动滚动)      │ │
│  │                                 │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          店铺信息卡片            │ │
│  │  📍 店家名称: XXX摄影工作室      │ │
│  │  🏷️  拍摄标签: [写真][证件照]    │ │
│  │  📍 地址: XX市XX区XX路XX号       │ │
│  │  🚗 停车: 门口免费停车位         │ │
│  │  📍 到店指引: [查看地图导航]     │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          店铺公告区域            │ │
│  │  📢 营业时间: 9:00-21:00        │ │
│  │  📢 今日特惠: 证件照套餐8折      │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │      横向Tab导航(可滑动切换)      │ │
│  │ [�优惠折扣] 商品分类 品预约服务 商家信息 │
│  │  ─────────                      │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │      优惠折扣内容区(默认显示)     │ │
│  │  ┌───────────────────────────┐  │ │
│  │  │ [套餐照片]                 │  │ │
│  │  │ 证件照精修套餐              │  │ │
│  │  │ 使用时段: 周一至周五        │  │ │
│  │  │ 原价: ¥128  折扣价: ¥88    │  │ │
│  │  │ [8折] [立即抢购]           │  │ │
│  │  └───────────────────────────┘  │ │
│  │  ┌───────────────────────────┐  │ │
│  │  │ [套餐照片]                 │  │ │
│  │  │ 个人写真套餐                │  │ │
│  │  │ 使用时段: 全时段可用        │  │ │
│  │  │ 原价: ¥388  折扣价: ¥288   │  │ │
│  │  │ [7.5折] [立即抢购]         │  │ │
│  │  └───────────────────────────┘  │ │
│  └─────────────────────────────────┘ │
├─────────────────────────────────────┤
│        底部导航栏                   │
│      [🏪店铺]    [👤我的]           │
└─────────────────────────────────────┘
```

**商品分类Tab内容:**
```
┌─────────────────────────────────────┐
│  ┌─────────────────────────────────┐ │
│  │      横向Tab导航(可滑动切换)      │ │
│  │ 优惠折扣 [📦商品分类] 预约服务 商家信息 │
│  │          ─────────              │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │      商品分类内容区(2列布局)      │ │
│  │  ┌─────────┐  ┌─────────┐      │ │
│  │  │[大图片] │  │[大图片] │      │ │
│  │  │         │  │         │      │ │
│  │  │证件照   │  │个人写真 │      │ │
│  │  │¥88起    │  │¥288起   │      │ │
│  │  └─────────┘  └─────────┘      │ │
│  │  ┌─────────┐  ┌─────────┐      │ │
│  │  │[大图片] │  │[大图片] │      │ │
│  │  │         │  │         │      │ │
│  │  │情侣写真 │  │全家福   │      │ │
│  │  │¥488起   │  │¥388起   │      │ │
│  │  └─────────┘  └─────────┘      │ │
│  └─────────────────────────────────┘ │
└─────────────────────────────────────┘
```

**预约服务Tab内容:**
```
┌─────────────────────────────────────┐
│  ┌─────────────────────────────────┐ │
│  │      横向Tab导航(可滑动切换)      │ │
│  │ 优惠折扣 商品分类 [📅预约服务] 商家信息 │
│  │                  ─────────      │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │      预约服务内容区(1列布局)      │ │
│  │  ┌───────────────────────────┐  │ │
│  │  │ [套餐照片]                 │  │ │
│  │  │ 证件照拍摄服务              │  │ │
│  │  │ 使用时段: 周一至周五        │  │ │
│  │  │ 价格: ¥88                  │  │ │
│  │  │ [立即预约]                 │  │ │
│  │  └───────────────────────────┘  │ │
│  │  ┌───────────────────────────┐  │ │
│  │  │ [套餐照片]                 │  │ │
│  │  │ 个人写真拍摄                │  │ │
│  │  │ 使用时段: 全时段可用        │  │ │
│  │  │ 价格: ¥288                 │  │ │
│  │  │ [立即预约]                 │  │ │
│  │  └───────────────────────────┘  │ │
│  └─────────────────────────────────┘ │
└─────────────────────────────────────┘
```

**商家信息Tab内容:**
```
┌─────────────────────────────────────┐
│  ┌─────────────────────────────────┐ │
│  │      横向Tab导航(可滑动切换)      │ │
│  │ 优惠折扣 商品分类 预约服务 [ℹ️商家信息] │
│  │                        ─────────│ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          商家介绍区域            │ │
│  │  📝 关于我们                    │ │
│  │  XXX摄影工作室成立于2020年...   │ │
│  │  专注于提供高品质的摄影服务...   │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          商家动态区域            │ │
│  │  🎉 新鲜事                      │ │
│  │  ┌───────────────────────────┐  │ │
│  │  │ [动态图片]                 │  │ │
│  │  │ 本周新增情侣写真套餐        │  │ │
│  │  │ 2小时前                    │  │ │
│  │  └───────────────────────────┘  │ │
│  │  ┌───────────────────────────┐  │ │
│  │  │ [动态图片]                 │  │ │
│  │  │ 客户好评分享                │  │ │
│  │  │ 1天前                      │  │ │
│  │  └───────────────────────────┘  │ │
│  └─────────────────────────────────┘ │
└─────────────────────────────────────┘
```

**个人中心页面设计:**
```
┌─────────────────────────────────────┐
│              我的页面               │
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐ │
│  │          用户信息区域            │ │
│  │  👤 [头像] 用户昵称             │ │
│  │      手机号: 138****8888        │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          功能菜单区域            │ │
│  │  📋 我的订单              >     │ │
│  │  📅 我的预约              >     │ │
│  │  👥 推荐朋友              >     │ │
│  │  📞 联系商户              >     │ │
│  │  💬 意见反馈              >     │ │
│  │  📄 用户服务协议          >     │ │
│  └─────────────────────────────────┘ │
├─────────────────────────────────────┤
│        底部导航栏                   │
│      [🏪店铺]    [👤我的]           │
└─────────────────────────────────────┘
```

**预约确认页面设计:**
```
┌─────────────────────────────────────┐
│              预约确认               │
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐ │
│  │          已选服务信息            │ │
│  │  📸 证件照拍摄套餐              │ │
│  │  � 价格: ¥8 8                  │ │
│  │  ⏱️  时长: 1小时                │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          到店时间选择            │ │
│  │  📅 选择日期                    │ │
│  │  [2024-12-20] [2024-12-21]     │ │
│  │  [2024-12-22] [2024-12-23]     │ │
│  │                                 │ │
│  │  🕐 选择时段                    │ │
│  │  [09:00-10:00] [10:00-11:00]   │ │
│  │  [14:00-15:00] [15:00-16:00]   │ │
│  │  [16:00-17:00] [19:00-20:00]   │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          预约人数选择            │ │
│  │  👥 拍摄人数: [1人] [2人] [3人] │ │
│  │  (不同人数可能影响价格)          │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          联系信息填写            │ │
│  │  👤 联系人姓名: [请输入]        │ │
│  │  📱 联系电话: [请输入手机号]    │ │
│  │  💬 特殊要求: [可选填写]        │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │          费用明细               │ │
│  │  服务费用: ¥88                 │ │
│  │  人数加收: ¥0                  │ │
│  │  ─────────────                 │ │
│  │  总计: ¥88                     │ │
│  └─────────────────────────────────┘ │
│  ┌─────────────────────────────────┐ │
│  │    [确认预约并支付] [返回]       │ │
│  └─────────────────────────────────┘ │
└─────────────────────────────────────┘
```

## Admin管理端详细设计

### 管理端页面结构
```
admin/
├── src/
│   ├── views/
│   │   ├── Dashboard.vue           # 数据概览首页
│   │   ├── Login.vue              # 管理员登录页
│   │   ├── shop/                  # 店铺管理
│   │   │   ├── Info.vue           # 店铺基本信息
│   │   │   ├── Images.vue         # 轮播图管理
│   │   │   └── Notice.vue         # 公告管理
│   │   ├── services/              # 服务管理
│   │   │   ├── Categories.vue     # 服务分类
│   │   │   ├── Items.vue          # 服务项目
│   │   │   └── Discounts.vue      # 优惠活动
│   │   ├── orders/                # 订单管理
│   │   │   ├── List.vue           # 订单列表
│   │   │   └── Detail.vue         # 订单详情
│   │   ├── appointments/          # 预约管理
│   │   │   ├── List.vue           # 预约列表
│   │   │   └── Calendar.vue       # 预约日历
│   │   ├── customers/             # 客户管理
│   │   │   ├── List.vue           # 客户列表
│   │   │   └── Detail.vue         # 客户详情
│   │   ├── feedback/              # 反馈管理
│   │   │   └── List.vue           # 反馈列表
│   │   └── statistics/            # 统计报表
│   │       ├── Overview.vue       # 数据概览
│   │       ├── Revenue.vue        # 收入统计
│   │       └── Customer.vue       # 客户分析
│   ├── components/                # 公共组件
│   ├── api/                       # API接口
│   ├── router/                    # 路由配置
│   └── layout/                    # 布局组件
```

### 管理端首页设计
```
┌─────────────────────────────────────────────────────────┐
│                蔓莎公主摄影 - 管理后台                    │
├─────────────────────────────────────────────────────────┤
│ 侧边栏导航        │              主内容区域              │
│ ┌─────────────┐   │  ┌─────────────────────────────────┐ │
│ │ 📊 数据概览  │   │  │          数据概览卡片            │ │
│ │ 🏪 店铺管理  │   │  │  今日订单: 12  │  待处理预约: 5   │ │
│ │   ├店铺信息  │   │  │  本月收入: ¥8888 │ 客户反馈: 2   │ │
│ │   ├轮播图片  │   │  │  总客户数: 156  │ 活跃用户: 89   │ │
│ │   └店铺公告  │   │  └─────────────────────────────────┘ │
│ │ 🛍️  服务管理  │   │  ┌─────────────────────────────────┐ │
│ │   ├服务分类  │   │  │          收入趋势图表            │ │
│ │   ├服务项目  │   │  │  [本周] [本月] [本季度]         │ │
│ │   └优惠活动  │   │  │  ┌─────────────────────────────┐ │ │
│ │ 📋 订单管理  │   │  │  │     📈 收入走势图           │ │ │
│ │ 📅 预约管理  │   │  │  │                             │ │ │
│ │ 👥 客户管理  │   │  │  └─────────────────────────────┘ │ │
│ │ 💬 反馈管理  │   │  └─────────────────────────────────┘ │
│ │ 📊 统计报表  │   │  ┌─────────────────────────────────┐ │
│ │ ⚙️  系统设置  │   │  │          最新订单列表            │ │
│ └─────────────┘   │  │  订单号      客户     金额   状态  │ │
│                   │  │  ORD001     张三     ¥288  已付款 │ │
│                   │  │  ORD002     李四     ¥88   待付款 │ │
│                   │  │  ORD003     王五     ¥388  已确认 │ │
│                   │  │  [查看更多订单]                  │ │
│                   │  └─────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### 店铺信息管理页面
```
┌─────────────────────────────────────────────────────────┐
│                    店铺信息管理                          │
├─────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────┐ │
│  │                基本信息设置                          │ │
│  │  店铺名称: [蔓莎公主摄影工作室        ] [保存]      │ │
│  │  店铺地址: [北京市朝阳区XX路XX号      ] [选择位置]  │ │
│  │  到店指引: [地铁1号线XX站A出口步行5分钟]            │ │
│  │  停车信息: [门口免费停车位10个        ]            │ │
│  │  营业时间: [09:00] - [21:00]                      │ │
│  │  拍摄标签: [写真] [证件照] [全家福] [+添加标签]    │ │
│  └─────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────┐ │
│  │                轮播图片管理                          │ │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐  │ │
│  │  │[图片1]  │ │[图片2]  │ │[图片3]  │ │ [+添加] │  │ │
│  │  │ [删除]  │ │ [删除]  │ │ [删除]  │ │  图片   │  │ │
│  │  └─────────┘ └─────────┘ └─────────┘ └─────────┘  │ │
│  │  支持格式: JPG, PNG, WebP | 最大5MB | 最多10张     │ │
│  └─────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────┐ │
│  │                店铺公告设置                          │ │
│  │  公告内容:                                          │ │
│  │  ┌─────────────────────────────────────────────────┐ │ │
│  │  │ 欢迎来到蔓莎公主摄影工作室！                    │ │ │
│  │  │ 营业时间：9:00-21:00                           │ │ │
│  │  │ 本月特惠：证件照套餐8折优惠                     │ │ │
│  │  │ 预约电话：138-0013-8000                        │ │ │
│  │  └─────────────────────────────────────────────────┘ │ │
│  │  [保存公告]                                        │ │
│  └─────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### 服务项目管理页面
```
┌─────────────────────────────────────────────────────────┐
│                    服务项目管理                          │
├─────────────────────────────────────────────────────────┤
│  [+新增分类] [+新增服务] [批量操作]                      │
│  ┌─────────────────────────────────────────────────────┐ │
│  │ 📸 证件照 (排序:1) [编辑] [删除]                     │ │
│  │  ├─ 标准证件照     ¥88    60分钟  [编辑] [删除]     │ │
│  │  ├─ 精修证件照     ¥128   90分钟  [编辑] [删除]     │ │
│  │  └─ 急件证件照     ¥158   30分钟  [编辑] [删除]     │ │
│  └─────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────┐ │
│  │ 👥 个人写真 (排序:2) [编辑] [删除]                   │ │
│  │  ├─ 基础写真套餐   ¥288   120分钟 [编辑] [删除]     │ │
│  │  ├─ 精品写真套餐   ¥488   180分钟 [编辑] [删除]     │ │
│  │  └─ 豪华写真套餐   ¥888   240分钟 [编辑] [删除]     │ │
│  └─────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────┐ │
│  │ 💑 情侣写真 (排序:3) [编辑] [删除]                   │ │
│  │  ├─ 情侣基础套餐   ¥588   150分钟 [编辑] [删除]     │ │
│  │  └─ 情侣精品套餐   ¥888   210分钟 [编辑] [删除]     │ │
│  └─────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### 订单管理页面
```
┌─────────────────────────────────────────────────────────┐
│                      订单管理                            │
├─────────────────────────────────────────────────────────┤
│  筛选: [全部] [待付款] [已付款] [已确认] [已完成] [已取消] │
│  时间: [今天] [本周] [本月] [自定义时间范围]              │
│  搜索: [订单号/客户姓名/手机号        ] [搜索] [导出]    │
│  ┌─────────────────────────────────────────────────────┐ │
│  │ 订单号    客户信息      服务项目    金额   状态  操作 │ │
│  ├─────────────────────────────────────────────────────┤ │
│  │ ORD001   张三          证件照      ¥88   已付款 [详情]│ │
│  │          138****8000   标准套餐           [确认]     │ │
│  ├─────────────────────────────────────────────────────┤ │
│  │ ORD002   李四          个人写真    ¥288  待付款 [详情]│ │
│  │          139****9000   基础套餐           [催付]     │ │
│  ├─────────────────────────────────────────────────────┤ │
│  │ ORD003   王五          情侣写真    ¥588  已确认 [详情]│ │
│  │          137****7000   基础套餐           [完成]     │ │
│  └─────────────────────────────────────────────────────┘ │
│  分页: [上一页] 1 2 3 ... 10 [下一页] 共100条记录        │
└─────────────────────────────────────────────────────────┘
```

### 预约管理页面
```
┌─────────────────────────────────────────────────────────┐
│                      预约管理                            │
├─────────────────────────────────────────────────────────┤
│  视图: [列表视图] [日历视图]                             │
│  筛选: [全部] [待确认] [已确认] [已完成] [已取消]         │
│  ┌─────────────────────────────────────────────────────┐ │
│  │ 预约号    客户信息      预约时间        服务   状态   │ │
│  ├─────────────────────────────────────────────────────┤ │
│  │ APT001   张三          12-20 14:00    证件照 待确认  │ │
│  │          138****8000   (今天)                [确认]  │ │
│  ├─────────────────────────────────────────────────────┤ │
│  │ APT002   李四          12-21 10:00    写真   已确认  │ │
│  │          139****9000   (明天)                [详情]  │ │
│  ├─────────────────────────────────────────────────────┤ │
│  │ APT003   王五          12-22 16:00    情侣   已确认  │ │
│  │          137****7000   (后天)                [详情]  │ │
│  └─────────────────────────────────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────┐ │
│  │                    日历视图                          │ │
│  │  2024年12月                                         │ │
│  │  日  一  二  三  四  五  六                          │ │
│  │  15  16  17  18  19  20  21                         │ │
│  │      ●   ●       ●   ●●  ●                          │ │
│  │  22  23  24  25  26  27  28                         │ │
│  │  ●       ●   ●                                      │ │
│  │  ● = 有预约  点击查看详情                            │ │
│  └─────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### 核心组件设计

**1. 店铺展示组件 (ShopDisplay)**
- 轮播图组件 (ImageCarousel)
- 店铺卡片组件 (ShopCard)
- 店铺公告组件 (ShopNotice)

**2. 服务导航组件 (ServiceNavigation)**
- 导航项组件 (NavItem)
- 图标组件 (IconButton)

**3. 个人中心组件 (UserProfile)**
- 用户信息组件 (UserInfo)
- 功能列表组件 (FunctionList)

### API接口设计

**基础接口规范:**
- 基础URL: `https://api.shop.xiaohongshu.com/v1`
- 认证方式: JWT Token (Header: `Authorization: Bearer <token>`)
- 数据格式: JSON (Content-Type: application/json)
- 字符编码: UTF-8
- 状态码: 标准HTTP状态码
- 响应格式: 统一JSON响应结构

**统一响应格式:**
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": "2024-12-18T10:20:30Z"
}
```

**错误响应格式:**
```json
{
  "success": false,
  "code": 400,
  "message": "参数验证失败",
  "errors": [
    {
      "field": "name",
      "message": "店铺名称不能为空"
    }
  ],
  "timestamp": "2024-12-18T10:20:30Z"
}
```

## 详细API接口规范

### 1. 店铺信息管理API

#### 1.1 获取店铺基本信息
```http
GET /api/v1/shop/info
```

**技术细节:**
- 无需认证，公开接口
- 支持缓存，缓存时间30分钟
- 返回完整店铺信息包括轮播图URLs

**请求参数:** 无

**响应示例:**
```json
{
  "success": true,
  "data": {
    "id": "shop-001",
    "name": "蔓莎公主摄影工作室",
    "tags": ["写真", "证件照", "全家福"],
    "address": "北京市朝阳区XX路XX号",
    "guide": "地铁1号线XX站A出口步行5分钟",
    "parking": "门口免费停车位10个",
    "coordinates": {
      "latitude": 39.9042,
      "longitude": 116.4074
    },
    "notice": "营业时间：9:00-21:00",
    "businessHours": "9:00-21:00",
    "images": [
      "https://storage.xiaohongshu.com/shop/image1.jpg",
      "https://storage.xiaohongshu.com/shop/image2.jpg"
    ]
  }
}
```

**验证方法:**
```bash
# curl测试
curl -X GET "http://localhost:8080/api/v1/shop/info" \
  -H "Content-Type: application/json"

# 预期: 返回200状态码和完整店铺信息
```

#### 1.2 更新店铺信息 (管理端)
```http
PUT /api/v1/shop/info
```

**技术细节:**
- 需要管理员JWT认证
- 支持部分字段更新
- 更新后清除相关缓存
- 记录操作日志

**请求头:**
```
Authorization: Bearer <admin_jwt_token>
Content-Type: application/json
```

**请求体:**
```json
{
  "name": "蔓莎公主摄影工作室",
  "tags": ["写真", "证件照"],
  "address": "北京市朝阳区新地址",
  "guide": "更新后的到店指引",
  "parking": "停车信息",
  "coordinates": {
    "latitude": 39.9042,
    "longitude": 116.4074
  },
  "notice": "最新公告",
  "businessHours": "9:00-21:00"
}
```

**验证方法:**
```bash
# curl测试
curl -X PUT "http://localhost:8080/api/v1/shop/info" \
  -H "Authorization: Bearer <admin_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试店铺名称",
    "address": "测试地址"
  }'

# 预期: 返回200状态码，然后GET接口验证数据已更新
```

#### 1.3 上传店铺轮播图 (管理端)
```http
POST /api/v1/shop/images
```

**技术细节:**
- 需要管理员JWT认证
- 支持多文件上传 (multipart/form-data)
- 文件大小限制: 5MB/张，最多10张
- 支持格式: JPG, PNG, WebP
- 自动生成缩略图
- 文件存储优先级: 小红书存储 > 本地存储 > OSS

**请求头:**
```
Authorization: Bearer <admin_jwt_token>
Content-Type: multipart/form-data
```

**请求参数:**
- `files`: 图片文件数组
- `description`: 图片描述 (可选)

**验证方法:**
```bash
# curl测试
curl -X POST "http://localhost:8080/api/v1/shop/images" \
  -H "Authorization: Bearer <admin_token>" \
  -F "files=@test-image1.jpg" \
  -F "files=@test-image2.jpg" \
  -F "description=店铺环境展示"

# 预期: 返回上传成功的图片URLs
```

### 2. 服务管理API

#### 2.1 获取商品分类
```http
GET /api/v1/services/categories
```

**技术细节:**
- 无需认证，公开接口
- 支持缓存，缓存时间1小时
- 按sortOrder排序返回
- 只返回is_active=true的分类

**查询参数:**
- `includeItems`: 是否包含分类下的服务项目 (默认true)

**响应示例:**
```json
{
  "success": true,
  "data": [
    {
      "id": "cat-001",
      "name": "证件照",
      "description": "专业证件照拍摄",
      "iconUrl": "https://storage.xiaohongshu.com/icons/id-photo.png",
      "sortOrder": 1,
      "items": [
        {
          "id": "item-001",
          "name": "标准证件照",
          "description": "1寸、2寸证件照",
          "price": 88.00,
          "duration": 60
        }
      ]
    }
  ]
}
```

**验证方法:**
```bash
# curl测试
curl -X GET "http://localhost:8080/api/v1/services/categories?includeItems=true" \
  -H "Content-Type: application/json"

# 预期: 返回按排序的分类列表，包含服务项目
```

#### 2.2 创建预约
```http
POST /api/v1/services/booking
```

**技术细节:**
- 需要用户JWT认证
- 预约时间冲突检测
- 自动生成预约号
- 发送预约确认通知
- 支持事务回滚

**请求头:**
```
Authorization: Bearer <user_jwt_token>
Content-Type: application/json
```

**请求体:**
```json
{
  "serviceItemId": "item-001",
  "appointmentTime": "2024-12-20T14:00:00Z",
  "duration": 60,
  "customerName": "张三",
  "customerPhone": "13800138000",
  "peopleCount": 1,
  "notes": "需要白底证件照"
}
```

**响应示例:**
```json
{
  "success": true,
  "data": {
    "appointmentNo": "APT20241220001",
    "id": "apt-001",
    "status": "pending",
    "totalAmount": 88.00,
    "appointmentTime": "2024-12-20T14:00:00Z"
  }
}
```

**验证方法:**
```bash
# curl测试
curl -X POST "http://localhost:8080/api/v1/services/booking" \
  -H "Authorization: Bearer <user_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceItemId": "item-001",
    "appointmentTime": "2024-12-25T14:00:00Z",
    "customerName": "测试用户",
    "customerPhone": "13800138000"
  }'

# 预期: 返回预约成功信息，包含预约号
```

### 3. 用户认证API

#### 3.1 小红书登录
```http
POST /api/v1/auth/login
```

**技术细节:**
- 集成小红书OpenID认证
- JWT Token有效期24小时
- Refresh Token有效期7天
- 自动创建用户记录
- 记录登录日志

**请求体:**
```json
{
  "code": "小红书授权码",
  "userInfo": {
    "nickName": "用户昵称",
    "avatarUrl": "头像URL"
  }
}
```

**响应示例:**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "refresh_token_string",
    "expiresIn": 86400,
    "user": {
      "id": "user-001",
      "nickName": "用户昵称",
      "avatarUrl": "头像URL"
    }
  }
}
```

**验证方法:**
```bash
# curl测试 (需要真实的小红书授权码)
curl -X POST "http://localhost:8080/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "test_auth_code",
    "userInfo": {
      "nickName": "测试用户",
      "avatarUrl": "https://example.com/avatar.jpg"
    }
  }'

# 预期: 返回JWT token和用户信息
```

### 4. 管理端API

#### 4.1 管理员登录
```http
POST /api/v1/admin/login
```

**技术细节:**
- 用户名密码认证
- 密码BCrypt加密验证
- JWT Token有效期8小时
- 记录管理员操作日志
- 支持多管理员账户

**请求体:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**验证方法:**
```bash
# curl测试
curl -X POST "http://localhost:8080/api/v1/admin/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'

# 预期: 返回管理员JWT token
```

### 5. 管理端完整API

#### 5.1 数据概览API
```http
GET /api/v1/admin/dashboard/overview
```

**技术细节:**
- 需要管理员JWT认证
- 返回今日/本月统计数据
- 支持缓存，缓存时间5分钟

**响应示例:**
```json
{
  "success": true,
  "data": {
    "todayOrders": 12,
    "pendingAppointments": 5,
    "monthlyRevenue": 8888.00,
    "totalCustomers": 156,
    "activeUsers": 89,
    "feedbackCount": 2
  }
}
```

#### 5.2 店铺管理API

##### 5.2.1 更新店铺基本信息
```http
PUT /api/v1/admin/shop/info
```

**请求体:**
```json
{
  "name": "蔓莎公主摄影工作室",
  "address": "北京市朝阳区XX路XX号",
  "guide": "地铁1号线XX站A出口步行5分钟",
  "parking": "门口免费停车位10个",
  "businessHours": "09:00-21:00",
  "tags": ["写真", "证件照", "全家福"],
  "coordinates": {
    "latitude": 39.9042,
    "longitude": 116.4074
  }
}
```

##### 5.2.2 上传轮播图片
```http
POST /api/v1/admin/shop/images
```

**技术细节:**
- multipart/form-data格式
- 支持批量上传
- 自动压缩和生成缩略图

##### 5.2.3 删除轮播图片
```http
DELETE /api/v1/admin/shop/images/{imageId}
```

##### 5.2.4 更新店铺公告
```http
PUT /api/v1/admin/shop/notice
```

**请求体:**
```json
{
  "content": "欢迎来到蔓莎公主摄影工作室！营业时间：9:00-21:00"
}
```

#### 5.3 服务管理API

##### 5.3.1 获取服务分类列表 (管理端)
```http
GET /api/v1/admin/services/categories
```

**技术细节:**
- 返回所有分类，包括未启用的
- 包含每个分类下的服务项目数量

##### 5.3.2 创建服务分类
```http
POST /api/v1/admin/services/categories
```

**请求体:**
```json
{
  "name": "证件照",
  "description": "专业证件照拍摄服务",
  "iconUrl": "https://example.com/icon.png",
  "sortOrder": 1
}
```

##### 5.3.3 更新服务分类
```http
PUT /api/v1/admin/services/categories/{id}
```

##### 5.3.4 删除服务分类
```http
DELETE /api/v1/admin/services/categories/{id}
```

##### 5.3.5 获取服务项目列表 (管理端)
```http
GET /api/v1/admin/services/items
```

**查询参数:**
- `categoryId`: 分类ID筛选
- `isActive`: 是否启用筛选

##### 5.3.6 创建服务项目
```http
POST /api/v1/admin/services/items
```

**请求体:**
```json
{
  "categoryId": "cat-001",
  "name": "标准证件照",
  "description": "1寸、2寸证件照拍摄",
  "price": 88.00,
  "originalPrice": 128.00,
  "duration": 60,
  "imageUrl": "https://example.com/service.jpg",
  "validTime": "周一至周五"
}
```

##### 5.3.7 更新服务项目
```http
PUT /api/v1/admin/services/items/{id}
```

##### 5.3.8 删除服务项目
```http
DELETE /api/v1/admin/services/items/{id}
```

#### 5.4 订单管理API

##### 5.4.1 获取订单列表 (管理端)
```http
GET /api/v1/admin/orders
```

**技术细节:**
- 需要管理员JWT认证
- 支持分页查询
- 支持多条件筛选
- 支持关键词搜索

**查询参数:**
- `page`: 页码 (默认1)
- `size`: 每页大小 (默认20)
- `status`: 订单状态筛选
- `startDate`: 开始日期
- `endDate`: 结束日期
- `keyword`: 搜索关键词 (订单号/客户姓名/手机号)

**响应示例:**
```json
{
  "success": true,
  "data": {
    "records": [
      {
        "id": "order-001",
        "orderNo": "ORD20241220001",
        "customerName": "张三",
        "customerPhone": "138****8000",
        "serviceItems": [
          {
            "name": "标准证件照",
            "price": 88.00,
            "quantity": 1
          }
        ],
        "totalAmount": 88.00,
        "status": "paid",
        "createdAt": "2024-12-20T10:30:00Z"
      }
    ],
    "total": 100,
    "current": 1,
    "size": 20
  }
}
```

##### 5.4.2 获取订单详情 (管理端)
```http
GET /api/v1/admin/orders/{id}
```

##### 5.4.3 更新订单状态
```http
PUT /api/v1/admin/orders/{id}/status
```

**请求体:**
```json
{
  "status": "confirmed",
  "notes": "订单已确认，请按时到店"
}
```

##### 5.4.4 订单统计
```http
GET /api/v1/admin/orders/statistics
```

**查询参数:**
- `period`: 统计周期 (today/week/month/quarter/year)

#### 5.5 预约管理API

##### 5.5.1 获取预约列表 (管理端)
```http
GET /api/v1/admin/appointments
```

**查询参数:**
- `page`: 页码
- `size`: 每页大小
- `status`: 预约状态
- `date`: 指定日期
- `startDate`: 开始日期
- `endDate`: 结束日期

##### 5.5.2 获取预约详情 (管理端)
```http
GET /api/v1/admin/appointments/{id}
```

##### 5.5.3 更新预约状态
```http
PUT /api/v1/admin/appointments/{id}/status
```

**请求体:**
```json
{
  "status": "confirmed",
  "notes": "预约已确认"
}
```

##### 5.5.4 获取预约日历数据
```http
GET /api/v1/admin/appointments/calendar
```

**查询参数:**
- `year`: 年份
- `month`: 月份

**响应示例:**
```json
{
  "success": true,
  "data": {
    "2024-12-20": [
      {
        "id": "apt-001",
        "time": "14:00",
        "customerName": "张三",
        "serviceType": "证件照",
        "status": "confirmed"
      }
    ],
    "2024-12-21": [
      {
        "id": "apt-002", 
        "time": "10:00",
        "customerName": "李四",
        "serviceType": "个人写真",
        "status": "pending"
      }
    ]
  }
}
```

#### 5.6 客户管理API

##### 5.6.1 获取客户列表
```http
GET /api/v1/admin/customers
```

**查询参数:**
- `page`: 页码
- `size`: 每页大小
- `keyword`: 搜索关键词

##### 5.6.2 获取客户详情
```http
GET /api/v1/admin/customers/{id}
```

**响应包含:**
- 客户基本信息
- 订单历史
- 预约记录
- 消费统计

#### 5.7 反馈管理API

##### 5.7.1 获取反馈列表
```http
GET /api/v1/admin/feedback
```

**查询参数:**
- `page`: 页码
- `size`: 每页大小
- `status`: 处理状态
- `type`: 反馈类型

##### 5.7.2 回复反馈
```http
PUT /api/v1/admin/feedback/{id}/reply
```

**请求体:**
```json
{
  "reply": "感谢您的反馈，我们会持续改进服务质量",
  "status": "resolved"
}
```

#### 5.8 统计报表API

##### 5.8.1 收入统计
```http
GET /api/v1/admin/statistics/revenue
```

**查询参数:**
- `period`: 统计周期 (week/month/quarter/year)
- `startDate`: 开始日期
- `endDate`: 结束日期

##### 5.8.2 客户分析
```http
GET /api/v1/admin/statistics/customers
```

##### 5.8.3 服务项目统计
```http
GET /api/v1/admin/statistics/services
```

**验证方法:**
```bash
# 管理端API测试脚本
#!/bin/bash

# 1. 管理员登录
ADMIN_TOKEN=$(curl -s -X POST "http://localhost:8080/api/v1/admin/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r '.data.accessToken')

# 2. 获取数据概览
curl -X GET "http://localhost:8080/api/v1/admin/dashboard/overview" \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 3. 获取订单列表
curl -X GET "http://localhost:8080/api/v1/admin/orders?page=1&size=10" \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 4. 更新店铺信息
curl -X PUT "http://localhost:8080/api/v1/admin/shop/info" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"测试店铺名称更新"}'
```

### 5. 支付API

#### 5.1 创建支付订单
```http
POST /api/v1/payment/create
```

**技术细节:**
- 需要用户JWT认证
- 集成聚合支付(Ping++/BeeCloud)
- 支持微信支付、支付宝
- 生成唯一支付流水号
- 设置支付超时时间(30分钟)

**请求体:**
```json
{
  "orderId": "order-001",
  "amount": 88.00,
  "paymentMethod": "wechat",
  "subject": "证件照拍摄服务",
  "description": "标准证件照套餐"
}
```

**验证方法:**
```bash
# curl测试
curl -X POST "http://localhost:8080/api/v1/payment/create" \
  -H "Authorization: Bearer <user_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "test-order-001",
    "amount": 88.00,
    "paymentMethod": "wechat",
    "subject": "测试支付"
  }'

# 预期: 返回支付参数，用于调起支付
```

## API验证策略

### 1. 单元测试验证
每个API接口必须编写对应的JUnit测试：

```java
@SpringBootTest
@AutoConfigureMockMvc
class ShopControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    @DisplayName("获取店铺信息 - 成功")
    void getShopInfo_Success() throws Exception {
        mockMvc.perform(get("/api/v1/shop/info"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.name").exists())
            .andExpect(jsonPath("$.data.address").exists());
    }
    
    @Test
    @DisplayName("更新店铺信息 - 需要管理员权限")
    void updateShopInfo_RequireAdminAuth() throws Exception {
        mockMvc.perform(put("/api/v1/shop/info")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"测试店铺\"}"))
            .andExpect(status().isUnauthorized());
    }
}
```

### 2. 集成测试验证
使用TestContainers进行真实数据库集成测试：

```java
@SpringBootTest
@Testcontainers
class ShopIntegrationTest {
    
    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");
    
    @Test
    void shopInfoCRUD_Integration() {
        // 测试完整的CRUD流程
        // 1. 创建店铺信息
        // 2. 查询验证
        // 3. 更新信息
        // 4. 再次查询验证
    }
}
```

### 3. curl脚本验证
为每个API提供curl测试脚本：

```bash
#!/bin/bash
# api-test.sh - API接口验证脚本

BASE_URL="http://localhost:8080"
ADMIN_TOKEN=""
USER_TOKEN=""

# 1. 测试管理员登录
echo "测试管理员登录..."
ADMIN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/v1/admin/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}')

ADMIN_TOKEN=$(echo $ADMIN_RESPONSE | jq -r '.data.accessToken')
echo "管理员Token: $ADMIN_TOKEN"

# 2. 测试获取店铺信息
echo "测试获取店铺信息..."
curl -s -X GET "$BASE_URL/api/v1/shop/info" | jq '.'

# 3. 测试更新店铺信息
echo "测试更新店铺信息..."
curl -s -X PUT "$BASE_URL/api/v1/shop/info" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"测试更新店铺名称"}' | jq '.'

# 4. 验证更新结果
echo "验证更新结果..."
curl -s -X GET "$BASE_URL/api/v1/shop/info" | jq '.data.name'
```

### 4. 自动化API测试
使用Postman/Newman或REST Assured进行自动化测试：

```java
@Test
void apiWorkflow_EndToEnd() {
    // 1. 管理员登录获取token
    String adminToken = given()
        .contentType(ContentType.JSON)
        .body(new AdminLoginRequest("admin", "admin123"))
    .when()
        .post("/api/v1/admin/login")
    .then()
        .statusCode(200)
        .extract().path("data.accessToken");
    
    // 2. 更新店铺信息
    given()
        .header("Authorization", "Bearer " + adminToken)
        .contentType(ContentType.JSON)
        .body(new ShopUpdateRequest("新店铺名称"))
    .when()
        .put("/api/v1/shop/info")
    .then()
        .statusCode(200);
    
    // 3. 验证更新结果
    given()
    .when()
        .get("/api/v1/shop/info")
    .then()
        .statusCode(200)
        .body("data.name", equalTo("新店铺名称"));
}
```

## 数据模型

### 核心数据实体

```typescript
// 店铺信息
interface Shop {
  id: string;
  name: string;
  tags: string[];
  address: string;
  guide: string;
  parking: string;
  coordinates: {
    latitude: number;
    longitude: number;
  };
  notice: string;
  businessHours: string;
  images: string[];
  createdAt: Date;
  updatedAt: Date;
}

// 用户信息
interface User {
  id: string;
  openId: string;
  nickName: string;
  avatarUrl: string;
  phone?: string;
  createdAt: Date;
  updatedAt: Date;
}

// 订单信息
interface Order {
  id: string;
  userId: string;
  shopId: string;
  items: OrderItem[];
  totalAmount: number;
  status: 'pending' | 'confirmed' | 'completed' | 'cancelled';
  createdAt: Date;
  updatedAt: Date;
}

// 预约信息
interface Appointment {
  id: string;
  userId: string;
  shopId: string;
  serviceType: string;
  appointmentTime: Date;
  status: 'pending' | 'confirmed' | 'completed' | 'cancelled';
  notes?: string;
  createdAt: Date;
  updatedAt: Date;
}

// 服务分类
interface ServiceCategory {
  id: string;
  name: string;
  description: string;
  icon: string;
  items: ServiceItem[];
  sortOrder: number;
}

// 优惠信息
interface Discount {
  id: string;
  title: string;
  description: string;
  discountType: 'percentage' | 'fixed';
  discountValue: number;
  validFrom: Date;
  validTo: Date;
  isActive: boolean;
}
```

### 数据库设计

**重要说明**: 当前数据库设计使用BIGINT AUTO_INCREMENT主键，但实体类使用String UUID。需要统一ID类型以确保一致性。

```sql
-- 店铺表 (当前实现)
CREATE TABLE shops (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  name VARCHAR(100) NOT NULL COMMENT '店铺名称',
  tags JSON COMMENT '拍摄标签',
  address TEXT COMMENT '店铺地址',
  guide TEXT COMMENT '到店指引',
  parking TEXT COMMENT '停车信息',
  latitude DECIMAL(10, 8) COMMENT '纬度',
  longitude DECIMAL(11, 8) COMMENT '经度',
  notice TEXT COMMENT '店铺公告',
  business_hours VARCHAR(200) COMMENT '营业时间',
  images JSON COMMENT '轮播图片URLs',
  deleted_at TIMESTAMP NULL COMMENT '软删除时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  updated_by BIGINT COMMENT '更新人ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺信息表';

-- 用户表 (当前实现)
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  xhs_open_id VARCHAR(100) UNIQUE NOT NULL COMMENT '小红书openId',
  nick_name VARCHAR(50) COMMENT '用户昵称',
  avatar_url TEXT COMMENT '头像URL',
  phone VARCHAR(20) COMMENT '手机号',
  deleted_at TIMESTAMP NULL COMMENT '软删除时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  created_by BIGINT COMMENT '创建人ID',
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  updated_by BIGINT COMMENT '更新人ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 服务分类表
CREATE TABLE service_categories (
  id VARCHAR(36) PRIMARY KEY,
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  description TEXT COMMENT '分类描述',
  icon_url VARCHAR(200) COMMENT '图标URL',
  sort_order INT DEFAULT 0 COMMENT '排序',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务分类表';

-- 服务项目表
CREATE TABLE service_items (
  id VARCHAR(36) PRIMARY KEY,
  category_id VARCHAR(36) NOT NULL COMMENT '分类ID',
  name VARCHAR(100) NOT NULL COMMENT '服务名称',
  description TEXT COMMENT '服务描述',
  price DECIMAL(10, 2) NOT NULL COMMENT '价格',
  duration INT COMMENT '服务时长(分钟)',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES service_categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目表';

-- 订单表
CREATE TABLE orders (
  id VARCHAR(36) PRIMARY KEY,
  order_no VARCHAR(32) UNIQUE NOT NULL COMMENT '订单号',
  user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
  shop_id VARCHAR(36) NOT NULL COMMENT '店铺ID',
  service_items JSON NOT NULL COMMENT '服务项目详情',
  total_amount DECIMAL(10, 2) NOT NULL COMMENT '订单总金额',
  paid_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '已支付金额',
  status ENUM('pending', 'paid', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '订单状态',
  payment_method VARCHAR(20) COMMENT '支付方式',
  payment_time TIMESTAMP NULL COMMENT '支付时间',
  notes TEXT COMMENT '订单备注',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (shop_id) REFERENCES shops(id),
  INDEX idx_order_no (order_no),
  INDEX idx_user_id (user_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 预约表
CREATE TABLE appointments (
  id VARCHAR(36) PRIMARY KEY,
  appointment_no VARCHAR(32) UNIQUE NOT NULL COMMENT '预约号',
  user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
  shop_id VARCHAR(36) NOT NULL COMMENT '店铺ID',
  order_id VARCHAR(36) COMMENT '关联订单ID',
  service_type VARCHAR(50) NOT NULL COMMENT '服务类型',
  appointment_time DATETIME NOT NULL COMMENT '预约时间',
  duration INT DEFAULT 60 COMMENT '预约时长(分钟)',
  status ENUM('pending', 'confirmed', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '预约状态',
  customer_name VARCHAR(50) COMMENT '客户姓名',
  customer_phone VARCHAR(20) COMMENT '客户手机',
  notes TEXT COMMENT '预约备注',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (shop_id) REFERENCES shops(id),
  FOREIGN KEY (order_id) REFERENCES orders(id),
  INDEX idx_appointment_no (appointment_no),
  INDEX idx_user_id (user_id),
  INDEX idx_appointment_time (appointment_time),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 优惠活动表
CREATE TABLE discounts (
  id VARCHAR(36) PRIMARY KEY,
  title VARCHAR(100) NOT NULL COMMENT '活动标题',
  description TEXT COMMENT '活动描述',
  discount_type ENUM('percentage', 'fixed', 'gift') NOT NULL COMMENT '优惠类型',
  discount_value DECIMAL(10, 2) NOT NULL COMMENT '优惠值',
  min_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '最低消费金额',
  valid_from DATETIME NOT NULL COMMENT '生效时间',
  valid_to DATETIME NOT NULL COMMENT '失效时间',
  usage_limit INT DEFAULT 0 COMMENT '使用次数限制(0为无限制)',
  used_count INT DEFAULT 0 COMMENT '已使用次数',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠活动表';

-- 用户反馈表
CREATE TABLE user_feedback (
  id VARCHAR(36) PRIMARY KEY,
  user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
  type ENUM('complaint', 'suggestion', 'praise', 'other') NOT NULL COMMENT '反馈类型',
  content TEXT NOT NULL COMMENT '反馈内容',
  contact_info VARCHAR(100) COMMENT '联系方式',
  status ENUM('pending', 'processing', 'resolved', 'closed') DEFAULT 'pending' COMMENT '处理状态',
  admin_reply TEXT COMMENT '管理员回复',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_user_id (user_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- 支付记录表
CREATE TABLE payment_records (
  id VARCHAR(36) PRIMARY KEY,
  order_id VARCHAR(36) NOT NULL COMMENT '订单ID',
  payment_no VARCHAR(64) UNIQUE NOT NULL COMMENT '支付流水号',
  third_party_no VARCHAR(64) COMMENT '第三方支付流水号',
  payment_method ENUM('wechat', 'alipay') NOT NULL COMMENT '支付方式',
  amount DECIMAL(10, 2) NOT NULL COMMENT '支付金额',
  status ENUM('pending', 'success', 'failed', 'refunded') DEFAULT 'pending' COMMENT '支付状态',
  paid_at TIMESTAMP NULL COMMENT '支付完成时间',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (order_id) REFERENCES orders(id),
  INDEX idx_order_id (order_id),
  INDEX idx_payment_no (payment_no),
  INDEX idx_third_party_no (third_party_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';
```


## 正确性属性

*属性是指在系统所有有效执行过程中都应该保持为真的特征或行为——本质上是关于系统应该做什么的形式化陈述。属性是人类可读规范和机器可验证正确性保证之间的桥梁。*

### 属性反思

在分析所有可测试的验收标准后，我识别出以下可能的冗余：
- 属性5.5和属性9.1都涉及数据同步，可以合并为一个更全面的双向同步属性
- 多个导航相关属性(2.2, 6.1, 6.2, 6.3)可以合并为一个通用的页面导航属性

经过反思，我将保留独立的属性以确保每个具体场景都有明确的验证点。

### 数据展示属性

**属性 1: 轮播图自动播放**
*对于任何*包含多张图片的图片数组，轮播组件应该能够自动循环播放所有图片
**验证需求: 1.2**

**属性 2: 店铺卡片完整性**
*对于任何*店铺数据对象，店铺卡片组件渲染后应该包含店家名称、拍摄标签、地址和到店指引所有必需字段
**验证需求: 1.3**

**属性 3: 店铺公告显示**
*对于任何*店铺公告数据，公告组件应该正确显示公告内容和营业时间信息
**验证需求: 1.5**

**属性 4: 商品分类组织**
*对于任何*商品分类数据集，分类页面应该按照类别正确组织和显示所有商品项
**验证需求: 2.3**

**属性 5: 订单数据展示**
*对于任何*用户的订单数据集，订单页面应该显示所有订单记录及其当前状态信息
**验证需求: 3.3**

**属性 6: 预约数据展示**
*对于任何*用户的预约数据集，预约页面应该显示所有预约记录及其管理功能
**验证需求: 3.4**

### 数据管理属性

**属性 7: 图片上传同步**
*对于任何*在后台上传的图片集合，用户端应该能够获取并显示相同的图片内容
**验证需求: 4.2**

**属性 8: 店铺信息更新一致性**
*对于任何*店铺信息字段的修改操作，修改后查询该字段应该返回更新后的值
**验证需求: 4.3**

**属性 9: 公告实时更新**
*对于任何*店铺公告的编辑操作，用户端查询公告应该立即获取最新内容
**验证需求: 4.4**

**属性 10: 服务配置生效**
*对于任何*服务项目的配置修改，用户端访问该服务应该反映最新的配置状态
**验证需求: 4.5**

**属性 11: 订单管理完整性**
*对于任何*订单数据集，后台管理系统应该显示所有订单的详细信息和当前状态
**验证需求: 5.1**

**属性 12: 预约状态变更**
*对于任何*预约记录的状态修改操作（确认、修改、取消），预约记录的状态应该正确更新为目标状态
**验证需求: 5.2**

**属性 13: 反馈内容展示**
*对于任何*用户提交的反馈数据，后台管理系统应该完整显示反馈内容和提交信息
**验证需求: 5.3**

**属性 14: 客户信息可访问性**
*对于任何*有效的客户记录，后台管理系统应该能够提供该客户的联系方式和沟通历史
**验证需求: 5.4**

**属性 15: 双向数据同步**
*对于任何*在管理端或用户端的数据修改操作，另一端查询相同数据应该获取到更新后的值
**验证需求: 5.5, 9.1**

### 导航和交互属性

**属性 16: 服务导航跳转**
*对于任何*服务导航项的点击操作，系统应该跳转到该服务对应的正确页面路径
**验证需求: 2.2**

**属性 17: 页面导航状态保持**
*对于任何*页面跳转操作，目标页面应该正确接收并保持传递的导航状态和参数
**验证需求: 6.1**

**属性 18: 底部导航切换**
*对于任何*底部导航项的点击操作，系统应该切换到对应的主页面并更新导航高亮状态
**验证需求: 6.2**

**属性 19: 页面返回功能**
*对于任何*详情页面，应该提供返回功能且返回操作应该导航到正确的上级页面
**验证需求: 6.3**

**属性 20: 页面数据传递**
*对于任何*页面跳转操作，目标页面应该能够正确接收和使用源页面传递的数据
**验证需求: 6.4**

**属性 21: 授权流程引导**
*对于任何*需要授权的页面访问，未授权用户应该被引导到登录或授权流程
**验证需求: 6.5**

### UI一致性属性

**属性 22: 页面标题一致性**
*对于任何*页面，应该提供统一格式的头部导航和与页面功能匹配的标题
**验证需求: 7.3**

**属性 23: 操作反馈完整性**
*对于任何*关键操作（删除、提交、取消），系统应该提供确认弹窗或操作结果反馈
**验证需求: 7.4**

**属性 24: 页面栈管理**
*对于任何*页面导航序列，系统应该正确维护页面栈并支持前进后退操作
**验证需求: 7.5**

### 安全和数据完整性属性

**属性 25: 用户身份验证**
*对于任何*需要用户身份的操作，系统应该验证用户的有效登录状态和身份令牌
**验证需求: 8.5**

**属性 26: 订单提交同步**
*对于任何*用户提交的订单或预约，后台管理系统应该能够立即查询到该记录
**验证需求: 9.2**

**属性 27: 并发操作一致性**
*对于任何*并发的数据修改操作，最终数据状态应该保持一致性不出现数据丢失或冲突
**验证需求: 9.3**

**属性 28: 数据传输安全**
*对于任何*客户端和服务端之间的数据传输，应该使用HTTPS协议进行加密传输
**验证需求: 9.5**

## 错误处理

### 错误分类

**1. 网络错误**
- 请求超时: 显示友好提示，提供重试选项
- 网络断开: 启用离线模式，缓存用户操作
- 服务器错误(5xx): 显示错误信息，记录错误日志

**2. 业务错误**
- 数据验证失败: 显示具体验证错误信息
- 权限不足: 引导用户登录或申请权限
- 资源不存在: 显示404页面，提供返回选项

**3. 客户端错误**
- 页面加载失败: 提供刷新选项
- 组件渲染错误: 降级显示，不影响其他功能
- 本地存储失败: 提示用户清理缓存

### 错误处理策略

```typescript
// 统一错误处理器
class ErrorHandler {
  static handle(error: AppError): void {
    switch (error.type) {
      case 'NETWORK_ERROR':
        this.handleNetworkError(error);
        break;
      case 'BUSINESS_ERROR':
        this.handleBusinessError(error);
        break;
      case 'CLIENT_ERROR':
        this.handleClientError(error);
        break;
      default:
        this.handleUnknownError(error);
    }
  }

  static handleNetworkError(error: NetworkError): void {
    if (error.code === 'TIMEOUT') {
      showToast('请求超时，请重试');
      // 提供重试机制
    } else if (error.code === 'OFFLINE') {
      // 启用离线模式
      enableOfflineMode();
    }
  }

  static handleBusinessError(error: BusinessError): void {
    showModal({
      title: '操作失败',
      content: error.message,
      confirmText: '知道了'
    });
  }
}
```

### 降级策略

**1. 图片加载失败**
- 显示默认占位图
- 提供重新加载选项

**2. API调用失败**
- 使用缓存数据
- 显示部分可用功能

**3. 第三方服务不可用**
- 高德地图失败: 显示文字地址，禁用导航功能
- 微信登录失败: 提供游客模式浏览

## 测试策略

### 测试框架选择

**单元测试:**
- 小程序端: 小红书小程序测试框架
- 后端: JUnit 5 + Spring Boot Test + Testcontainers
- 管理端: Vitest + Vue Test Utils

**属性测试:**
- Java: jqwik (Property-Based Testing for Java)
- 配置: 每个属性测试运行至少100次迭代

### 测试覆盖范围

**1. 单元测试**
- API接口测试: 测试所有API端点的请求和响应
- 组件测试: 测试UI组件的渲染和交互
- 工具函数测试: 测试数据处理和格式化函数
- 数据模型测试: 测试数据验证和转换逻辑

**2. 属性测试**
- 每个正确性属性必须对应一个属性测试
- 每个属性测试必须标注对应的属性编号
- 标注格式: `// Feature: xiaohongshu-miniprogram, Property X: [属性描述]`
- 属性测试应该生成随机测试数据验证通用规则

**3. 集成测试**
- 端到端用户流程测试
- API集成测试
- 数据同步测试

### 测试数据生成

```java
// 使用jqwik生成测试数据
import net.jqwik.api.*;

// 店铺数据生成器
@Provide
Arbitrary<Shop> shopArbitrary() {
    return Combinators.combine(
        Arbitraries.strings().withCharRange('a', 'z').ofMinLength(1).ofMaxLength(100),
        Arbitraries.of("写真", "证件照", "全家福", "情侣照").list().ofMaxSize(5),
        Arbitraries.strings().ofMinLength(10).ofMaxLength(200),
        Arbitraries.doubles().between(-90.0, 90.0),
        Arbitraries.doubles().between(-180.0, 180.0)
    ).as((name, tags, address, lat, lng) -> 
        Shop.builder()
            .name(name)
            .tags(tags)
            .address(address)
            .latitude(lat)
            .longitude(lng)
            .build()
    );
}

// 订单数据生成器
@Provide
Arbitrary<Order> orderArbitrary() {
    return Combinators.combine(
        Arbitraries.strings().withCharRange('A', 'Z').ofLength(8),
        Arbitraries.bigDecimals().between(BigDecimal.ZERO, new BigDecimal("10000")),
        Arbitraries.of(OrderStatus.values())
    ).as((orderNo, amount, status) ->
        Order.builder()
            .orderNo(orderNo)
            .totalAmount(amount)
            .status(status)
            .build()
    );
}
```

### 测试标注要求

所有属性测试必须包含以下标注:
```java
// Feature: xiaohongshu-miniprogram, Property 1: 轮播图自动播放
@Property(tries = 100)
@Label("轮播图自动播放")
void carouselShouldAutoPlayAllImages(@ForAll("imageListArbitrary") List<String> images) {
    // 测试逻辑
    assumeThat(images.size()).isGreaterThan(1);
    
    CarouselComponent carousel = new CarouselComponent(images);
    carousel.startAutoPlay();
    
    // 验证所有图片都会被播放
    assertThat(carousel.getAllPlayedImages()).containsExactlyElementsOf(images);
}
```

## 页面路由设计

### 小程序页面结构

```
pages/
├── index/              # 首页（店铺展示）
├── discount/           # 优惠折扣页
├── category/           # 商品分类页
├── booking/            # 预约服务页
├── merchant/           # 商家信息页
├── profile/            # 个人中心页
├── orders/             # 我的订单页
├── appointments/       # 我的预约页
├── feedback/           # 意见反馈页
└── agreement/          # 用户服务协议页
```

### 路由配置

```json
{
  "pages": [
    "pages/index/index",
    "pages/discount/discount",
    "pages/category/category",
    "pages/booking/booking",
    "pages/merchant/merchant",
    "pages/profile/profile",
    "pages/orders/orders",
    "pages/appointments/appointments",
    "pages/feedback/feedback",
    "pages/agreement/agreement"
  ],
  "tabBar": {
    "list": [
      {
        "pagePath": "pages/index/index",
        "text": "店铺"
      },
      {
        "pagePath": "pages/profile/profile",
        "text": "我的"
      }
    ]
  }
}
```

### 页面跳转逻辑

```typescript
// 导航工具类
class Navigator {
  // 跳转到服务页面
  static navigateToService(serviceType: string): void {
    const routeMap = {
      'discount': '/pages/discount/discount',
      'category': '/pages/category/category',
      'booking': '/pages/booking/booking',
      'merchant': '/pages/merchant/merchant'
    };
    
    wx.navigateTo({
      url: routeMap[serviceType]
    });
  }

  // 切换Tab页面
  static switchTab(tabName: string): void {
    const tabMap = {
      'index': '/pages/index/index',
      'profile': '/pages/profile/profile'
    };
    
    wx.switchTab({
      url: tabMap[tabName]
    });
  }

  // 带参数跳转
  static navigateWithParams(path: string, params: Record<string, any>): void {
    const query = Object.keys(params)
      .map(key => `${key}=${encodeURIComponent(params[key])}`)
      .join('&');
    
    wx.navigateTo({
      url: `${path}?${query}`
    });
  }
}
```

## 状态管理

### 全局状态设计

```typescript
// 全局应用状态
interface AppState {
  user: UserState;
  shop: ShopState;
  cart: CartState;
  ui: UIState;
}

interface UserState {
  isLoggedIn: boolean;
  userInfo: User | null;
  token: string | null;
}

interface ShopState {
  shopInfo: Shop | null;
  services: ServiceCategory[];
  discounts: Discount[];
}

interface UIState {
  loading: boolean;
  currentPage: string;
  navigationStack: string[];
}
```

### 状态管理实现

```typescript
// 简单的状态管理器
class StateManager {
  private state: AppState;
  private listeners: Map<string, Function[]>;

  constructor() {
    this.state = this.getInitialState();
    this.listeners = new Map();
  }

  getState(): AppState {
    return this.state;
  }

  setState(updates: Partial<AppState>): void {
    this.state = { ...this.state, ...updates };
    this.notifyListeners();
  }

  subscribe(key: string, callback: Function): void {
    if (!this.listeners.has(key)) {
      this.listeners.set(key, []);
    }
    this.listeners.get(key)!.push(callback);
  }

  private notifyListeners(): void {
    this.listeners.forEach((callbacks) => {
      callbacks.forEach(callback => callback(this.state));
    });
  }
}
```

## 性能优化

### 小程序性能优化

**1. 图片优化**
- 使用WebP格式
- 实现图片懒加载
- 压缩图片尺寸

**2. 代码优化**
- 按需加载页面和组件
- 减少setData调用频率
- 使用分包加载

**3. 缓存策略**
- 缓存店铺基本信息
- 缓存用户常访问的数据
- 设置合理的缓存过期时间

### 后端性能优化

**1. 数据库优化**
- 添加适当的索引
- 使用连接池
- 实现查询缓存

**2. API优化**
- 实现接口限流
- 使用Redis缓存热点数据
- 实现分页查询

**3. 文件服务优化**
- 使用CDN加速图片访问
- 实现图片缩略图
- 压缩静态资源

## 部署架构

### 生产环境部署

```yaml
# docker-compose.yml
version: '3.8'
services:
  shop-api:
    build: 
      context: .
      dockerfile: Dockerfile
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/shop_db?useSSL=false&serverTimezone=Asia/Shanghai
      - SPRING_DATASOURCE_USERNAME=root
      - SPRING_DATASOURCE_PASSWORD=${DB_PASSWORD}
    depends_on:
      - mysql
    volumes:
      - ./uploads:/app/uploads  # 本地文件存储映射
      - ./logs:/app/logs        # 日志文件映射

  mysql:
    image: mysql:8.0
    ports:
      - "3306:3306"
    volumes:
      - ./mysql-data:/var/lib/mysql  # 数据库数据本地映射
      - ./mysql-init:/docker-entrypoint-initdb.d  # 初始化脚本
    environment:
      - MYSQL_ROOT_PASSWORD=${DB_PASSWORD}
      - MYSQL_DATABASE=shop_db
      - MYSQL_CHARACTER_SET_SERVER=utf8mb4
      - MYSQL_COLLATION_SERVER=utf8mb4_unicode_ci

  admin-web:
    build:
      context: ./admin-web
      dockerfile: Dockerfile
    ports:
      - "80:80"
    depends_on:
      - shop-api
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf

volumes:
  mysql-data:
    driver: local
```

### 文件存储策略优化方案

#### 核心思路
将图片存储到数据库记录相对路径，通过脚本同步到小程序代码库，避免OSS成本并提升响应速度。

#### 存储架构设计

**1. 数据库存储结构**
```sql
-- 图片资源表
CREATE TABLE image_resources (
  id VARCHAR(36) PRIMARY KEY,
  category ENUM('shop_carousel', 'shop_logo', 'service_icon', 'service_image', 'user_avatar') NOT NULL COMMENT '图片类别',
  relative_path VARCHAR(500) NOT NULL COMMENT '小程序中的相对路径',
  original_name VARCHAR(200) COMMENT '原始文件名',
  file_size BIGINT COMMENT '文件大小(字节)',
  mime_type VARCHAR(50) COMMENT '文件类型',
  upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  sync_status ENUM('pending', 'synced', 'failed') DEFAULT 'pending' COMMENT '同步状态',
  sync_time TIMESTAMP NULL COMMENT '同步时间',
  is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_category (category),
  INDEX idx_sync_status (sync_status),
  INDEX idx_relative_path (relative_path)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图片资源表';
```

**2. 图片分类和路径规则**
```javascript
// 图片分类和路径映射
const IMAGE_CATEGORIES = {
  shop_carousel: {
    path: 'images/shop/carousel/',
    maxSize: '2MB',
    maxCount: 10,
    formats: ['jpg', 'png', 'webp']
  },
  shop_logo: {
    path: 'images/shop/logo/',
    maxSize: '500KB', 
    maxCount: 1,
    formats: ['jpg', 'png']
  },
  service_icon: {
    path: 'images/services/icons/',
    maxSize: '200KB',
    maxCount: 50,
    formats: ['png', 'svg']
  },
  service_image: {
    path: 'images/services/photos/',
    maxSize: '1MB',
    maxCount: 100,
    formats: ['jpg', 'png', 'webp']
  },
  user_avatar: {
    path: 'images/users/avatars/',
    maxSize: '300KB',
    maxCount: 1000,
    formats: ['jpg', 'png']
  }
};
```

#### 存储流程设计

**1. 图片上传流程**
```mermaid
graph TD
    A[管理员上传图片] --> B[服务端接收文件]
    B --> C[文件格式和大小验证]
    C --> D[生成唯一文件名]
    D --> E[压缩和优化图片]
    E --> F[存储到临时目录]
    F --> G[保存记录到数据库]
    G --> H[返回相对路径给前端]
    H --> I[标记为待同步状态]
```

**2. 图片同步脚本**
```bash
#!/bin/bash
# sync-images.sh - 图片同步脚本

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MINIPROGRAM_DIR="/path/to/miniprogram"
TEMP_DIR="/tmp/image_sync"
DB_HOST="localhost"
DB_NAME="photography_shop"
DB_USER="root"

# 1. 查询待同步的图片
echo "查询待同步图片..."
mysql -h$DB_HOST -u$DB_USER -p$DB_PASS $DB_NAME -e "
SELECT id, category, relative_path, original_name 
FROM image_resources 
WHERE sync_status = 'pending' 
ORDER BY upload_time ASC
" > $TEMP_DIR/pending_images.txt

# 2. 检查小程序代码库大小
current_size=$(du -sm $MINIPROGRAM_DIR | cut -f1)
max_size=20  # 小红书小程序最大20MB限制

if [ $current_size -gt $max_size ]; then
    echo "警告: 代码库大小已接近限制 ($current_size MB / $max_size MB)"
    # 清理旧图片或压缩现有图片
    ./cleanup-old-images.sh
fi

# 3. 同步图片文件
while IFS=$'\t' read -r id category relative_path original_name; do
    source_file="/app/uploads/temp/$original_name"
    target_file="$MINIPROGRAM_DIR/$relative_path"
    
    # 创建目标目录
    mkdir -p "$(dirname "$target_file")"
    
    # 复制文件
    if cp "$source_file" "$target_file"; then
        echo "同步成功: $relative_path"
        # 更新数据库状态
        mysql -h$DB_HOST -u$DB_USER -p$DB_PASS $DB_NAME -e "
        UPDATE image_resources 
        SET sync_status = 'synced', sync_time = NOW() 
        WHERE id = '$id'
        "
        # 删除临时文件
        rm "$source_file"
    else
        echo "同步失败: $relative_path"
        mysql -h$DB_HOST -u$DB_USER -p$DB_PASS $DB_NAME -e "
        UPDATE image_resources 
        SET sync_status = 'failed' 
        WHERE id = '$id'
        "
    fi
done < $TEMP_DIR/pending_images.txt
```

**3. 图片清理脚本**
```bash
#!/bin/bash
# cleanup-old-images.sh - 清理旧图片

# 1. 清理未使用的图片
mysql -h$DB_HOST -u$DB_USER -p$DB_PASS $DB_NAME -e "
SELECT relative_path FROM image_resources 
WHERE is_active = FALSE OR sync_time < DATE_SUB(NOW(), INTERVAL 30 DAY)
" | while read path; do
    if [ -f "$MINIPROGRAM_DIR/$path" ]; then
        rm "$MINIPROGRAM_DIR/$path"
        echo "删除旧图片: $path"
    fi
done

# 2. 压缩现有图片
find $MINIPROGRAM_DIR/images -name "*.jpg" -o -name "*.png" | while read file; do
    # 使用imagemagick压缩图片
    convert "$file" -quality 80 -resize 1200x1200\> "$file.tmp"
    mv "$file.tmp" "$file"
done
```

#### API接口更新

**1. 图片上传接口优化**
```http
POST /api/v1/admin/images/upload
```

**请求参数:**
- `file`: 图片文件
- `category`: 图片类别 (shop_carousel/service_icon等)
- `description`: 图片描述 (可选)

**响应示例:**
```json
{
  "success": true,
  "data": {
    "id": "img-001",
    "relativePath": "images/shop/carousel/20241220_001.jpg",
    "category": "shop_carousel",
    "fileSize": 245760,
    "syncStatus": "pending"
  }
}
```

**2. 图片同步状态查询**
```http
GET /api/v1/admin/images/sync-status
```

**响应示例:**
```json
{
  "success": true,
  "data": {
    "pending": 5,
    "synced": 23,
    "failed": 1,
    "totalSize": "15.2MB",
    "sizeLimit": "20MB",
    "lastSyncTime": "2024-12-20T10:30:00Z"
  }
}
```

#### 小程序端使用

**1. 图片引用方式**
```javascript
// 小程序中直接使用相对路径
Page({
  data: {
    shopImages: [
      'images/shop/carousel/20241220_001.jpg',
      'images/shop/carousel/20241220_002.jpg'
    ]
  }
});
```

**2. 图片预加载**
```javascript
// 预加载关键图片
wx.preloadImages({
  urls: [
    'images/shop/logo/logo.png',
    'images/services/icons/photo.png'
  ]
});
```

#### 优势和限制

**✅ 优势:**
1. **零存储成本** - 无需OSS等云存储服务
2. **极快响应** - 图片直接打包在小程序中
3. **离线可用** - 无网络依赖
4. **简化架构** - 减少外部依赖

**⚠️ 限制和解决方案:**
1. **代码包大小限制 (20MB)**
   - 解决方案: 图片压缩 + 定期清理 + 分包策略
2. **更新频率限制**
   - 解决方案: 批量同步 + 定期发版
3. **图片质量平衡**
   - 解决方案: 智能压缩 + 多尺寸适配

#### 监控和告警

**1. 大小监控脚本**
```bash
#!/bin/bash
# monitor-size.sh - 代码包大小监控

current_size=$(du -sm $MINIPROGRAM_DIR | cut -f1)
warning_threshold=18  # 18MB警告阈值
critical_threshold=19 # 19MB严重阈值

if [ $current_size -gt $critical_threshold ]; then
    echo "严重警告: 代码包大小 $current_size MB，接近20MB限制！"
    # 发送告警通知
    curl -X POST "https://api.dingtalk.com/robot/send" \
         -H "Content-Type: application/json" \
         -d "{\"msgtype\":\"text\",\"text\":{\"content\":\"小程序代码包大小告警: ${current_size}MB\"}}"
elif [ $current_size -gt $warning_threshold ]; then
    echo "警告: 代码包大小 $current_size MB，建议清理"
fi
```

**2. 定时任务配置**
```bash
# crontab配置
# 每小时同步一次图片
0 * * * * /path/to/sync-images.sh

# 每天检查代码包大小
0 9 * * * /path/to/monitor-size.sh

# 每周清理一次旧图片
0 2 * * 0 /path/to/cleanup-old-images.sh
```

### 支付集成方案

**聚合支付选择标准:**
- 手续费率最低 (目标: <0.6%)
- 支持微信支付 + 支付宝
- 提供免费的基础服务
- 接入简单，文档完善

**推荐方案:**
1. **Ping++ 聚合支付** - 手续费0.6%，有免费额度
2. **BeeCloud** - 手续费0.6%，接入简单
3. **PayMax** - 手续费0.55%，适合小商户

```java
// 支付服务接口设计
@Service
public class PaymentService {
    
    @Value("${payment.provider:pingpp}")
    private String paymentProvider;
    
    public PaymentResult createPayment(PaymentRequest request) {
        switch (paymentProvider) {
            case "pingpp":
                return pingppPaymentService.createPayment(request);
            case "beecloud":
                return beecloudPaymentService.createPayment(request);
            default:
                throw new UnsupportedOperationException("不支持的支付方式");
        }
    }
}
```

### 监控和日志

**1. 应用监控**
- 使用Spring Boot Actuator健康检查
- 配置JVM监控和性能指标
- 监控API响应时间和错误率

**2. AOP日志记录系统**
- 使用Spring AOP实现统一日志记录
- 自动记录所有API请求和响应
- 图片二进制数据自动过滤，避免日志污染
- 支持敏感信息脱敏处理

**AOP日志切面设计:**
```java
@Aspect
@Component
@Slf4j
public class ApiLoggingAspect {
    
    @Pointcut("@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public void apiEndpoints() {}
    
    @Around("apiEndpoints()")
    public Object logApiCall(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        // 记录请求信息
        HttpServletRequest request = getCurrentRequest();
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        
        log.info("[{}] API请求开始 - {}#{} {} {}", 
                requestId, className, methodName, 
                request.getMethod(), request.getRequestURI());
        
        // 记录请求参数（过滤敏感信息）
        Object[] args = joinPoint.getArgs();
        String filteredArgs = filterSensitiveData(args);
        log.debug("[{}] 请求参数: {}", requestId, filteredArgs);
        
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录响应信息（过滤二进制数据）
            String filteredResult = filterBinaryData(result);
            log.info("[{}] API请求完成 - 耗时: {}ms, 响应: {}", 
                    requestId, duration, filteredResult);
            
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[{}] API请求异常 - 耗时: {}ms, 异常: {}", 
                     requestId, duration, e.getMessage(), e);
            throw e;
        }
    }
    
    private String filterSensitiveData(Object[] args) {
        // 过滤密码、token等敏感信息
        return Arrays.stream(args)
                .map(arg -> {
                    if (arg instanceof String && 
                        (arg.toString().contains("password") || 
                         arg.toString().contains("token"))) {
                        return "***FILTERED***";
                    }
                    return arg;
                })
                .collect(Collectors.toList())
                .toString();
    }
    
    private String filterBinaryData(Object result) {
        // 过滤图片二进制数据，避免日志污染
        if (result instanceof byte[]) {
            return String.format("Binary data (%d bytes)", ((byte[]) result).length);
        }
        if (result instanceof MultipartFile) {
            MultipartFile file = (MultipartFile) result;
            return String.format("File: %s (%d bytes)", 
                                file.getOriginalFilename(), file.getSize());
        }
        // 限制响应日志长度
        String resultStr = result.toString();
        return resultStr.length() > 1000 ? 
               resultStr.substring(0, 1000) + "...[truncated]" : resultStr;
    }
}
```

**日志配置 (logback-spring.xml):**
```xml
<configuration>
    <springProfile name="dev">
        <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level [%X{requestId}] %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>
        <root level="DEBUG">
            <appender-ref ref="CONSOLE"/>
        </root>
    </springProfile>
    
    <springProfile name="prod">
        <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
            <file>logs/photography-shop.log</file>
            <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
                <fileNamePattern>logs/photography-shop.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
                <maxFileSize>100MB</maxFileSize>
                <maxHistory>30</maxHistory>
            </rollingPolicy>
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level [%X{requestId}] %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>
        <root level="INFO">
            <appender-ref ref="FILE"/>
        </root>
    </springProfile>
</configuration>
```

**3. 日志管理**
- 使用Logback记录应用日志
- 日志分级: ERROR, WARN, INFO, DEBUG
- 日志文件映射到宿主机便于查看
- 自动日志轮转和压缩
- 敏感信息自动脱敏

**3. 缓存策略**
- 使用Caffeine本地缓存热点数据
- 缓存店铺信息、服务分类等相对静态数据
- 设置合理的缓存过期时间和容量限制

```java
// 缓存配置
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .recordStats());
        return cacheManager;
    }
}
```

**4. 成本控制**
- 优先使用免费服务和开源方案
- 数据库使用Docker本地部署节省云数据库费用
- 文件存储优先使用小红书免费空间
- 选择低手续费的聚合支付方案

## 整体设计优化建议

### 🔧 技术架构优化建议

#### 1. 数据库设计优化
**建议:**
- **添加数据库索引策略**: 为常用查询字段添加复合索引
- **分表策略**: 订单和预约表按月分表，提高查询性能
- **读写分离**: 考虑主从数据库，读操作走从库
- **数据归档**: 历史订单数据定期归档，保持主表性能

**实施优先级:** 中等
**预期收益:** 查询性能提升50%+

#### 2. 缓存策略优化
**建议:**
- **多级缓存**: Caffeine本地缓存 + Redis分布式缓存
- **缓存预热**: 系统启动时预加载热点数据
- **缓存更新策略**: 使用Canal监听数据库变更，自动更新缓存
- **缓存穿透防护**: 布隆过滤器防止恶意查询

**实施优先级:** 高
**预期收益:** 响应时间减少70%+

#### 3. API设计优化
**建议:**
- **GraphQL支持**: 前端可按需查询字段，减少数据传输
- **API版本管理**: 支持多版本API，平滑升级
- **批量操作API**: 减少网络请求次数
- **WebSocket实时通知**: 订单状态变更实时推送

**实施优先级:** 中等
**预期收益:** 前端性能提升30%+

### 📱 小程序端优化建议

#### 4. 性能优化
**建议:**
- **图片懒加载**: 轮播图和商品图片按需加载
- **分包加载**: 按功能模块分包，减少首屏加载时间
- **数据预取**: 预加载用户可能访问的数据
- **本地缓存**: 店铺信息等静态数据本地缓存

**实施优先级:** 高
**预期收益:** 首屏加载时间减少40%+

#### 5. 用户体验优化
**建议:**
- **骨架屏**: 数据加载时显示骨架屏，提升感知性能
- **下拉刷新**: 支持下拉刷新数据
- **无限滚动**: 订单列表等支持无限滚动加载
- **离线提示**: 网络异常时友好提示

**实施优先级:** 中等
**预期收益:** 用户体验显著提升

### 🖥️ 管理端优化建议

#### 6. 功能增强
**建议:**
- **数据导出**: 订单、客户数据支持Excel导出
- **批量操作**: 订单批量处理，提高工作效率
- **权限管理**: 多角色权限控制，支持员工账户
- **操作日志**: 记录管理员操作日志，便于审计

**实施优先级:** 中等
**预期收益:** 管理效率提升50%+

#### 7. 数据分析增强
**建议:**
- **实时大屏**: 营业数据实时大屏展示
- **客户画像**: 基于消费行为的客户分析
- **预约热力图**: 时间段预约热力图，优化排班
- **收入预测**: 基于历史数据的收入趋势预测

**实施优先级:** 低
**预期收益:** 决策支持能力提升

### 🔒 安全性优化建议

#### 8. 安全加固
**建议:**
- **API限流**: 防止恶意请求，保护系统稳定
- **数据脱敏**: 敏感信息日志脱敏处理
- **HTTPS强制**: 全站HTTPS，保护数据传输安全
- **SQL注入防护**: 参数化查询，防止SQL注入

**实施优先级:** 高
**预期收益:** 系统安全性大幅提升

#### 9. 数据备份策略
**建议:**
- **自动备份**: 数据库每日自动备份
- **异地备份**: 重要数据异地备份存储
- **备份验证**: 定期验证备份数据完整性
- **快速恢复**: 建立数据快速恢复机制

**实施优先级:** 高
**预期收益:** 数据安全保障

### 💰 成本优化建议

#### 10. 资源成本优化
**建议:**
- **CDN加速**: 静态资源使用CDN，减少服务器带宽
- **图片压缩**: 自动图片压缩和格式转换
- **服务器监控**: 资源使用监控，按需扩容
- **云服务选型**: 对比不同云服务商，选择性价比最高方案

**实施优先级:** 中等
**预期收益:** 运营成本降低30%+

### 📊 监控运维优化建议

#### 11. 系统监控
**建议:**
- **APM监控**: 应用性能监控，及时发现性能瓶颈
- **日志聚合**: ELK日志分析系统
- **告警机制**: 关键指标异常自动告警
- **健康检查**: 服务健康状态实时监控

**实施优先级:** 高
**预期收益:** 系统稳定性提升90%+

#### 12. 自动化部署
**建议:**
- **CI/CD流水线**: 自动化测试和部署
- **蓝绿部署**: 零停机时间部署
- **回滚机制**: 快速回滚到上一版本
- **环境一致性**: 开发、测试、生产环境一致

**实施优先级:** 中等
**预期收益:** 部署效率提升80%+

### 🚀 扩展性优化建议

#### 13. 微服务架构演进
**建议:**
- **服务拆分**: 按业务域拆分微服务
- **服务网格**: 使用Istio等服务网格管理服务通信
- **分布式事务**: Seata等分布式事务解决方案
- **配置中心**: 统一配置管理

**实施优先级:** 低 (当前单体架构足够)
**预期收益:** 系统可扩展性大幅提升

#### 14. 多租户支持
**建议:**
- **多店铺支持**: 支持连锁店铺管理
- **数据隔离**: 租户数据完全隔离
- **个性化配置**: 每个店铺独立配置
- **统一管理**: 总部统一管理各分店

**实施优先级:** 低 (未来扩展需求)
**预期收益:** 业务扩展能力

## 优化实施建议

### 第一阶段 (立即实施)
1. **缓存策略优化** - 提升系统性能
2. **安全加固** - 保障系统安全
3. **小程序性能优化** - 提升用户体验
4. **系统监控** - 保障系统稳定

### 第二阶段 (3个月内)
1. **管理端功能增强** - 提升管理效率
2. **数据库优化** - 提升查询性能
3. **API设计优化** - 提升开发效率
4. **自动化部署** - 提升运维效率

### 第三阶段 (6个月内)
1. **数据分析增强** - 提升决策支持
2. **成本优化** - 降低运营成本
3. **扩展性准备** - 为未来扩展做准备

**总体建议:** 优先实施高优先级、高收益的优化项目，循序渐进地提升系统整体质量。