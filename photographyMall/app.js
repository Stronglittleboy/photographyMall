// app.js
App({
  onLaunch() {
    console.log('小程序启动');
    
    // 小红书登录
    xhs.login({
      success: res => {
        console.log('登录成功', res.code);
        // 发送 res.code 到后台换取 openId, sessionKey, unionId
        this.globalData.loginCode = res.code;
      },
      fail: err => {
        console.error('登录失败', err);
      }
    });

    // 获取系统信息
    xhs.getSystemInfo({
      success: res => {
        this.globalData.systemInfo = res;
      }
    });
  },

  onShow() {
    console.log('小程序显示');
  },

  onHide() {
    console.log('小程序隐藏');
  },

  globalData: {
    userInfo: null,
    loginCode: null,
    systemInfo: null,
    // API基础地址（开发阶段暂时为空）
    apiBaseUrl: '',
    // 当前版本
    version: '1.0.0'
  }
});