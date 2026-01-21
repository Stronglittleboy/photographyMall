import { defineStore } from 'pinia'
import { login, getUserInfo, logout, refreshToken } from '@/api/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    // 用户信息
    user: null,
    // Token信息
    accessToken: localStorage.getItem('admin_access_token') || '',
    refreshToken: localStorage.getItem('admin_refresh_token') || '',
    // 登录状态
    isLoggedIn: false
  }),

  getters: {
    // 是否已登录
    isAuthenticated: (state) => {
      return !!(state.accessToken && state.refreshToken && state.user)
    },
    
    // 用户角色
    userRole: (state) => {
      return state.user?.role || ''
    },
    
    // 用户名
    username: (state) => {
      return state.user?.username || ''
    }
  },

  actions: {
    // 登录
    async login(loginData) {
      try {
        const response = await login(loginData)
        
        // 保存Token和用户信息
        this.accessToken = response.accessToken
        this.refreshToken = response.refreshToken
        this.user = response.user
        this.isLoggedIn = true
        
        // 存储到localStorage
        localStorage.setItem('admin_access_token', response.accessToken)
        localStorage.setItem('admin_refresh_token', response.refreshToken)
        localStorage.setItem('admin_user_info', JSON.stringify(response.user))
        
        return response
      } catch (error) {
        this.clearAuth()
        throw error
      }
    },

    // 获取用户信息
    async fetchUserInfo() {
      try {
        const userInfo = await getUserInfo()
        this.user = userInfo
        this.isLoggedIn = true
        
        // 更新localStorage
        localStorage.setItem('admin_user_info', JSON.stringify(userInfo))
        
        return userInfo
      } catch (error) {
        this.clearAuth()
        throw error
      }
    },

    // 刷新Token
    async refreshAccessToken() {
      try {
        if (!this.refreshToken) {
          throw new Error('没有刷新Token')
        }
        
        const response = await refreshToken(this.refreshToken)
        
        // 更新Token
        this.accessToken = response.accessToken
        this.refreshToken = response.refreshToken
        
        // 更新localStorage
        localStorage.setItem('admin_access_token', response.accessToken)
        localStorage.setItem('admin_refresh_token', response.refreshToken)
        
        return response
      } catch (error) {
        this.clearAuth()
        throw error
      }
    },

    // 退出登录
    async logout() {
      try {
        // 调用后端退出接口
        await logout()
      } catch (error) {
        console.error('退出登录失败:', error)
      } finally {
        this.clearAuth()
      }
    },

    // 清除认证信息
    clearAuth() {
      this.user = null
      this.accessToken = ''
      this.refreshToken = ''
      this.isLoggedIn = false
      
      // 清除localStorage
      localStorage.removeItem('admin_access_token')
      localStorage.removeItem('admin_refresh_token')
      localStorage.removeItem('admin_user_info')
    },

    // 初始化认证状态
    initAuth() {
      const accessToken = localStorage.getItem('admin_access_token')
      const refreshToken = localStorage.getItem('admin_refresh_token')
      const userInfo = localStorage.getItem('admin_user_info')
      
      if (accessToken && refreshToken && userInfo) {
        this.accessToken = accessToken
        this.refreshToken = refreshToken
        this.user = JSON.parse(userInfo)
        this.isLoggedIn = true
      }
    }
  }
})