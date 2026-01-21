import request from './request'

/**
 * 用户反馈管理API
 */

// 获取反馈列表
export const getFeedbacks = (params) => {
  return request({
    url: '/admin/feedbacks',
    method: 'get',
    params
  })
}

// 获取反馈详情
export const getFeedbackDetail = (feedbackId) => {
  return request({
    url: `/admin/feedbacks/${feedbackId}`,
    method: 'get'
  })
}

// 回复反馈
export const replyFeedback = (feedbackId, data) => {
  return request({
    url: `/admin/feedbacks/${feedbackId}/reply`,
    method: 'post',
    data
  })
}

// 更新反馈状态
export const updateFeedbackStatus = (feedbackId, data) => {
  return request({
    url: `/admin/feedbacks/${feedbackId}/status`,
    method: 'put',
    data
  })
}

// 标记反馈为已解决
export const resolveFeedback = (feedbackId, data) => {
  return request({
    url: `/admin/feedbacks/${feedbackId}/resolve`,
    method: 'put',
    data
  })
}

// 获取反馈统计
export const getFeedbackStats = (params) => {
  return request({
    url: '/admin/feedbacks/stats',
    method: 'get',
    params
  })
}