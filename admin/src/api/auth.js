import request from '@/utils/request'

/**
 * 管理员登录
 */
export const login = (data) => {
  return request({
    url: '/api/v1/auth/admin/login',
    method: 'post',
    data
  })
}

/**
 * 获取管理员信息
 */
export const getUserInfo = () => {
  return request({
    url: '/api/v1/auth/admin/info',
    method: 'get'
  })
}

/**
 * 刷新Token
 */
export const refreshToken = (refreshToken) => {
  return request({
    url: '/api/v1/auth/admin/refresh',
    method: 'post',
    data: { refreshToken }
  })
}

/**
 * 管理员退出登录
 */
export const logout = () => {
  return request({
    url: '/api/v1/auth/admin/logout',
    method: 'post'
  })
}