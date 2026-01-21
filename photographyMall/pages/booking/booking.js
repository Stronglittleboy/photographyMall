// booking.js
const { api, handleApiError } = require('../../utils/api.js');

Page({
  data: {
    // 服务相关
    serviceInfo: {},
    allServices: [],
    showServiceSelector: false,
    
    // 预约时间相关
    selectedDate: '',
    selectedTime: '',
    availableDates: [],
    availableTimeSlots: [],
    
    // 表单数据
    selectedPeople: 1,
    customerName: '',
    customerPhone: '',
    notes: '',
    
    // 选项数据
    peopleOptions: [1, 2, 3, 4, 5],
    
    // 费用相关
    totalAmount: 0,
    extraFee: 0,
    
    // 表单验证
    formErrors: {},
    
    // 加载状态
    loading: false,
    submitting: false
  },

  onLoad(options) {
    const serviceId = options.serviceId;
    this.loadAllServices();
    if (serviceId) {
      this.loadServiceInfo(serviceId);
    } else {
      this.setData({ showServiceSelector: true });
    }
    this.generateAvailableDates();
  },

  // 加载所有服务
  async loadAllServices() {
    try {
      const services = await api.services.getBookingServices();
      this.setData({
        allServices: services || []
      });
    } catch (error) {
      console.error('加载服务列表失败:', error);
      handleApiError(error);
      // 使用备用数据
      this.setData({
        allServices: [
          {
            id: 1,
            title: '个人写真',
            description: '专业个人写真拍摄',
            price: 299,
            duration: 60
          },
          {
            id: 2,
            title: '情侣写真',
            description: '浪漫情侣写真拍摄',
            price: 499,
            duration: 90
          }
        ]
      });
    }
  },

  // 加载服务信息
  async loadServiceInfo(serviceId) {
    this.setData({ loading: true });
    
    try {
      const service = await api.services.getServiceDetail(serviceId);
      if (service) {
        this.setData({
          serviceInfo: service,
          totalAmount: service.price,
          loading: false
        });
      } else {
        // 从列表中查找
        const foundService = this.data.allServices.find(s => s.id == serviceId);
        if (foundService) {
          this.setData({
            serviceInfo: foundService,
            totalAmount: foundService.price,
            loading: false
          });
        }
      }
    } catch (error) {
      console.error('加载服务信息失败:', error);
      handleApiError(error);
      this.setData({ loading: false });
    }
  },

  // 生成可预约日期（未来30天）
  generateAvailableDates() {
    const dates = [];
    const today = new Date();
    
    for (let i = 1; i <= 30; i++) {
      const date = new Date(today);
      date.setDate(today.getDate() + i);
      
      // 跳过周日（假设周日不营业）
      if (date.getDay() !== 0) {
        const dateStr = this.formatDate(date);
        const displayStr = this.formatDateDisplay(date);
        dates.push({
          value: dateStr,
          display: displayStr,
          weekday: this.getWeekday(date.getDay())
        });
      }
    }
    
    this.setData({ availableDates: dates });
  },

  // 加载可预约时间段
  async loadAvailableTimeSlots() {
    if (!this.data.selectedDate) {
      return;
    }

    try {
      const duration = this.data.serviceInfo.duration || 60;
      const timeSlots = await api.appointments.getAvailableTimeSlots(this.data.selectedDate, duration);
      
      // 转换为前端需要的格式
      const formattedSlots = timeSlots.map(slot => ({
        value: slot,
        display: slot,
        available: true
      }));
      
      this.setData({ availableTimeSlots: formattedSlots });
    } catch (error) {
      console.error('加载可用时间段失败:', error);
      // 使用默认时间段
      const defaultTimeSlots = [
        { value: '09:00-10:00', display: '09:00-10:00', available: true },
        { value: '10:00-11:00', display: '10:00-11:00', available: true },
        { value: '11:00-12:00', display: '11:00-12:00', available: false },
        { value: '14:00-15:00', display: '14:00-15:00', available: true },
        { value: '15:00-16:00', display: '15:00-16:00', available: true },
        { value: '16:00-17:00', display: '16:00-17:00', available: true },
        { value: '17:00-18:00', display: '17:00-18:00', available: false }
      ];
      
      this.setData({ availableTimeSlots: defaultTimeSlots });
    }
  },

  // 选择服务
  onServiceSelect(e) {
    const serviceId = e.currentTarget.dataset.serviceId;
    this.loadServiceInfo(serviceId);
    this.setData({ showServiceSelector: false });
  },

  // 显示服务选择器
  onShowServiceSelector() {
    this.setData({ showServiceSelector: true });
  },

  // 隐藏服务选择器
  onHideServiceSelector() {
    this.setData({ showServiceSelector: false });
  },

  // 选择日期
  onDateSelect(e) {
    const date = e.currentTarget.dataset.date;
    this.setData({
      selectedDate: date,
      selectedTime: '', // 重置时间选择
      'formErrors.date': ''
    });
    
    // 重新加载该日期的可用时间段
    this.loadAvailableTimeSlots();
  },

  // 选择时间
  onTimeSelect(e) {
    const time = e.currentTarget.dataset.time;
    const available = e.currentTarget.dataset.available;
    
    if (!available) {
      xhs.showToast({ title: '该时段不可预约', icon: 'none' });
      return;
    }
    
    this.setData({
      selectedTime: time,
      'formErrors.time': ''
    });
  },

  // 选择人数
  onPeopleSelect(e) {
    const people = e.currentTarget.dataset.people;
    const extraFee = Math.max(0, (people - 1) * 50); // 每增加一人加收50元
    const totalAmount = this.data.serviceInfo.price + extraFee;
    
    this.setData({
      selectedPeople: people,
      extraFee: extraFee,
      totalAmount: totalAmount
    });
  },

  // 输入姓名
  onNameInput(e) {
    const value = e.detail.value.trim();
    this.setData({
      customerName: value,
      'formErrors.name': ''
    });
  },

  // 输入手机号
  onPhoneInput(e) {
    const value = e.detail.value.trim();
    this.setData({
      customerPhone: value,
      'formErrors.phone': ''
    });
  },

  // 输入备注
  onNotesInput(e) {
    this.setData({
      notes: e.detail.value
    });
  },

  // 表单验证
  validateForm() {
    const { serviceInfo, selectedDate, selectedTime, customerName, customerPhone } = this.data;
    const errors = {};
    
    // 验证服务选择
    if (!serviceInfo.id) {
      errors.service = '请选择服务项目';
    }
    
    // 验证日期
    if (!selectedDate) {
      errors.date = '请选择预约日期';
    }
    
    // 验证时间
    if (!selectedTime) {
      errors.time = '请选择预约时间';
    }
    
    // 验证姓名
    if (!customerName) {
      errors.name = '请输入联系人姓名';
    } else if (customerName.length < 2) {
      errors.name = '姓名至少2个字符';
    }
    
    // 验证手机号
    if (!customerPhone) {
      errors.phone = '请输入联系电话';
    } else if (!/^1[3-9]\d{9}$/.test(customerPhone)) {
      errors.phone = '请输入正确的手机号码';
    }
    
    this.setData({ formErrors: errors });
    return Object.keys(errors).length === 0;
  },

  // 确认预约
  onConfirmBooking() {
    if (!this.validateForm()) {
      const firstError = Object.values(this.data.formErrors)[0];
      xhs.showToast({ title: firstError, icon: 'none' });
      return;
    }

    const { serviceInfo, selectedDate, selectedTime, customerName, customerPhone, selectedPeople, notes, totalAmount } = this.data;
    
    xhs.showModal({
      title: '确认预约',
      content: `服务：${serviceInfo.title}\n时间：${selectedDate} ${selectedTime}\n人数：${selectedPeople}人\n总费用：¥${totalAmount}`,
      success: (res) => {
        if (res.confirm) {
          this.submitBooking();
        }
      }
    });
  },

  // 提交预约
  async submitBooking() {
    this.setData({ submitting: true });
    
    const { serviceInfo, selectedDate, selectedTime, customerName, customerPhone, selectedPeople, notes, totalAmount } = this.data;
    
    // 构建预约时间
    const appointmentDateTime = `${selectedDate} ${selectedTime.split('-')[0]}:00`;
    
    // 获取当前登录用户信息
    const app = getApp();
    const userInfo = app.getUserInfo();
    
    const bookingData = {
      serviceId: serviceInfo.id,
      serviceType: serviceInfo.title || serviceInfo.name,
      appointmentTime: appointmentDateTime,
      duration: serviceInfo.duration || 60,
      customerName: customerName,
      customerPhone: customerPhone,
      peopleCount: selectedPeople,
      totalAmount: totalAmount,
      notes: notes,
      userId: userInfo ? userInfo.userId : null, // 如果已登录则传递用户ID
      shopId: 1
    };
    
    console.log('提交预约数据:', bookingData);
    
    try {
      const result = await api.appointments.create(bookingData);
      
      console.log('预约创建成功:', result);
      
      xhs.showModal({
        title: '预约成功',
        content: `预约号：${result.appointmentNo || '系统生成'}\n请保存好预约号，方便查询预约状态`,
        showCancel: false,
        confirmText: '知道了',
        success: () => {
          setTimeout(() => {
            xhs.navigateBack();
          }, 500);
        }
      });
    } catch (error) {
      console.error('预约提交失败:', error);
      
      // 显示具体的错误信息
      let errorMessage = '预约失败，请稍后重试';
      if (error.message && error.message.includes('时间段已被预约')) {
        errorMessage = '该时间段已被预约，请选择其他时间';
      } else if (error.message) {
        errorMessage = error.message;
      }
      
      xhs.showModal({
        title: '预约失败',
        content: errorMessage,
        showCancel: false,
        confirmText: '知道了'
      });
    } finally {
      this.setData({ submitting: false });
    }
  },

  // 工具函数
  formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  },

  formatDateDisplay(date) {
    const month = date.getMonth() + 1;
    const day = date.getDate();
    return `${month}月${day}日`;
  },

  getWeekday(day) {
    const weekdays = ['日', '一', '二', '三', '四', '五', '六'];
    return `周${weekdays[day]}`;
  },

  // 返回
  onGoBack() {
    xhs.navigateBack();
  }
});