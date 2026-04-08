# 小红书小程序开发规范指南

## 概述

本文档提供蔓莎公主摄影小程序在小红书小程序平台上的开发规范、最佳实践和集成指南。

## 小红书小程序基础

### 小程序特性

小红书小程序是基于小红书平台的原生小程序框架，具有以下特点：

1. **原生框架**: 基于小红书自有框架，与微信小程序类似但有差异
2. **平台集成**: 与小红书内容生态深度集成
3. **云服务**: 提供免费云存储、CDN加速等服务
4. **用户体系**: 利用小红书用户系统进行身份认证
5. **内容分享**: 支持小红书内容平台的分享机制

### 项目结构

```
photographyMall-xiaohongshu/
├── app.js                 # 小程序入口
├── app.json               # 小程序配置
├── app.wxss              # 全局样式
├── pages/
│   ├── index/
│   │   ├── index.js
│   │   ├── index.wxml
│   │   └── index.wxss
│   ├── services/
│   ├── appointments/
│   ├── orders/
│   ├── admin/             # 管理员页面
│   └── ...
├── components/            # 自定义组件
├── utils/
│   ├── api.js            # API请求
│   ├── auth.js           # 权限管理
│   └── storage.js        # 本地存储
├── styles/
│   └── common.wxss       # 通用样式
├── config/
│   └── env.js            # 环境配置
└── project.config.json   # 小程序项目配置
```

## 开发规范

### 命名规范

#### 文件名规范

```
PageName/
├── index.js              # 页面逻辑
├── index.wxml            # 页面模板
├── index.wxss            # 页面样式
└── index.json            # 页面配置

ComponentName.js          # 组件文件
ComponentName.wxml
ComponentName.wxss
ComponentName.json
```

#### JavaScript变量命名

```javascript
// 常量: 全大写
const API_BASE_URL = 'https://api.example.com';
const MAX_UPLOAD_SIZE = 5 * 1024 * 1024;

// 类(构造函数): 大驼峰
class PermissionManager {}
class UserService {}

// 函数/方法: 小驼峰
function getUserInfo() {}
function handleBookingSubmit() {}

// 布尔值: is/has前缀
let isLoggedIn = false;
let hasPermission = true;

// 私有属性/方法: _前缀
let _internalCache = {};
function _validateInput() {}
```

#### 组件命名

```javascript
// 业务组件: 大驼峰
- BookingForm
- AppointmentCard
- ServiceList

// 通用组件: 小驼翼
- button
- input
- modal
```

### 代码注释规范

```javascript
/**
 * 获取用户预约列表
 * @param {number} userId - 用户ID
 * @param {Object} options - 查询选项
 * @param {number} options.page - 页码
 * @param {number} options.pageSize - 每页数量
 * @return {Promise<Array>} 预约列表
 */
async function getAppointments(userId, options = {}) {
  // 内联注释说明复杂逻辑
  const { page = 1, pageSize = 10 } = options;
  
  // TODO: 实现缓存机制以提高性能
  // FIXME: 处理网络超时情况
}
```

### 样式规范

#### CSS单位

```wxss
/* 推荐使用 rpx (responsive pixel) */
.container {
  width: 750rpx;        /* 整个屏幕宽度 */
  padding: 30rpx;       /* 边距 */
  font-size: 28rpx;     /* 字体大小 */
}

/* 配合媒体查询处理不同设备 */
@media (min-width: 750px) {
  .container {
    max-width: 750rpx;
  }
}
```

#### 颜色规范

```wxss
/* 定义颜色变量 */
:root {
  --primary: #FF6B6B;      /* 摄影主题红色 */
  --success: #51CF66;
  --warning: #FFD43B;
  --error: #FF6B6B;
  --info: #4C6EF5;
  
  --text-primary: #333;
  --text-secondary: #999;
  --bg-primary: #FFF;
  --bg-secondary: #F5F5F5;
  --border: #E0E0E0;
}

.button {
  background: var(--primary);
  color: #FFF;
}
```

### 性能优化规范

#### 列表优化

```javascript
// 使用 wx:key 提高列表渲染效率
Page({
  data: {
    appointments: []
  },
  
  onLoad() {
    this.getAppointments();
  }
});

// WXML
<view wx:for="{{appointments}}" wx:key="id">
  <appointment-card appointment="{{item}}" />
</view>
```

#### 图片优化

```javascript
// 使用分辨率自适应
<image 
  src="{{imagePath}}" 
  mode="aspectFill"
  lazy-load="true"
  show-loading="true"
/>
```

#### 事件节流

```javascript
// 防止重复点击
class EventThrottle {
  constructor(delay = 500) {
    this.delay = delay;
    this.lastTime = 0;
  }
  
  throttle(callback) {
    return (...args) => {
      const now = Date.now();
      if (now - this.lastTime > this.delay) {
        this.lastTime = now;
        callback(...args);
      }
    };
  }
}

const throttle = new EventThrottle(300);
Page({
  handleSubmit: function() {
    const throttledFn = throttle.throttle(() => {
      this.submitBooking();
    });
    throttledFn();
  }
});
```

## 小红书小程序特定功能

### 云存储集成

```javascript
// utils/storage.js
const XHS_STORAGE = {
  // 上传文件到小红书云存储
  uploadFile(filePath, categoryPath = 'images') {
    return new Promise((resolve, reject) => {
      // 小红书云存储API调用
      wx.uploadFile({
        url: 'https://xhs-api.com/upload',
        filePath: filePath,
        name: 'file',
        formData: {
          path: categoryPath,
          timestamp: Date.now()
        },
        header: {
          'Authorization': `Bearer ${getToken()}`
        },
        success: (res) => {
          if (res.statusCode === 200) {
            const result = JSON.parse(res.data);
            resolve(result.url);  // CDN URL
          } else {
            reject(new Error('Upload failed'));
          }
        },
        fail: reject
      });
    });
  },
  
  // 获取小红书CDN加速URL
  getOptimizedUrl(url, width = 750, quality = 80) {
    // 小红书CDN URL优化参数
    return `${url}?imageView2/2/w/${width}/q/${quality}`;
  }
};

// 使用示例
async function uploadServiceImage(filePath) {
  try {
    const cdnUrl = await XHS_STORAGE.uploadFile(filePath, 'services');
    console.log('Uploaded to:', cdnUrl);
    return cdnUrl;
  } catch (error) {
    console.error('Upload error:', error);
  }
}
```

### 用户认证集成

```javascript
// utils/auth.js
const AUTH = {
  // 小红书登录
  async login() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: (res) => {
          if (res.code) {
            // 将code发送到后端换取token
            this.exchangeToken(res.code)
              .then(token => {
                wx.setStorageSync('token', token);
                resolve(token);
              })
              .catch(reject);
          } else {
            reject(new Error('WeChat login failed'));
          }
        },
        fail: reject
      });
    });
  },
  
  // 交换Token
  async exchangeToken(code) {
    const response = await fetch(`${API_BASE_URL}/auth/login-xiaohongshu`, {
      method: 'POST',
      body: JSON.stringify({ code }),
      headers: { 'Content-Type': 'application/json' }
    });
    
    const data = await response.json();
    return data.token;
  },
  
  // 获取用户信息
  async getUserInfo() {
    const token = wx.getStorageSync('token');
    const response = await fetch(`${API_BASE_URL}/auth/user`, {
      headers: { 'Authorization': `Bearer ${token}` }
    });
    
    const userInfo = await response.json();
    wx.setStorageSync('userInfo', userInfo);
    return userInfo;
  },
  
  // 登出
  logout() {
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
    wx.navigateTo({ url: '/pages/index/index' });
  },
  
  // 检查登录状态
  isLoggedIn() {
    return !!wx.getStorageSync('token');
  },
  
  // 获取Token
  getToken() {
    return wx.getStorageSync('token');
  }
};

module.exports = AUTH;
```

### 内容分享功能

```javascript
// 分享到小红书内容流
Page({
  onShareAppMessage() {
    return {
      title: '蔓莎公主摄影 - 在线预约',
      path: '/pages/index/index',
      imageUrl: 'https://cdn.example.com/share-image.png',
      
      // 小红书特定分享配置
      xhsConfig: {
        desc: '专业摄影服务预约',
        tags: ['摄影', '预约', '拍照'],
        coverImage: 'https://cdn.example.com/cover.jpg'
      }
    };
  },
  
  // 分享到小红书动态
  shareToXHS() {
    wx.shareCompareMessageWrap?.({
      title: '蔓莎公主摄影',
      path: '/pages/index/index?from=share',
      imageUrl: 'https://cdn.example.com/share.jpg',
      success: (res) => {
        console.log('Share success:', res);
      },
      fail: (err) => {
        console.error('Share failed:', err);
      }
    });
  }
});
```

## API调用规范

### 请求核心库

```javascript
// utils/request.js
class HttpClient {
  constructor(baseURL) {
    this.baseURL = baseURL;
    this.timeout = 30000;
  }
  
  async request(method, endpoint, data = {}, options = {}) {
    const url = `${this.baseURL}${endpoint}`;
    const token = wx.getStorageSync('token');
    
    const requestOptions = {
      method,
      url,
      timeout: options.timeout || this.timeout,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      ...options
    };
    
    if (method !== 'GET' && method !== 'HEAD') {
      requestOptions.data = data;
    }
    
    return new Promise((resolve, reject) => {
      wx.request({
        ...requestOptions,
        success: (res) => {
          if (res.statusCode >= 200 && res.statusCode < 300) {
            resolve(res.data);
          } else if (res.statusCode === 401) {
            // Token过期，需要重新登录
            wx.navigateTo({ url: '/pages/login/login' });
            reject(new Error('Unauthorized'));
          } else {
            reject(new Error(res.data?.message || 'Request failed'));
          }
        },
        fail: (err) => {
          reject(new Error(`Network error: ${err.errMsg}`));
        }
      });
    });
  }
  
  get(endpoint, options) {
    return this.request('GET', endpoint, {}, options);
  }
  
  post(endpoint, data, options) {
    return this.request('POST', endpoint, data, options);
  }
  
  put(endpoint, data, options) {
    return this.request('PUT', endpoint, data, options);
  }
  
  delete(endpoint, options) {
    return this.request('DELETE', endpoint, {}, options);
  }
}

module.exports = new HttpClient(process.env.API_BASE_URL);
```

### API服务层

```javascript
// services/appointmentService.js
const http = require('../utils/request');

const AppointmentService = {
  // 获取预约列表
  async getAppointments(page = 1, pageSize = 10) {
    return http.get('/appointments', {
      data: { page, pageSize }
    });
  },
  
  // 获取预约详情
  async getAppointmentDetail(appointmentId) {
    return http.get(`/appointments/${appointmentId}`);
  },
  
  // 创建预约
  async createAppointment(data) {
    return http.post('/appointments', data);
  },
  
  // 取消预约
  async cancelAppointment(appointmentId, reason = '') {
    return http.put(`/appointments/${appointmentId}/cancel`, { reason });
  },
  
  // 获取可用时间槽
  async getAvailableSlots(serviceId, date) {
    return http.get(`/services/${serviceId}/available-slots`, {
      data: { date }
    });
  }
};

module.exports = AppointmentService;
```

## 调试与测试

### 开发者工具配置

1. **下载小红书小程序开发者工具**
2. **项目配置** (project.config.json):
   ```json
   {
     "minProgramVersion": "1.0.0",
     "projectname": "photography-mall",
     "appid": "your-xhs-app-id",
     "setting": {
       "urlCheck": true,
       "es6": true,
       "postcss": true,
       "minified": true,
       "newFeature": true
     }
   }
   ```

### 本地调试

```javascript
// 启用控制台日志
if (process.env.DEBUG) {
  console.log = function(...args) {
    wx.setStorage({
      key: 'debug_log',
      data: (wx.getStorageSync('debug_log') || '') + '\n' + args.join(' ')
    });
  };
}

// 错误捕获
wx.onError((error) => {
  console.error('Global error:', error);
  // 上报错误到服务器
  reportError(error);
});

// 页面性能监控
wx.onMemoryWarning(() => {
  console.warn('Memory warning');
  // 清理缓存
});
```

## 上线流程

### 小红书小程序审核流程

1. **代码提交**: 在开发者工具中上传版本
2. **版本管理**: 设置为体验版本进行测试
3. **提交审核**: 提交审核版本前检查清单
4. **审核期间**: 一般24-48小时
5. **审核通过**: 设置为线上版本

### 审核检查清单

- [ ] 小程序名称、icon符合规范
- [ ] 隐私政策完整
- [ ] 功能描述准确
- [ ] 无违规内容
- [ ] 权限申请合理
- [ ] 用户体验流畅
- [ ] 无崩溃或严重bug
- [ ] 性能指标达标

## 常见问题

### Q: 如何处理小红书小程序中的本地存储大小限制?

A: 小红书小程序本地存储限制为50MB。建议：
- 定期清理过期数据
- 使用云端存储保存大型数据
- 优化数据结构

### Q: 如何调用小红书的云存储API?

A: 使用官方提供的SDK：
```javascript
const XHS_SDK = require('xhs-sdk');
const storage = new XHS_SDK.CloudStorage();
storage.uploadFile(filePath, fileKey);
```

### Q: 如何处理小程序在小红书内的分享?

A: 使用 `wx.shareCompareMessageWrap` API进行小红书特定分享。

## 参考资源

- [小红书小程序官方文档](https://developers.xiaohongshu.com/docs/miniapp)
- [小红书API文档](https://developers.xiaohongshu.com/api-docs)
- [小红书小程序SDK](https://github.com/xiaohongshu/xhs-miniapp-sdk)

---

**文档版本**: 1.0
**最后更新**: 2026年4月8日
**维护者**: 开发团队
