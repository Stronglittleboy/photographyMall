// profile.js
const mockData = require('../../utils/mock.js');

Page({
  data: {
    userInfo: {
      avatarUrl: 'https://picsum.photos/100/100?random=20',
      nickName: '用户昵称',
      phone: '138****8888'
    },
    menuItems: [
      {
        icon: '📋',
        title: '我的订单',
        url: '/pages/orders/orders'
      },
      {
        icon: '📅', 
        title: '我的预约',
        url: '/pages/appointments/appointments'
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
    // 这里可以获取用户信息
  },

  // 点击菜单项
  onMenuTap(e) {
    const item = e.currentTarget.dataset.item;
    
    // 检查是否是需要登录的功能
    if (item.title === '我的订单' || item.title === '我的预约') {
      xhs.showModal({
        title: '提示',
        content: '登录服务暂不可用',
        showCancel: false,
        confirmText: '知道了'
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
      content: '客服电话：400-123-4567\n营业时间：9:00-21:00',
      showCancel: false,
      confirmText: '知道了'
    });
  },

  // 获取用户信息
  getUserProfile() {
    xhs.getUserProfile({
      desc: '用于完善用户资料',
      success: (res) => {
        this.setData({
          userInfo: res.userInfo
        });
      }
    });
  }
});