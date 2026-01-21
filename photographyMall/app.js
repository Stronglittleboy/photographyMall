// app.js
const { api, handleApiError } = require('./utils/api.js');
const xhsAuth = require('./utils/xhsAuthSimple.js'); // 使用简化版本

App({
  onLaunch() {
    console.log('蔓莎公主摄影小程序启动');
    
    // 初始化应用
    this.initApp();

    // 获取系统信息
    xhs.getSystemInfo({
      success: res => {
        this.globalData.systemInfo = res;
        console.log('系统信息:', res);
      }
    });
  },

  onShow() {
    console.log('小程序显示');
  },

  onHide() {
    console.log('小程序隐藏');
  },

  /**
   * 初始化应用
   */
  initApp() {
    try {
      // 检查登录状态
      const isLoggedIn = xhsAuth.isLoggedIn();
      console.log('应用启动时登录状态:', isLoggedIn);
      
      if (isLoggedIn) {
        // 如果已登录，获取用户信息
        const userInfo = xhsAuth.getUserInfo();
        this.globalData.userInfo = userInfo;
        console.log('已登录用户信息:', userInfo);
      }
      
    } catch (error) {
      console.error('应用初始化失败:', error);
    }
  },

  /**
   * 执行小红书登录
   */
  async performXhsLogin() {
    console.log('执行小红书登录...');
    
    try {
      const loginResult = await xhsAuth.performLogin();
      
      if (loginResult.success) {
        console.log('全局登录成功:', loginResult.data);
        
        // 更新全局用户信息
        this.globalData.userInfo = {
          userId: loginResult.data.userId,
          nickName: loginResult.data.nickName,
          avatarUrl: loginResult.data.avatarUrl,
          phone: loginResult.data.phone,
          isNewUser: loginResult.data.isNewUser
        };
        
        // 触发登录成功事件
        this.onLoginSuccess(loginResult.data);
        
        return loginResult.data;
      } else {
        throw new Error(loginResult.message || '登录失败');
      }
      
    } catch (error) {
      console.error('全局登录失败:', error);
      throw error;
    }
  },

  /**
   * 登录成功回调
   */
  onLoginSuccess(userData) {
    console.log('处理登录成功事件:', userData);
    
    // 如果是新用户，显示欢迎提示
    if (userData.isNewUser) {
      setTimeout(() => {
        xhs.showToast({
          title: '欢迎使用蔓莎公主摄影',
          icon: 'none',
          duration: 2000
        });
      }, 1000);
    }
  },

  /**
   * 获取用户信息
   */
  getUserInfo() {
    // 优先返回内存中的用户信息，否则从xhsAuth获取
    return this.globalData.userInfo || xhsAuth.getUserInfo();
  },

  /**
   * 检查登录状态
   */
  isLoggedIn() {
    return xhsAuth.isLoggedIn();
  },

  /**
   * 登出
   */
  logout() {
    console.log('执行全局登出');
    
    // 清理全局用户信息
    this.globalData.userInfo = null;
    
    // 调用xhsAuth登出
    xhsAuth.logout();
    
    console.log('用户已登出');
  },

  /**
   * 获取访问Token
   */
  getAccessToken() {
    return xhsAuth.getAccessToken();
  },

  globalData: {
    userInfo: null,
    systemInfo: null,
    // 当前版本
    version: '1.0.0',
    // 应用名称
    appName: '蔓莎公主摄影工作室'
  }
});