// debug.js
const xhsAuth = require('../../utils/xhsAuthSimple.js');
const urlUtil = require('../../utils/urlUtil.js');

Page({
  data: {
    isLoggedIn: false,
    userInfo: null,
    loading: false,
    logs: []
  },

  onLoad() {
    this.addLog('调试页面加载');
    this.refreshStatus();
  },

  onShow() {
    this.refreshStatus();
  },

  /**
   * 添加日志
   */
  addLog(message) {
    const now = new Date();
    const timeStr = `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}:${now.getSeconds().toString().padStart(2, '0')}`;
    
    const logs = this.data.logs;
    logs.unshift({
      time: timeStr,
      message: message
    });
    
    // 只保留最近20条日志
    if (logs.length > 20) {
      logs.splice(20);
    }
    
    this.setData({ logs });
    console.log(`[DEBUG] ${message}`);
  },

  /**
   * 刷新登录状态
   */
  refreshStatus() {
    try {
      const isLoggedIn = xhsAuth.isLoggedIn();
      const userInfo = xhsAuth.getUserInfo();
      
      this.setData({
        isLoggedIn: isLoggedIn,
        userInfo: userInfo
      });
      
      this.addLog(`状态刷新: ${isLoggedIn ? '已登录' : '未登录'}`);
      
      if (userInfo) {
        this.addLog(`用户信息: ${userInfo.nickName} (ID: ${userInfo.userId})`);
      }
      
    } catch (error) {
      this.addLog(`状态刷新失败: ${error.message}`);
    }
  },

  /**
   * 测试登录
   */
  async testLogin() {
    this.addLog('开始测试登录...');
    this.setData({ loading: true });
    
    try {
      const loginResult = await xhsAuth.performLogin();
      
      if (loginResult.success) {
        this.addLog('登录测试成功');
        this.addLog(`用户ID: ${loginResult.data.userId}`);
        this.addLog(`用户昵称: ${loginResult.data.nickName}`);
        this.addLog(`是否新用户: ${loginResult.data.isNewUser ? '是' : '否'}`);
        
        xhs.showToast({
          title: '登录成功',
          icon: 'success'
        });
        
        // 刷新状态
        this.refreshStatus();
        
      } else {
        this.addLog(`登录测试失败: ${loginResult.message}`);
        
        xhs.showModal({
          title: '登录失败',
          content: loginResult.message || '登录失败，请查看日志',
          showCancel: false
        });
      }
      
    } catch (error) {
      this.addLog(`登录测试异常: ${error.message}`);
      
      xhs.showModal({
        title: '登录异常',
        content: error.message,
        showCancel: false
      });
      
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * 测试登出
   */
  testLogout() {
    this.addLog('执行登出测试...');
    
    try {
      xhsAuth.logout();
      this.addLog('登出成功');
      
      xhs.showToast({
        title: '已登出',
        icon: 'success'
      });
      
      // 刷新状态
      this.refreshStatus();
      
    } catch (error) {
      this.addLog(`登出失败: ${error.message}`);
    }
  },

  /**
   * 清理存储
   */
  clearStorage() {
    this.addLog('清理本地存储...');
    
    try {
      xhs.removeStorageSync('userInfo');
      xhs.removeStorageSync('accessToken');
      xhs.removeStorageSync('refreshToken');
      xhs.removeStorageSync('isLoggedIn');
      xhs.removeStorageSync('loginTime');
      
      this.addLog('存储清理完成');
      
      xhs.showToast({
        title: '存储已清理',
        icon: 'success'
      });
      
      // 刷新状态
      this.refreshStatus();
      
    } catch (error) {
      this.addLog(`存储清理失败: ${error.message}`);
    }
  },

  /**
   * 测试后端连接
   */
  async testBackendConnection() {
    this.addLog('测试后端连接...');
    
    try {
      const healthUrl = urlUtil.buildApiUrl('/actuator/health');
      this.addLog(`请求地址: ${healthUrl}`);
      
      const result = await this.makeRequest(healthUrl, 'GET');
      
      if (result.success) {
        this.addLog('后端连接正常');
        xhs.showToast({
          title: '连接正常',
          icon: 'success'
        });
      } else {
        this.addLog(`后端连接失败: ${result.error}`);
        xhs.showToast({
          title: '连接失败',
          icon: 'error'
        });
      }
      
    } catch (error) {
      this.addLog(`连接测试异常: ${error.message}`);
    }
  },

  /**
   * 测试登录API
   */
  async testLoginAPI() {
    this.addLog('测试登录API...');
    
    try {
      const validateUrl = urlUtil.buildApiUrl('/api/v1/auth/validate');
      const accessToken = xhsAuth.getAccessToken();
      
      if (!accessToken) {
        this.addLog('未找到访问Token');
        return;
      }
      
      this.addLog(`请求地址: ${validateUrl}`);
      this.addLog(`Token长度: ${accessToken.length}`);
      
      const result = await this.makeRequest(validateUrl, 'GET', null, {
        'Authorization': `Bearer ${accessToken}`
      });
      
      if (result.success) {
        this.addLog('Token验证成功');
        this.addLog(`响应数据: ${JSON.stringify(result.data)}`);
      } else {
        this.addLog(`Token验证失败: ${result.error}`);
      }
      
    } catch (error) {
      this.addLog(`API测试异常: ${error.message}`);
    }
  },

  /**
   * 发送HTTP请求
   */
  makeRequest(url, method = 'GET', data = null, headers = {}) {
    return new Promise((resolve) => {
      const requestConfig = {
        url: url,
        method: method,
        header: {
          'Content-Type': 'application/json',
          ...headers
        },
        success: (res) => {
          resolve({
            success: res.statusCode === 200,
            data: res.data,
            statusCode: res.statusCode,
            error: res.statusCode !== 200 ? `HTTP ${res.statusCode}` : null
          });
        },
        fail: (err) => {
          resolve({
            success: false,
            error: err.errMsg || '请求失败',
            data: null
          });
        }
      };
      
      if (data) {
        requestConfig.data = data;
      }
      
      xhs.request(requestConfig);
    });
  },

  /**
   * 清理日志
   */
  clearLogs() {
    this.setData({ logs: [] });
    this.addLog('日志已清理');
  }
});