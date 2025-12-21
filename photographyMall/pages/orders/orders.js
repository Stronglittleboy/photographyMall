// orders.js
const mockData = require('../../utils/mock.js');

Page({
  data: {
    orders: []
  },

  onLoad() {
    this.loadOrders();
  },

  loadOrders() {
    this.setData({
      orders: mockData.userOrders
    });
  },

  // 查看订单详情
  onOrderDetail(e) {
    const orderId = e.currentTarget.dataset.id;
    xhs.showToast({
      title: '查看订单详情',
      icon: 'none'
    });
  }
});