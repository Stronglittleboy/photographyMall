import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建axios实例
const request = axios.create({
  baseURL: '/api/v1',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    // 添加访问令牌
    const accessToken = localStorage.getItem('admin_access_token')
    if (accessToken) {
      config.headers.Authorization = `Bearer ${accessToken}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const { data } = response
    
    // 如果响应成功
    if (data.success) {
      return data.data
    } else {
      // 业务错误
      ElMessage.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message || '请求失败'))
    }
  },
  async (error) => {
    const { response } = error
    
    if (response) {
      const { status, data } = response
      
      switch (status) {
        case 401:
          // Token过期，尝试刷新
          const refreshToken = localStorage.getItem('admin_refresh_token')
          if (refreshToken) {
            try {
              const refreshResponse = await axios.post('/api/v1/auth/admin/refresh', {
                refreshToken
              })
              
              if (refreshResponse.data.success) {
                // 更新Token
                const newTokens = refreshResponse.data.data
                localStorage.setItem('admin_access_token', newTokens.accessToken)
                localStorage.setItem('admin_refresh_token', newTokens.refreshToken)
                
                // 重新发送原请求
                const originalRequest = error.config
                originalRequest.headers.Authorization = `Bearer ${newTokens.accessToken}`
                return request(originalRequest)
              }
            } catch (refreshError) {
              console.error('Token刷新失败:', refreshError)
            }
          }
          
          // 刷新失败，清除Token并跳转登录
          localStorage.removeItem('admin_access_token')
          localStorage.removeItem('admin_refresh_token')
          localStorage.removeItem('admin_user_info')
          ElMessage.error('登录已过期，请重新登录')
          router.push('/login')
          break
          
        case 403:
          ElMessage.error('没有权限访问')
          break
          
        case 404:
          ElMessage.error('请求的资源不存在')
          break
          
        case 500:
          ElMessage.error('服务器内部错误')
          break
          
        default:
          ElMessage.error(data?.message || `请求失败 (${status})`)
      }
    } else {
      // 网络错误
      ElMessage.error('网络连接失败，请检查网络')
    }
    
    return Promise.reject(error)
  }
)

export default request