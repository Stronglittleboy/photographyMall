# 图片上传完整技术方案

## 1. 系统架构设计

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
│  │ - 错误处理   │           │ - 数据库记录 │               │
│  └──────────────┘           └──────────────┘               │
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
│  └──────────────┘           │ - 缓存控制   │               │
│                              └──────────────┘               │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

## 2. 文件存储策略

### 存储路径规划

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

### 文件命名规则

- 格式: `{yyyyMMdd}_{uuid}_{category}.{ext}`
- 示例: `20241220_a1b2c3d4_banner.jpg`
- 避免文件名冲突和中文路径问题
- UUID使用前8位确保唯一性

## 3. 后端API接口设计

### 图片上传接口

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
    "imageWidth": 750,
    "imageHeight": 400,
    "uploadTime": "2024-12-20T12:34:56"
  },
  "message": "上传成功"
}
```

### 图片管理接口

```
GET /api/v1/files/list?type=banner&page=1&size=10
- 获取图片列表，支持分页和分类筛选
- Response: { success: true, data: { total: 100, items: [...] } }

DELETE /api/v1/files/{fileId}
- 删除指定图片
- Response: { success: true, message: "删除成功" }

GET /api/v1/files/{fileId}/view
- 获取图片文件（用于前端显示）
- 返回图片二进制数据，设置正确的Content-Type
```

## 4. 数据库设计

### image_resources表结构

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
    image_width INT COMMENT '图片宽度(像素)',
    image_height INT COMMENT '图片高度(像素)',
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
    INDEX idx_upload_time (upload_time),
    INDEX idx_file_id (file_id)
);
```

## 5. 文件验证机制

### 文件类型验证

- 支持格式: JPG, JPEG, PNG, GIF, WEBP
- 通过MIME类型和文件扩展名双重验证
- 验证文件头魔数(Magic Number)防止伪装的恶意文件
- 拒绝可执行文件和脚本文件

### 文件大小限制

- 轮播图: 最大2MB
- 服务图片: 最大1MB
- Logo: 最大500KB
- 根据分类设置不同限制

### 文件内容验证

- 验证文件头魔数(Magic Number)
- 防止伪装的恶意文件
- 检查文件完整性

## 6. 图片处理规范

### 支持的文件格式

- 输入格式: JPG, JPEG, PNG, GIF, WEBP
- 输出格式: JPG (统一转换，减少存储空间)
- 最大文件大小: 5MB

### 图片尺寸处理

- 轮播图: 750x400px (小程序标准尺寸)
- 服务项目图: 400x300px
- Logo: 200x200px
- 缩略图: 150x150px (自动生成)

### 图片质量控制

- 压缩质量: 85% (平衡质量和文件大小)
- 自动优化: 移除EXIF信息
- 渐进式JPEG: 提升加载体验

## 7. 前端集成方案

### Vue组件示例

```vue
<template>
  <div class="image-upload">
    <!-- 上传区域 -->
    <el-upload
      class="upload-demo"
      :action="uploadUrl"
      :headers="uploadHeaders"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :show-file-list="false"
      drag>
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      <template #tip>
        <div class="el-upload__tip">
          只能上传jpg/png/gif/webp文件，且不超过2MB
        </div>
      </template>
    </el-upload>
    
    <!-- 图片预览区域 -->
    <div class="image-preview" v-if="imageUrl">
      <img :src="imageUrl" alt="预览图片">
      <div class="image-actions">
        <el-button type="danger" @click="deleteImage">删除</el-button>
      </div>
    </div>
    
    <!-- 上传进度 -->
    <el-progress v-if="uploading" :percentage="uploadProgress"></el-progress>
  </div>
</template>

<script>
export default {
  data() {
    return {
      uploadUrl: '/api/v1/files/upload',
      uploadHeaders: {
        'Authorization': 'Bearer ' + localStorage.ge