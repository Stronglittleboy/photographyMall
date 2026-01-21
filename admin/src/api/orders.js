import request from './request'

/**
 * 订单管理API
 */

// 获取订单列表
export const getOrders = (params) => {
  return request({
    url: '/admin/orders',
    method: 'get',
    params
  })
}

// 获取订单详情
export const getOrderDetail = (orderNo) => {
  return request({
    url: `/orders/${orderNo}`,
    method: 'get'
  })
}

// 更新订单状态
export const updateOrderStatus = (orderId, data) => {
  return request({
    url: `/admin/orders/${orderId}/status`,
    method: 'put',
    data
  })
}

// 取消订单
export const cancelOrder = (orderId, reason) => {
  return request({
    url: `/orders/${orderId}/cancel`,
    method: 'put',
    params: { reason }
  })
}

// 获取订单统计
export const getOrderStats = (params) => {
  return request({
    url: '/admin/orders/stats',
    method: 'get',
    params
  })
}

// 获取用户订单统计
export const getUserOrderStats = (userId) => {
  return request({
    url: `/user/${userId}/orders/stats`,
    method: 'get'
  })
}