# 图片访问URL配置指南

## 服务器部署信息

- **服务器端口**: 6671
- **域名**: wangliang.dns.army
- **反向代理**: https://wangliang.dns.army:16671
- **后端API基础路径**: `/api/v1`

## 图片上传和访问机制

### 1. 图片上传接口

#### 通用文件上传接口
```
POST https://wangliang.dns.army:16671/api/v1/files/upload
```

#### 轮播图专用上传接口
```
POST https://wangliang.dns.army:16671/api/v1/shop/images
```

### 2. 图片访问URL格式

根据后端代码实现，图片访问URL的格式为：

```
https://wangliang.dns.army:16671/api/v1/files/{imageId}/view
```

**其中**:
- `{imageId}` 是图片在数据库中的唯一ID（Long类型）

### 3. 完整的图片URL示例

假设上传了一张轮播图，返回的ImageResource对象ID为123，那么：

**图片访问URL**: 
```
https://wangliang.dns.army:16671/api/v1/files/123/view
```

### 4. 代码实现分析

#### 后端生成图片URL的逻辑
```java
// ShopController.java - 轮播图上传
ImageResource imageResource = imageResourceService.uploadImage(file, category, description);

// 生成图片访问URL
String imageUrl = "/api/v1/files/" + imageResource.getId() + "/view";

// 添加到店铺轮播图列表
shopService.addCarouselImage(imageUrl);
```

#### 图片访问接口实现
```java
// FileController.java
@GetMapping("/{id}/view")
public ResponseEntity<Resource> viewImage(@PathVariable Long id) {
    // 根据ID查找图片资源
    ImageResource imageResource = imageResourceService.getById(id);
    
    // 构建文件路径并返回图片资源
    Path filePath = Paths.get("src/main/resources/static" + imageResource.getRelativePath());
    Resource resource = new UrlResource(filePath.toUri());
    
    return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
            .body(resource);
}
```

### 5. 数据库存储格式

轮播图URL在数据库中的存储格式：

```sql
-- shops表中的images字段（JSON数组）
{
  "images": [
    "/api/v1/files/123/view",
    "/api/v1/files/124/view", 
    "/api/v1/files/125/view"
  ]
}
```

### 6. 小程序端配置更新

需要更新小程序的API基础地址：

```javascript
// photographyMall/utils/api.js
const API_BASE_URL = 'https://wangliang.dns.army:16671/api/v1';
```

### 7. 完整的轮播图URL处理流程

1. **管理员上传轮播图**:
   ```
   POST https://wangliang.dns.army:16671/api/v1/shop/images
   ```

2. **后端生成访问URL**:
   ```
   /api/v1/files/{imageId}/view
   ```

3. **存储到数据库**:
   ```json
   {
     "images": ["/api/v1/files/123/view"]
   }
   ```

4. **小程序获取店铺信息**:
   ```
   GET https://wangliang.dns.army:16671/api/v1/shop/info
   ```

5. **返回完整的图片URL**:
   ```json
   {
     "success": true,
     "data": {
       "images": ["/api/v1/files/123/view"]
     }
   }
   ```

6. **小程序拼接完整URL**:
   ```javascript
   // 如果后端返回相对路径，需要拼接完整域名
   const fullImageUrl = 'https://wangliang.dns.army:16671' + imageUrl;
   ```

### 8. 注意事项

#### 🔧 URL处理建议

**方案1: 后端返回完整URL**
```java
// 修改ShopController，返回完整URL
String imageUrl = "https://wangliang.dns.army:16671/api/v1/files/" + imageResource.getId() + "/view";
```

**方案2: 小程序端拼接URL**
```javascript
// 小程序处理相对路径
const processImageUrl = (relativeUrl) => {
  if (relativeUrl.startsWith('http')) {
    return relativeUrl; // 已是完整URL
  }
  return 'https://wangliang.dns.army:16671' + relativeUrl;
};
```

#### 🛡️ 安全配置

确保Nginx反向代理配置正确：
```nginx
location /api/v1/files/ {
    proxy_pass http://localhost:6671;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}
```

## 总结

**最终的图片访问URL格式**:
```
https://wangliang.dns.army:16671/api/v1/files/{imageId}/view
```

这个URL格式适用于所有通过后端上传的图片资源，包括轮播图、商品图片、用户头像等。