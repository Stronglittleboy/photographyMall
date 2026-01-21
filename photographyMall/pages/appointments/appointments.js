// appointments.js
const { api, handleApiError } = require('../../utils/api.js');
const mockData = require('../../utils/mock.js');

Page({
  data: {
    appointments: [],
    loading: true,
    userId: null // 用户ID，实际应从登录状态获取
  },

  onLoad() {
    this.loadAppointments();
  },

  async loadAppointments() {
    this.setData({ loading: true });
    
    try {
      // 获取用户ID（实际应从登录状态或本地存储获取）
      const userId = this.getUserId();
      
      let appointments = [];
      if (userId) {
        // 如果有用户ID，获取用户的预约记录
        appointments = await api.user.getAppointments(userId);
      } else {
        // 如果没有用户ID，使用mock数据
        console.warn('未获取到用户ID，使用mock数据');
        appointments = mockData.userAppointments;
      }
      
      // 处理预约数据格式
      const formattedAppointments = appointments.map(appointment => ({
        ...appointment,
        statusText: this.getStatusText(appointment.status),
        appointmentTimeText: this.formatDateTime(appointment.appointmentTime)
      }));
      
      this.setData({
        appointments: formattedAppointments,
        loading: false
      });
      
    } catch (error) {
      console.error('加载预约列表失败:', error);
      handleApiError(error);
      
      // 降级使用mock数据
      this.setData({
        appointments: mockData.userAppointments,
        loading: false
      });
    }
  },

  // 获取用户ID（从全局状态或本地存储获取）
  getUserId() {
    // 首先尝试从全局状态获取
    const app = getApp();
    const userInfo = app.getUserInfo();
    
    if (userInfo && userInfo.userId) {
      return userInfo.userId;
    }
    
    // 如果全局状态没有，尝试从本地存储获取
    try {
      const storedUserInfo = xhs.getStorageSync('userInfo');
      return storedUserInfo ? storedUserInfo.userId : null;
    } catch (error) {
      console.warn('获取用户ID失败:', error);
      return null;
    }
  },

  // 获取状态文本
  getStatusText(status) {
    const statusMap = {
      'PENDING': '待确认',
      'CONFIRMED': '已确认',
      'COMPLETED': '已完成',
      'CANCELLED': '已取消'
    };
    return statusMap[status] || status;
  },

  // 格式化日期时间
  formatDateTime(dateTimeStr) {
    if (!dateTimeStr) return '';
    
    try {
      const date = new Date(dateTimeStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hour = String(date.getHours()).padStart(2, '0');
      const minute = String(date.getMinutes()).padStart(2, '0');
      
      return `${year}-${month}-${day} ${hour}:${minute}`;
    } catch (error) {
      console.error('日期格式化失败:', error);
      return dateTimeStr;
    }
  },

  // 查看预约详情
  onAppointmentDetail(e) {
    const appointmentId = e.currentTarget.dataset.id;
    const appointmentNo = e.currentTarget.dataset.appointmentNo;
    
    if (appointmentNo) {
      // 跳转到预约详情页面（如果有的话）
      xhs.navigateTo({
        url: `/pages/appointment-detail/appointment-detail?appointmentNo=${appointmentNo}`
      });
    } else {
      xhs.showToast({
        title: '查看预约详情',
        icon: 'none'
      });
    }
  },

  // 取消预约
  async onCancelAppointment(e) {
    const appointmentId = e.currentTarget.dataset.id;
    const appointmentNo = e.currentTarget.dataset.appointmentNo;
    
    xhs.showModal({
      title: '确认取消',
      content: '确定要取消这个预约吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await api.appointments.cancel(appointmentId, '用户主动取消');
            
            xhs.showToast({
              title: '取消成功',
              icon: 'success'
            });
            
            // 重新加载预约列表
            this.loadAppointments();
            
          } catch (error) {
            console.error('取消预约失败:', error);
            handleApiError(error);
          }
        }
      }
    });
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadAppointments().finally(() => {
      xhs.stopPullDownRefresh();
    });
  }
});