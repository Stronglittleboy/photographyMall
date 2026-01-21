// api.js - API调用封装

// 根据环境设置API基础地址
const getApiBaseURL = () => {
  // 在生产环境或者需要连接服务器时使用完整域名
  if (typeof window !== 'undefined' && window.location.hostname !== 'localhost') {
    return 'https://wangliang.dns.army:16671/api/v1'
  }
  // 开发环境使用localhost
  return 'http://localhost:8080/api/v1'
}

const API_BASE_URL = getApiBaseURL()

/**
 * 统一的API请求封装
 */
function request(url, options = {}) {
  return new Promise((resolve, reject) => {
    const defaultOptions = {
      method: 'GET',
      header: {
        'Content-Type': 'application/json'
      },
      timeout: 10000
    };

    const requestOptions = {
      ...defaultOptions,
      ...options,
      url: `${API_BASE_URL}${url}`,
      success: (res) => {
        console.log('API响应:', res);
        if (res.statusCode === 200) {
          // 检查响应数据格式
          if (res.data && res.data.success) {
            resolve(res.data.data); // 返回实际数据
          } else {
            resolve(res.data); // 兼容其他格式
          }
        } else {
          console.error('API请求失败:', res);
          reject(new Error(`请求失败: ${res.statusCode}`));
        }
      },
      fail: (err) => {
        console.error('API请求错误:', err);
        reject(err);
      }
    };

    xhs.request(requestOptions);
  });
}

/**
 * 处理图片URL，确保返回完整的访问地址
 */
function processImageUrl(imageUrl) {
  if (!imageUrl) return '';
  
  // 如果已经是完整URL，直接返回
  if (imageUrl.startsWith('http')) {
    return imageUrl;
  }
  
  // 如果是相对路径，拼接完整域名
  const baseURL = API_BASE_URL.replace('/api/v1', '');
  return baseURL + imageUrl;
}

/**
 * API接口定义
 */
const api = {
  // 店铺信息相关
  shop: {
    // 获取店铺基本信息
    getInfo() {
      return request('/shop/info');
    },
    
    // 更新店铺信息 (管理端)
    updateInfo(data) {
      return request('/shop/info', {
        method: 'PUT',
        data: JSON.stringify(data)
      });
    }
  },

  // 服务相关
  services: {
    // 获取优惠信息 - 对接后端 DiscountController
    getDiscounts() {
      return request('/services/discounts');
    },
    
    // 获取商品分类 - 对接后端 ServiceCategoryController
    getCategories() {
      return request('/services/categories');
    },
    
    // 获取预约服务 - 对接后端 ServiceController
    getBookingServices() {
      return request('/services/booking');
    },
    
    // 获取服务详情 - 对接后端 ServiceController
    getServiceDetail(id) {
      return request(`/services/booking/${id}`);
    }
  },

  // 用户相关
  user: {
    // 小红书登录 - 对接后端 AuthController
    login(loginData) {
      return request('/auth/xiaohongshu/login', {
        method: 'POST',
        data: JSON.stringify(loginData)
      });
    },
    
    // 获取用户订单 - 暂未实现
    getOrders() {
      return request('/user/orders');
    },
    
    // 获取用户预约 - 对接后端 UserController
    getAppointments(userId) {
      const params = userId ? `?userId=${userId}` : '';
      return request(`/user/appointments${params}`);
    },
    
    // 提交用户反馈 - 暂未实现
    submitFeedback(data) {
      return request('/user/feedback', {
        method: 'POST',
        data: JSON.stringify(data)
      });
    }
  },

  // 预约相关
  appointments: {
    // 创建预约
    create(data) {
      return request('/appointments', {
        method: 'POST',
        data: JSON.stringify(data)
      });
    },
    
    // 获取预约详情
    getDetail(appointmentNo) {
      return request(`/appointments/${appointmentNo}`);
    },
    
    // 获取用户预约列表
    getUserAppointments(userId) {
      return request(`/appointments/user/${userId}`);
    },
    
    // 获取可用时间段
    getAvailableTimeSlots(date, duration = 60) {
      return request(`/appointments/available-slots?date=${date}&duration=${duration}`);
    },
    
    // 更新预约状态 (管理员)
    updateStatus(appointmentId, status, notes) {
      const params = new URLSearchParams({ status });
      if (notes) params.append('notes', notes);
      return request(`/appointments/${appointmentId}/status?${params.toString()}`, {
        method: 'PUT'
      });
    },
    
    // 取消预约
    cancel(appointmentId, reason) {
      const params = new URLSearchParams();
      if (reason) params.append('reason', reason);
      return request(`/appointments/${appointmentId}/cancel?${params.toString()}`, {
        method: 'PUT'
      });
    },
    
    // 管理员接口
    admin: {
      // 分页查询预约
      getList(page = 1, size = 10, status, date, startDate, endDate) {
        const params = new URLSearchParams({ page: page.toString(), size: size.toString() });
        if (status) params.append('status', status);
        if (date) params.append('date', date);
        if (startDate) params.append('startDate', startDate);
        if (endDate) params.append('endDate', endDate);
        
        return request(`/appointments/admin/list?${params.toString()}`);
      },
      
      // 获取预约统计
      getStats(startDate, endDate) {
        const params = new URLSearchParams();
        if (startDate) params.append('startDate', startDate);
        if (endDate) params.append('endDate', endDate);
        
        return request(`/appointments/admin/stats?${params.toString()}`);
      },
      
      // 获取预约日历
      getCalendar(year, month) {
        return request(`/appointments/admin/calendar?year=${year}&month=${month}`);
      }
    }
  },

  // 预约相关 (保持向后兼容)
  booking: {
    // 创建预约
    create(data) {
      return request('/appointments', {
        method: 'POST',
        data: JSON.stringify(data)
      });
    },
    
    // 获取预约详情
    getDetail(appointmentNo) {
      return request(`/appointments/${appointmentNo}`);
    }
  }
};

/**
 * 错误处理
 */
function handleApiError(error) {
  console.error('API调用失败:', error);
  
  let message = '网络请求失败，请稍后重试';
  
  if (error.errMsg) {
    if (error.errMsg.includes('timeout')) {
      message = '请求超时，请检查网络连接';
    } else if (error.errMsg.includes('fail')) {
      message = '网络连接失败，请检查网络设置';
    }
  }
  
  xhs.showToast({
    title: message,
    icon: 'none',
    duration: 2000
  });
  
  return Promise.reject(error);
}

module.exports = {
  api,
  handleApiError,
  processImageUrl,
  getApiBaseURL
};