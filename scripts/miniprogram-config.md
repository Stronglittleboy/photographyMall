# 小红书小程序配置指南

## 跨域配置

### 1. 小程序域名配置

在小红书小程序管理后台配置以下域名：

**request合法域名:**
```
https://your-domain.com
http://localhost:8080  # 开发环境
```

**socket合法域名:**
```
wss://your-domain.com
```

**uploadFile合法域名:**
```
https://your-domain.com
```

**downloadFile合法域名:**
```
https://your-domain.com
```

### 2. 开发环境配置

在 `utils/api.js` 中配置API基础地址：

```javascript
// 开发环境
const API_BASE_URL = 'http://localhost:8080/api/v1'

// 生产环境
// const API_BASE_URL = 'https://your-domain.com/api/v1'
```

### 3. 网络请求配置

小程序网络请求示例：

```javascript
// utils/request.js
const request = (url, options = {}) => {
  return new Promise((resolve, reject) => {
    xhs.request({
      url: `${API_BASE_URL}${url}`,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': options.token ? `Bearer ${options.token}` : '',
        ...options.header
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data)
        } else {
          reject(res)
        }
      },
      fail: (err) => {
        reject(err)
      }
    })
  })
}
```

### 4. 后端CORS配置

后端已配置支持小红书小程序域名：

```java
// SecurityConfig.java
configuration.setAllowedOriginPatterns(Arrays.asList(
    "http://localhost:*",
    "https://localhost:*",
    // 小红书小程序域名
    "https://*.xiaohongshu.com",
    "https://*.xhscdn.com",
    "*" // 开发环境
));
```

### 5. 开发调试

1. **本地调试**：
   - 启动后端服务: `./dev.sh` 选择开发环境
   - 在小红书开发者工具中开启"不校验合法域名"
   - 使用 `http://localhost:8080` 进行调试

2. **真机调试**：
   - 需要配置合法域名
   - 使用HTTPS协议
   - 确保域名已备案

### 6. 生产环境部署

1. **域名配置**：
   - 购买域名并备案
   - 配置SSL证书
   - 在小程序后台添加合法域名

2. **服务器部署**：
   ```bash
   # 修改API基础地址
   # utils/api.js
   const API_BASE_URL = 'https://your-domain.com/api/v1'
   
   # 部署到服务器
   ./dev.sh  # 选择生产环境部署
   ```

### 7. 常见问题

**问题1: 网络请求失败**
- 检查域名是否在合法域名列表中
- 确认后端服务是否正常运行
- 查看小程序控制台错误信息

**问题2: CORS错误**
- 确认后端CORS配置正确
- 检查请求头是否符合要求
- 验证OPTIONS预检请求

**问题3: HTTPS证书问题**
- 确保SSL证书有效
- 检查证书链完整性
- 使用权威CA签发的证书