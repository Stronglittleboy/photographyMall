# 蔓莎公主摄影小程序MVP最紧急任务设计文档

## 概述

本设计文档描述了基于当前项目框架快速实现MVP版本的技术方案，重点关注核心业务功能的实现，确保在最短时间内交付可用的产品。

## 架构

### MVP系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                    MVP核心架构                                │
│                                                               │
│  ┌──────────────┐    API     ┌──────────────┐               │
│  │ 小红书小程序  │ ────────> │   后端API    │               │
│  │   (前端)     │           │ (Spring Boot)│               │
│  │              │           │              │               │
│  │ - 店铺展示   │           │ - 店铺管理   │               │
│  │ - 服务预约   │           │ - 预约处理   │               │
│  │ - 预约查询   │           │ - 数据存储   │               │
│  └──────────────┘           └──────────────┘               │
│                                     │                        │
│  ┌──────────────┐                   │                        │
│  │  Admin后台   │ ──────────────────┘                        │
│  │   (管理)     │                                            │
│  │              │           ┌──────────────┐               │
│  │ - 预约管理   │           │   MySQL      │               │
│  │ - 店铺设置   │           │   数据库     │               │
│  │ - 服务配置   │           │              │               │
│  └──────────────┘           └──────────────┘               │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

## 组件和接口

### 1. 核心API接口设计

**店铺信息接口**:
- `GET /api/v1/shop/info` - 获取店铺基本信息
- `GET /api/v1/shop/services` - 获取服务项目列表
- `GET /api/v1/shop/images` - 获取轮播图列表

**预约管理接口**:
- `POST /api/v1/appointments` - 创建预约
- `GET /api/v1/appointments/{id}` - 查询预约详情
- `PUT /api/v1/appointments/{id}/status` - 更新预约状态

**管理员接口**:
- `GET /api/v1/admin/appointments` - 获取预约列表
- `PUT /api/v1/admin/shop/info` - 更新店铺信息
- `POST /api/v1/admin/services` - 管理服务项目

**小红书用户认证接口**:
- `POST /api/v1/auth/xiaohongshu/login` - 小红书授权登录
- `GET /api/v1/auth/xiaohongshu/userinfo` - 获取用户信息
- `POST /api/v1/auth/xiaohongshu/refresh` - 刷新用户Token

**用户管理接口**:
- `GET /api/v1/users/profile` - 获取用户资料
- `PUT /api/v1/users/profile` - 更新用户信息
- `GET /api/v1/users/appointments` - 获取用户预约记录

**订单管理接口**:
- `POST /api/v1/orders` - 创建订单
- `GET /api/v1/orders/{id}` - 获取订单详情
- `PUT /api/v1/orders/{id}/pay` - 订单支付
- `GET /api/v1/orders/user/{userId}` - 获取用户订单列表

**支付集成接口**:
- `POST /api/v1/payments/create` - 创建支付订单
- `POST /api/v1/payments/callback` - 支付回调处理
- `GET /api/v1/payments/{id}/status` - 查询支付状态

**图片文件管理接口**:
- `POST /api/v1/files/upload` - 上传图片文件
- `GET /api/v1/files/{filename}` - 获取图片文件
- `DELETE /api/v1/files/{filename}` - 删除图片文件
- `GET /api/v1/files/list` - 获取图片文件列表

### 2. 数据模型优化

**店铺信息模型**:
```json
{
  "id": 1,
  "name": "蔓莎公主摄影工作室",
  "description": "专业摄影服务",
  "address": "详细地址",
  "phone": "联系电话",
  "businessHours": "营业时间",
  "images": ["轮播图URL列表"],
  "location": {
    "latitude": 纬度,
    "longitude": 经度
  }
}
```

**预约信息模型**:
```json
{
  "id": 1,
  "serviceId": 服务ID,
  "customerName": "客户姓名",
  "customerPhone": "客户电话",
  "appointmentDate": "预约日期",
  "appointmentTime": "预约时间",
  "status": "pending|confirmed|rejected|completed",
  "notes": "备注信息",
  "createdAt": "创建时间"
}
```

## 图片文件上传完整方案

### 1. 图片上传架构设计

```
┌─────────────────────────────────────────────────────────────┐
│                    图片上传处理流程                           │
│                                                               │
│  ┌──────────────┐    上传     ┌──────────────┐               │
│  │  Admin前端   │ ────────> │   后端API    │               │
│  │              │           │              │               │
│  │ - 文件选择   │           │ - 文件接收   │               │
│  │ - 预览显示   │           │ - 格式验证   │               │
│  │ - 上传进度   │           │ - 尺寸处理   │               │
│  └──────────────┘           │ - 存储保存   │               │
│                              └──────────────┘               │
│                                     │                        │
│                              ┌──────────────┐               │
│                              │  文件存储    │               │
│                              │              │               │
│                              │ - 本地存储   │               │
│                              │ - 路径管理   │               │
│                              │ - 访问控制   │               │
│                              └──────────────┘               │
│                                     │                        │
│  ┌──────────────┐    访问     ┌──────────────┐               │
│  │ 小红书小程序  │ ────────> │   静态资源   │               │
│  │              │           │   服务器     │               │
│  │ - 图片展示   │           │              │               │
│  │ - 轮播显示   │           │ - 图片访问   │               │
│  └──────────────┘           └──────────────┘               │
│                                                               │
└─────────────────────────────────────────────────────────────┐
```

### 2. 文件存储策略

**存储路径规划**:
```
backend/src/main/resources/static/
├── uploads/
│   ├── shop/
│   │   ├── banners/          # 轮播图
│   │   ├── services/         # 服务项目图片
│   │   └── avatars/          # 头像图片
│   └── temp/                 # 临时文件
└── images/
    └── default/              # 默认图片
```

**文件命名规则**:
- 格式: `{timestamp}_{uuid}_{original_name}`
- 示例: `20241220_a1b2c3d4_banner1.jpg`
- 避免文件名冲突和中文乱码

### 3. 图片处理规范

**支持的文件格式**:
- 输入格式: JPG, JPEG, PNG, GIF, WEBP
- 输出格式: JPG (统一转换，减少存储空间)
- 最大文件大小: 5MB

**图片尺寸处理**:
- 轮播图: 750x400px (小程序标准尺寸)
- 服务项目图: 400x300px
- 头像图片: 200x200px
- 缩略图: 150x150px (自动生成)

**图片质量控制**:
- 压缩质量: 85% (平衡质量和文件大小)
- 自动优化: 移除EXIF信息
- 渐进式JPEG: 提升加载体验

### 4. 后端实现方案

**文件上传Controller**:
```java
@RestController
@RequestMapping("/api/v1/files")
public class FileController {
    
    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> uploadFile(
        @RequestParam("file") MultipartFile file,
        @RequestParam("type") String type) {
        // 文件验证、处理、存储
    }
    
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        // 文件访问和下载
    }
    
    @DeleteMapping("/{filename}")
    public ResponseEntity<Void> deleteFile(@PathVariable String filename) {
        // 文件删除
    }
}
```

**文件处理Service**:
```java
@Service
public class FileService {
    
    // 文件上传处理
    public FileUploadResult uploadFile(MultipartFile file, String type);
    
    // 图片压缩和尺寸调整
    public BufferedImage resizeImage(BufferedImage original, int width, int height);
    
    // 文件格式转换
    public File convertToJpeg(File inputFile);
    
    // 生成缩略图
    public File generateThumbnail(File originalFile);
    
    // 文件删除
    public boolean deleteFile(String filename);
}
```

### 5. 前端实现方案

**Vue组件设计**:
```vue
<template>
  <div class="image-upload">
    <!-- 文件选择区域 -->
    <el-upload
      :action="uploadUrl"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :show-file-list="false"
      drag>
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
    </el-upload>
    
    <!-- 图片预览区域 -->
    <div class="image-preview" v-if="imageUrl">
      <img :src="imageUrl" alt="预览图片">
      <div class="image-actions">
        <el-button @click="deleteImage">删除</el-button>
      </div>
    </div>
    
    <!-- 上传进度 -->
    <el-progress v-if="uploading" :percentage="uploadProgress"></el-progress>
  </div>
</template>
```

**上传逻辑处理**:
```javascript
export default {
  data() {
    return {
      uploadUrl: '/api/v1/files/upload',
      imageUrl: '',
      uploading: false,
      uploadProgress: 0
    }
  },
  methods: {
    beforeUpload(file) {
      // 文件类型验证
      const isImage = /^image\/(jpeg|jpg|png|gif|webp)$/i.test(file.type);
      const isLt5M = file.size / 1024 / 1024 < 5;
      
      if (!isImage) {
        this.$message.error('只能上传图片文件!');
        return false;
      }
      if (!isLt5M) {
        this.$message.error('图片大小不能超过 5MB!');
        return false;
      }
      
      this.uploading = true;
      return true;
    },
    
    handleSuccess(response) {
      this.uploading = false;
      this.imageUrl = response.data.url;
      this.$emit('upload-success', response.data);
    },
    
    handleError(error) {
      this.uploading = false;
      this.$message.error('上传失败: ' + error.message);
    }
  }
}
```

### 6. 数据库设计

**图片资源表 (image_resources)**:
```sql
CREATE TABLE image_resources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    filename VARCHAR(255) NOT NULL COMMENT '文件名',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
    file_type VARCHAR(50) NOT NULL COMMENT '文件类型',
    image_width INT COMMENT '图片宽度',
    image_height INT COMMENT '图片高度',
    upload_type VARCHAR(50) NOT NULL COMMENT '上传类型(banner/service/avatar)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_upload_type (upload_type),
    INDEX idx_created_at (created_at)
);
```

### 7. 静态资源访问配置

**Spring Boot静态资源配置**:
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置上传文件访问路径
        registry.addResourceHandler("/uploads/**")
      

              ");ads/static/uplo"classpath:/(eLocationsesourc       .addR   

### MVP核心数据表

**必需的数据表**:
1. `shop` - 店铺信息表
2. `service_items` - 服务项目表
3. `appointments` - 预约表
4. `admins` - 管理员表
5. `image_resources` - 图片资源表

**数据表关系**:
- 店铺 (1) ←→ (N) 服务项目
- 服务项目 (1) ←→ (N) 预约
- 管理员 (1) ←→ (N) 预约处理记录

## 正确性属性

*属性是应该在系统所有有效执行中保持为真的特征或行为——本质上是关于系统应该做什么的正式陈述。属性作为人类可读规范和机器可验证正确性保证之间的桥梁。*

### 属性1: 店铺信息一致性
*对于任何*店铺信息更新操作，小程序端获取的数据应与管理后台保存的数据完全一致
**验证需求: 1.2, 4.5**

### 属性2: 预约数据验证完整性
*对于任何*预约提交操作，系统应验证所有必填字段并确保数据格式正确，无效数据应被拒绝并返回具体错误信息
**验证需求: 2.2, 2.5**

### 属性3: 预约状态流转正确性
*对于任何*预约状态更新，状态流转应遵循 pending → confirmed/rejected → completed 的正确顺序，并记录操作日志
**验证需求: 3.3, 3.5**

### 属性4: 数据管理操作一致性
*对于任何*管理员的数据管理操作（店铺信息、服务项目、营业时间），系统应验证数据格式、保存到数据库并确保前端能获取最新数据
**验证需求: 4.1, 4.3, 4.4**

### 属性5: 图片处理正确性
*对于任何*上传的图片文件，系统应正确处理图片压缩和格式转换，确保输出符合规定的尺寸和质量要求
**验证需求: 4.2**

### 属性6: 并发操作安全性
*对于任何*并发的预约操作，系统应防止重复提交和数据冲突，确保数据完整性
**验证需求: 5.3**

### 属性7: 错误处理友好性
*对于任何*系统错误，应返回用户友好的错误信息而非技术异常详情，保护系统安全性
**验证需求: 5.1**

## 错误处理

### MVP错误处理策略

**前端错误处理**:
1. **网络错误**: 显示"网络连接异常，请稍后重试"
2. **数据加载失败**: 提供重试按钮和离线提示
3. **表单验证错误**: 实时显示字段级错误提示
4. **服务器错误**: 显示"服务暂时不可用"并记录错误日志

**后端错误处理**:
1. **参数验证**: 返回具体的字段错误信息
2. **业务逻辑错误**: 返回业务相关的错误提示
3. **数据库错误**: 记录详细日志，返回通用错误信息
4. **系统异常**: 全局异常处理，确保不暴露敏感信息

## 测试策略

### MVP测试重点

**功能测试**:
- 店铺信息展示完整性测试
- 预约流程端到端测试
- 管理员操作功能测试
- 数据同步一致性测试

**性能测试**:
- 页面加载速度测试
- API响应时间测试
- 并发用户访问测试

**兼容性测试**:
- 小红书平台兼容性
- 移动设备适配测试
- 不同网络环境测试

## 部署策略

### MVP快速部署方案

**开发环境**:
1. 后端: `mvn spring-boot:run` (端口8080)
2. 管理后台: `npm run dev` (端口3000)
3. 小程序: 小红书开发者工具本地调试

**生产环境**:
1. 数据库: WSL Docker MySQL容器
2. 后端: JAR包部署 + Nginx反向代理
3. 管理后台: 静态文件部署到后端resources
4. 小程序: 发布到小红书平台

### 环境配置

**数据库初始化**:
- 执行必要的数据表创建脚本
- 初始化管理员账户和基础数据
- 配置数据库连接池和缓存

**API配置**:
- 配置CORS允许小程序域名
- 设置合适的超时时间和重试机制
- 启用API日志记录和监控

## 图片上传完整方案设计

### 图片上传架构设计

```
┌─────────────────────────────────────────────────────────────┐
│                    图片上传完整流程                           │
│                                                               │
│  ┌──────────────┐    上传     ┌──────────────┐               │
│  │  Admin前端   │ ────────> │   后端API    │               │
│  │              │           │              │               │
│  │ - 图片选择   │           │ - 文件验证   │               │
│  │ - 预览展示   │           │ - 图片处理   │               │
│  │ - 上传进度   │           │ - 存储保存   │               │
│  └──────────────┘           └──────────────┘               │
│                                     │                        │
│                              ┌──────────────┐               │
│                              │   文件系统   │               │
│                              │              │               │
│                              │ - 本地存储   │               │
│                              │ - 路径管理   │               │
│                              │ - 访问控制   │               │
│                              └──────────────┘               │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

### 1. 文件存储策略

**存储路径设计**:
```
backend/src/main/resources/static/uploads/
├── shop/                    # 店铺相关图片
│   ├── banners/            # 轮播图
│   │   ├── banner_1.jpg
│   │   └── banner_2.jpg
│   └── logo/               # 店铺Logo
│       └── logo.jpg
├── services/               # 服务项目图片
│   ├── service_1.jpg
│   └── service_2.jpg
└── temp/                   # 临时文件
    └── upload_temp_xxx.jpg
```

**文件命名规则**:
- 格式: `{类型}_{时间戳}_{随机数}.{扩展名}`
- 示例: `banner_20241220_123456_abc123.jpg`
- 避免文件名冲突和中文路径问题

### 2. 后端API接口设计

**图片上传接口**:
```java
// 通用图片上传接口
POST /api/v1/upload/image
Content-Type: multipart/form-data
Parameters:
- file: MultipartFile (必需)
- type: String (可选，默认"general") - banner/service/logo/general
- category: String (可选) - 分类标识

Response:
{
  "success": true,
  "data": {
    "fileId": "uuid",
    "fileName": "原始文件名",
    "filePath": "/uploads/shop/banners/banner_20241220_123456_abc123.jpg",
    "fileUrl": "http://localhost:8080/uploads/shop/banners/banner_20241220_123456_abc123.jpg",
    "fileSize": 1024000,
    "mimeType": "image/jpeg",
    "uploadTime": "2024-12-20T12:34:56"
  },
  "message": "上传成功"
}
```

**图片管理接口**:
```java
// 获取图片列表
GET /api/v1/upload/images?type=banner&page=1&size=10

// 删除图片
DELETE /api/v1/upload/image/{fileId}

// 批量删除图片
DELETE /api/v1/upload/images
Body: ["fileId1", "fileId2"]
```

### 3. 数据库设计

**图片资源表 (image_resources)**:
```sql
CREATE TABLE image_resources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_id VARCHAR(64) UNIQUE NOT NULL COMMENT '文件唯一标识',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件相对路径',
    file_url VARCHAR(500) NOT NULL COMMENT '文件访问URL',
    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
    mime_type VARCHAR(100) NOT NULL COMMENT '文件MIME类型',
    image_type VARCHAR(50) DEFAULT 'general' COMMENT '图片类型:banner/service/logo/general',
    category VARCHAR(1

## 图片上传完整技术方案

### 图片上传架构设计

```
┌─────────────────────────────────────────────────────────────┐
│                    图片上传完整流程                           │
│                                                               │
│  ┌──────────────┐    上传     ┌──────────────┐               │
│  │   Admin前端  │ ────────> │   后端API    │               │
│  │              │           │              │               │
│  │ - 文件选择   │           │ - 文件验证   │               │
│  │ - 预览显示   │           │ - 图片处理   │               │
│  │ - 上传进度   │           │ - 存储保存   │               │
│  └──────────────┘           │ - 数据库记录 │               │
│                              └──────────────┘               │
│                                     │                        │
│                              ┌──────────────┐               │
│                              │   文件系统   │               │
│                              │              │               │
│                              │ - 本地存储   │               │
│                              │ - 路径管理   │               │
│                              │ - 静态访问   │               │
│                              └──────────────┘               │
│                                     │                        │
│  ┌──────────────┐    访问     ┌──────────────┐               │
│  │ 小红书小程序  │ ────────> │   静态资源   │               │
│  │              │           │   服务器     │               │
│  │ - 轮播显示   │           │              │               │
│  │ - 图片加载   │           │ - 图片访问   │               │
│  └──────────────┘           └──────────────┘               │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

### 1. 文件存储策略

**存储路径规划**:
```
backend/src/main/resources/static/uploads/
├── shop/                    # 店铺相关图片
│   ├── carousel/           # 轮播图 (最大2MB/张)
│   │   ├── 20241220_uuid1_banner.jpg
│   │   └── 20241220_uuid2_banner.jpg
│   └── logo/               # 店铺Logo (最大500KB)
│       └── 20241220_uuid_logo.jpg
├── services/               # 服务项目图片 (最大1MB/张)
│   ├── 20241220_uuid1_service.jpg
│   └── 20241220_uuid2_service.jpg
└── temp/                   # 临时文件 (上传中)
    └── upload_temp_xxx.jpg
```

**文件命名规则**:
- 格式: `{yyyyMMdd}_{uuid}_{category}.{ext}`
- 示例: `20241220_a1b2c3d4_banner.jpg`
- 避免文件名冲突和中文路径问题

### 2. 后端API接口设计

**图片上传接口**:
```
POST /api/v1/files/upload
Content-Type: multipart/form-data

Parameters:
- file: MultipartFile (必需) - 图片文件
- type: String (必需) - 图片类型: banner/service/logo
- description: String (可选) - 图片描述

Response:
{
  "success": true,
  "data": {
    "id": 1,
    "fileId": "uuid",
    "fileName": "20241220_uuid_banner.jpg",
    "filePath": "/uploads/shop/carousel/20241220_uuid_banner.jpg",
    "fileUrl": "http://localhost:8080/uploads/shop/carousel/20241220_uuid_banner.jpg",
    "fileSize": 1024000,
    "mimeType": "image/jpeg",
    "uploadTime": "2024-12-20T12:34:56"
  },
  "message": "上传成功"
}
```

**图片管理接口**:
```
GET /api/v1/files/list?type=banner&page=1&size=10
- 获取图片列表，支持分页和分类筛选

DELETE /api/v1/files/{fileId}
- 删除指定图片

GET /api/v1/files/{fileId}/view
- 获取图片文件（用于前端显示）
```

### 3. 数据库设计

**image_resources表结构**:
```sql
CREATE TABLE image_resources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_id VARCHAR(64) UNIQUE NOT NULL COMMENT '文件唯一标识',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件相对路径',
    file_url VARCHAR(500) NOT NULL COMMENT '文件访问URL',
    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
    mime_type VARCHAR(100) NOT NULL COMMENT '文件MIME类型',
    image_type VARCHAR(50) NOT NULL COMMENT '图片类型:banner/service/logo',
    category VARCHAR(100) COMMENT '分类标识',
    description TEXT COMMENT '图片描述',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    deleted_at DATETIME COMMENT '删除时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by BIGINT,
    INDEX idx_image_type (image_type),
    INDEX idx_is_active (is_active),
    INDEX idx_upload_time (upload_time)
);
```

### 4. 文件验证机制

**文件类型验证**:
- 支持格式: JPG, JPEG, PNG, GIF, WEBP
- 通过MIME类型和文件扩展名双重验证
- 防止恶意文件上传

**文件大小限制**:
- 轮播图: 最大2MB
- 服务图片: 最大1MB
- Logo: 最大500KB
- 根据分类设置不同限制

**文件内容验证**:
- 验证文件头魔数(Magic Number)
- 防止伪装的恶意文件
- 扫描文件内容安全性

### 5. 前端集成方案

**Vue组件示例**:
```vue
<template>
  <div class="image-upload">
    <!-- 上传区域 -->
    <el-upload
      class="upload-demo"
      :action="uploadUrl"
      :on-success="
    },
    handleSuccess(response) {
      if (response.success) {
        this.$message.success('上传成功');
        // 更新图片列表
        this.refreshImageList();
      }
    },
    handleError(error) {
      this.$message.error('上传失败');
    }
  }
}
</script>
```

### 6. 小程序端图片显示

**小程序API调用**:
```javascript
// 获取店铺轮播图
wx.request({
  url: 'https://your-domain.com/api/v1/shop/images',
  method: 'GET',
  success: (res) => {
    if (res.data.success) {
      this.setData({
        carouselImages: res.data.data.map(img => ({
          id: img.id,
          url: `https://your-domain.com/uploads/${img.relativePath}`,
          description: img.description
        }))
      });
    }
  }
});
```

**轮播图组件**:
```xml
<swiper class="carousel" indicator-dots="true" autoplay="true">
  <swiper-item wx:for="{{carouselImages}}" wx:key="id">
    <image src="{{item.url}}" mode="aspectFill" class="carousel-image" />
  </swiper-item>
</swiper>
```

### 7. 同步机制设计

**同步状态流转**:
1. **PENDING**: 文件上传到临时目录，等待同步到正式目录
2. **SYNCED**: 文件已同步到正式目录，可以正常访问
3. **FAILED**: 同步失败，需要重新处理

**同步任务调度**:
```java
@Scheduled(fixedDelay = 30000) // 每30秒执行一次
public void syncPendingImages() {
    List<ImageResource> pendingImages = imageResourceService.getPendingSyncImages();
    for (ImageResource image : pendingImages) {
        try {
            // 从临时目录移动到正式目录
            moveToFinalDirectory(image);
            // 更新同步状态
            imageResourceService.updateSyncStatus(image.getId(), SyncStatus.SYNCED);
        } catch (Exception e) {
            log.error("同步图片失败: {}", image.getId(), e);
            imageResourceService.updateSyncStatus(image.getId(), SyncStatus.FAILED);
        }
    }
}
```

### 8. 缓存策略

**Spring Cache集成**:
```java
@Cacheable(value = "imageResources", key = "'category:' + #category")
public List<ImageResource> getByCategory(ImageCategory category) {
    // 查询数据库
}

@CacheEvict(value = "imageResources", allEntries = true)
public ImageResource uploadImage(MultipartFile file, ImageCategory category, String description) {
    // 上传逻辑
}
```

### 9. 错误处理和日志

**异常处理机制**:
- 文件类型验证失败 → 返回具体错误信息
- 文件大小超限 → 返回大小限制提示
- 存储空间不足 → 返回存储错误信息
- 数据库操作失败 → 记录详细日志

**日志记录策略**:
```java
@Aspect
public class FileUploadLoggingAspect {
    @Around("execution(* com.mansha.photography.service.ImageResourceService.uploadImage(..))")
    public Object logFileUpload(ProceedingJoinPoint joinPoint) throws Throwable {
        MultipartFile file = (MultipartFile) joinPoint.getArgs()[0];
        log.info("开始上传文件: name={}, size={}", file.getO