/**
 * 小红书登录认证工具类 - 简化版本
 * 专门用于开发和测试环境，避免API兼容性问题
 * 
 * @author Kiro
 * @since 2026-01-06
 */

const urlUtil = require('./urlUtil.js');

/**
 * 小红书登录管理器 - 简化版本
 */
class XhsAuthManagerSimple {
  constructor() {
    this.isLoggingIn = false;
    this.loginPromise = null;
  }

  /**
   * 执行小红书登录流程 - 简化版本
   * 
   * @returns {Promise<Object>} 登录结果
   */
  async performLogin() {
    // 防止重复登录
    if (this.isLoggingIn && this.loginPromise) {
      console.log('登录正在进行中，等待结果...');
      return this.loginPromise;
    }

    this.isLoggingIn = true;
    
    this.loginPromise = this._executeSimpleLogin();
    
    try {
      const result = await this.loginPromise;
      return result;
    } finally {
      this.isLoggingIn = false;
      this.loginPromise = null;
    }
  }

  /**
   * 执行简化登录逻辑
   * 
   * @private
   * @returns {Promise<Object>} 登录结果
   */
  async _executeSimpleLogin() {
    try {
      console.log('开始简化登录流程...');

      // 第一步：调用小红书登录API获取code
      const loginResult = await this._callXhsLogin();
      
      if (!loginResult.success) {
        throw new Error(loginResult.errMsg || '小红书登录失败');
      }

      console.log('小红书登录成功，获取到code:', loginResult.code);

      // 第二步：生成模拟用户信息（避免getUserInfo API问题）
      const userInfo = this._generateMockUserInfo();
      
      console.log('生成用户信息:', userInfo);

      // 第三步：发送到后端进行认证
      const authResult = await this._authenticateWithBackend({
        code: loginResult.code,
        userInfo: userInfo
      });

      console.log('后端认证成功:', authResult);

      // 第四步：保存登录状态
      this._saveLoginState(authResult);

      return {
        success: true,
        data: authResult,
        message: '登录成功'
      };

    } catch (error) {
      console.error('登录失败:', error);
      
      // 清理登录状态
      this._clearLoginState();
      
      return {
        success: false,
        error: error.message || '登录失败',
        message: error.message || '登录失败，请稍后重试'
      };
    }
  }

  /**
   * 调用小红书登录API
   * 
   * @private
   * @returns {Promise<Object>} 小红书登录结果
   */
  _callXhsLogin() {
    return new Promise((resolve, reject) => {
      console.log('调用xhs.login...');
      
      try {
        xhs.login({
          success: (res) => {
            console.log('xhs.login成功:', res);
            resolve({
              success: true,
              code: res.code,
              errMsg: res.errMsg
            });
          },
          fail: (err) => {
            console.error('xhs.login失败:', err);
            resolve({
              success: false,
              errMsg: err.errMsg || '小红书登录失败'
            });
          }
        });
      } catch (error) {
        console.error('xhs.login调用异常:', error);
        resolve({
          success: false,
          errMsg: '登录API调用异常'
        });
      }
    });
  }

  /**
   * 生成模拟用户信息
   * 
   * @private
   * @returns {Object} 用户信息
   */
  _generateMockUserInfo() {
    const timestamp = Date.now();
    const randomId = Math.floor(Math.random() * 1000);
    
    return {
      nickName: `小红书用户${randomId}`,
      avatarUrl: `https://picsum.photos/100/100?random=${timestamp}`,
      gender: Math.floor(Math.random() * 3), // 0-未知，1-男，2-女
      city: '北京市',
      province: '北京',
      country: '中国'
    };
  }

  /**
   * 向后端发送认证请求
   * 
   * @private
   * @param {Object} loginData 登录数据
   * @returns {Promise<Object>} 认证结果
   */
  async _authenticateWithBackend(loginData) {
    const apiUrl = urlUtil.buildApiUrl('/api/v1/auth/xiaohongshu/login');
    
    console.log('向后端发送认证请求:', apiUrl);
    
    // 生成一个基于code的openId（模拟）
    const openId = `xhs_${loginData.code}_${Date.now()}`;
    
    const requestData = {
      code: loginData.code,
      openId: openId, // 添加openId字段
      nickName: loginData.userInfo.nickName,
      avatarUrl: loginData.userInfo.avatarUrl,
      gender: loginData.userInfo.gender,
      city: loginData.userInfo.city,
      province: loginData.userInfo.province,
      country: loginData.userInfo.country
    };
    
    console.log('请求数据:', requestData);
    
    return new Promise((resolve, reject) => {
      xhs.request({
        url: apiUrl,
        method: 'POST',
        header: {
          'Content-Type': 'application/json'
        },
        data: requestData,
        success: (res) => {
          console.log('后端认证响应:', res);
          
          if (res.statusCode === 200 && res.data.success) {
            resolve(res.data.data);
          } else {
            reject(new Error(res.data.message || '后端认证失败'));
          }
        },
        fail: (err) => {
          console.error('后端认证请求失败:', err);
          reject(new Error('网络请求失败，请检查网络连接'));
        }
      });
    });
  }

  /**
   * 保存登录状态到本地存储
   * 
   * @private
   * @param {Object} authResult 认证结果
   */
  _saveLoginState(authResult) {
    try {
      // 保存用户信息
      xhs.setStorageSync('userInfo', {
        userId: authResult.userId,
        nickName: authResult.nickName,
        avatarUrl: authResult.avatarUrl,
        phone: authResult.phone,
        isNewUser: authResult.isNewUser
      });

      // 保存Token
      xhs.setStorageSync('accessToken', authResult.accessToken);
      xhs.setStorageSync('refreshToken', authResult.refreshToken);
      
      // 保存登录状态
      xhs.setStorageSync('isLoggedIn', true);
      xhs.setStorageSync('loginTime', Date.now());

      console.log('登录状态已保存到本地存储');
      
    } catch (error) {
      console.error('保存登录状态失败:', error);
    }
  }

  /**
   * 清理登录状态
   * 
   * @private
   */
  _clearLoginState() {
    try {
      xhs.removeStorageSync('userInfo');
      xhs.removeStorageSync('accessToken');
      xhs.removeStorageSync('refreshToken');
      xhs.removeStorageSync('isLoggedIn');
      xhs.removeStorageSync('loginTime');
      
      console.log('登录状态已清理');
      
    } catch (error) {
      console.error('清理登录状态失败:', error);
    }
  }

  /**
   * 检查登录状态
   * 
   * @returns {boolean} 是否已登录
   */
  isLoggedIn() {
    try {
      const isLoggedIn = xhs.getStorageSync('isLoggedIn');
      const accessToken = xhs.getStorageSync('accessToken');
      const loginTime = xhs.getStorageSync('loginTime');
      
      // 检查登录状态和Token是否存在
      if (!isLoggedIn || !accessToken) {
        return false;
      }
      
      // 检查登录是否过期（24小时）
      const now = Date.now();
      const loginDuration = now - (loginTime || 0);
      const maxDuration = 24 * 60 * 60 * 1000; // 24小时
      
      if (loginDuration > maxDuration) {
        console.log('登录已过期，需要重新登录');
        this._clearLoginState();
        return false;
      }
      
      return true;
      
    } catch (error) {
      console.error('检查登录状态失败:', error);
      return false;
    }
  }

  /**
   * 获取用户信息
   * 
   * @returns {Object|null} 用户信息
   */
  getUserInfo() {
    try {
      if (!this.isLoggedIn()) {
        return null;
      }
      
      return xhs.getStorageSync('userInfo');
      
    } catch (error) {
      console.error('获取用户信息失败:', error);
      return null;
    }
  }

  /**
   * 登出
   */
  logout() {
    console.log('执行登出操作');
    this._clearLoginState();
  }

  /**
   * 获取访问Token
   * 
   * @returns {string|null} 访问Token
   */
  getAccessToken() {
    try {
      if (!this.isLoggedIn()) {
        return null;
      }
      
      return xhs.getStorageSync('accessToken');
      
    } catch (error) {
      console.error('获取访问Token失败:', error);
      return null;
    }
  }
}

// 创建单例实例
const xhsAuthManagerSimple = new XhsAuthManagerSimple();

module.exports = {
  xhsAuthManagerSimple,
  
  // 导出便捷方法
  performLogin: () => xhsAuthManagerSimple.performLogin(),
  isLoggedIn: () => xhsAuthManagerSimple.isLoggedIn(),
  getUserInfo: () => xhsAuthManagerSimple.getUserInfo(),
  logout: () => xhsAuthManagerSimple.logout(),
  getAccessToken: () => xhsAuthManagerSimple.getAccessToken()
};