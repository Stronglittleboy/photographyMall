// profile.js
const { api, handleApiError } = require('../../utils/api.js');
const xhsAuth = require('../../utils/xhsAuthSimple.js'); // 使用简化版本

Page({
  data: {
    userInfo: null,
    isLoggedIn: false,
    appointmentCount: 0,
    loading: true,
    menuItems: [
      {
        icon: '📅', 
        title: '我的预约',
        url: '/pages/appointments/appointments',
        needLogin: true
      },
      {
        icon: '📋',
        title: '我的订单',
        url: '/pages/orders/orders',
        needLogin: true
      },
      {
        icon: '👥',
        title: '推荐朋友',
        action: 'share'
      },
      {
        icon: '📞',
        title: '联系商户',
        action: 'contact'
      },
      {
        icon: '💬',
        title: '意见反馈',
        url: '/pages/feedback/feedback'
      },
      {
        icon: '📄',
        title: '用户服务协议',
        url: '/pages/agreement/agreement'
      }
    ]
  },

  onLoad() {
    this.loadUserProfile();
  },

  onShow() {
    // 每次显示页面时刷新用户信息
    this.loadUserProfile();
  },

  /**
   * 加载用户资料
   */
  async loadUserProfile() {
    this.setData({ loading: true });
    
    try {
      // 检查登录状态
      const isLoggedIn = xhsAuth.isLoggedIn();
      const userInfo = xhsAuth.getUserInfo();
      
      console.log('当前登录状态:', isLoggedIn, userInfo);
      
      this.setData({
        isLoggedIn: isLoggedIn,
        userInfo: userInfo || {
          nickName: '游客用户',
          avatarUrl: 'https://picsum.photos/100/100?random=20'
        }
      });
      
      // 如果已登录，获取用户预约数量
      if (isLoggedIn && userInfo && userInfo.userId) {
        await this.loadAppointmentCount(userInfo.userId);
      }
      
    } catch (error) {
      console.error('加载用户资料失败:', error);
      // 设置默认用户信息
      this.setData({
        userInfo: {
          nickName: '游客用户',
          avatarUrl: 'https://picsum.photos/100/100?random=20'
        },
        isLoggedIn: false
      });
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * 用户信息区域点击事件
   */
  async onUserInfoTap() {
    const { isLoggedIn } = this.data;
    
    if (!isLoggedIn) {
      // 未登录，执行登录
      await this.performLogin();
    } else {
      // 已登录，显示用户操作菜单
      this.showUserMenu();
    }
  },

  /**
   * 执行登录操作
   */
  async performLogin() {
    console.log('开始执行登录操作...');
    
    xhs.showLoading({ 
      title: '登录中...',
      mask: true 
    });
    
    try {
      const loginResult = await xhsAuth.performLogin();
      
      if (loginResult.success) {
        console.log('登录成功:', loginResult.data);
        
        xhs.showToast({
          title: '登录成功',
          icon: 'success',
          duration: 2000
        });
        
        // 刷新页面数据
        await this.loadUserProfile();
        
        // 如果是新用户，显示欢迎信息
        if (loginResult.data.isNewUser) {
          setTimeout(() => {
            xhs.showModal({
              title: '欢迎使用',
              content: '欢迎来到蔓莎公主摄影工作室！您可以在这里预约拍摄服务。',
              showCancel: false,
              confirmText: '开始体验'
            });
          }, 2500);
        }
        
      } else {
        console.error('登录失败:', loginResult.error);
        
        xhs.showModal({
          title: '登录失败',
          content: loginResult.message || '登录失败，请稍后重试',
          showCancel: false,
          confirmText: '知道了'
        });
      }
      
    } catch (error) {
      console.error('登录过程出错:', error);
      
      xhs.showModal({
        title: '登录出错',
        content: '登录过程中出现错误，请稍后重试',
        showCancel: false,
        confirmText: '知道了'
      });
      
    } finally {
      xhs.hideLoading();
    }
  },

  /**
   * 显示用户操作菜单
   */
  showUserMenu() {
    const { userInfo } = this.data;
    
    xhs.showActionSheet({
      itemList: ['查看个人信息', '退出登录'],
      success: (res) => {
        if (res.tapIndex === 0) {
          // 查看个人信息
          this.showUserInfo();
        } else if (res.tapIndex === 1) {
          // 退出登录
          this.confirmLogout();
        }
      }
    });
  },

  /**
   * 显示用户信息详情
   */
  showUserInfo() {
    const { userInfo } = this.data;
    
    const infoText = [
      `昵称：${userInfo.nickName || '未设置'}`,
      `用户ID：${userInfo.userId || '未知'}`,
      userInfo.phone ? `手机号：${userInfo.phone}` : '手机号：未绑定',
      `注册时间：${userInfo.isNewUser ? '刚刚注册' : '老用户'}`
    ].join('\n');
    
    xhs.showModal({
      title: '个人信息',
      content: infoText,
      showCancel: false,
      confirmText: '知道了'
    });
  },

  /**
   * 确认退出登录
   */
  confirmLogout() {
    xhs.showModal({
      title: '确认退出',
      content: '退出登录后将无法查看个人预约记录，确定要退出吗？',
      confirmText: '退出',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) {
          this.performLogout();
        }
      }
    });
  },

  /**
   * 执行退出登录
   */
  performLogout() {
    console.log('执行退出登录...');
    
    // 清理登录状态
    xhsAuth.logout();
    
    // 刷新页面状态
    this.loadUserProfile();
    
    xhs.showToast({
      title: '已退出登录',
      icon: 'success'
    });
  },

  /**
   * 加载用户预约数量
   */
  async loadAppointmentCount(userId) {
    try {
      // 这里可以调用API获取用户预约数量
      // const appointments = await api.user.getAppointments(userId);
      // this.setData({
      //   appointmentCount: appointments ? appointments.length : 0
      // });
      
      // 暂时设置为0
      this.setData({
        appointmentCount: 0
      });
      
    } catch (error) {
      console.warn('获取预约数量失败:', error);
      this.setData({ appointmentCount: 0 });
    }
  },

  // 点击菜单项
  onMenuTap(e) {
    const item = e.currentTarget.dataset.item;
    
    // 检查是否需要登录
    if (item.needLogin && !this.data.isLoggedIn) {
      xhs.showModal({
        title: '需要登录',
        content: '请先登录后使用此功能',
        confirmText: '去登录',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            this.performLogin();
          }
        }
      });
      return;
    }
    
    if (item.url) {
      xhs.navigateTo({
        url: item.url
      });
    } else if (item.action === 'share') {
      this.onShare();
    } else if (item.action === 'contact') {
      this.onContact();
    }
  },

  // 分享功能
  onShare() {
    xhs.showShareMenu({
      withShareTicket: true
    });
  },

  // 联系商户
  onContact() {
    xhs.showModal({
      title: '联系商户',
      content: '客服电话：400-123-4567\n营业时间：9:00-21:00\n地址：北京市朝阳区XX路XX号',
      showCancel: false,
      confirmText: '知道了'
    });
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadUserProfile().finally(() => {
      xhs.stopPullDownRefresh();
    });
  }
});