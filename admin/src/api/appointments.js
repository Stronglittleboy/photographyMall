import request from './request'

/**
 * 预约管理API
 */

// 获取预约列表
export const getAppointments = (params) => {
  return request({
    url: '/admin/appointments',
    method: 'get',
    params
  })
}

// 获取预约详情
export const getAppointmentDetail = (appointmentId) => {
  return request({
    url: `/appointments/${appointmentId}`,
    method: 'get'
  })
}

// 更新预约状态
export const updateAppointmentStatus = (appointmentId, data) => {
  return request({
    url: `/admin/appointments/${appointmentId}/status`,
    method: 'put',
    data
  })
}

// 确认预约
export const confirmAppointment = (appointmentId, data) => {
  return request({
    url: `/admin/appointments/${appointmentId}/confirm`,
    method: 'put',
    data
  })
}

// 取消预约
export const cancelAppointment = (appointmentId, reason) => {
  return request({
    url: `/admin/appointments/${appointmentId}/cancel`,
    method: 'put',
    data: { reason }
  })
}

// 获取预约统计
export const getAppointmentStats = (params) => {
  return request({
    url: '/admin/appointments/stats',
    method: 'get',
    params
  })
}

// 获取预约日历数据
export const getAppointmentCalendar = (params) => {
  return request({
    url: '/admin/appointments/calendar',
    method: 'get',
    params
  })
}