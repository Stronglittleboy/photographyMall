// 主题切换工具类
// Theme Switching Utility

/**
 * 主题管理器
 * Theme Manager
 */
class ThemeManager {
  constructor() {
    this.currentTheme = this.getStoredTheme() || 'light'
    this.init()
  }

  /**
   * 初始化主题系统
   * Initialize theme system
   */
  init() {
    // 应用存储的主题
    this.applyTheme(this.currentTheme)
    
    // 监听系统主题变化
    this.watchSystemTheme()
    
    // 监听存储变化（多标签页同步）
    this.watchStorageChange()
  }

  /**
   * 获取存储的主题
   * Get stored theme
   */
  getStoredTheme() {
    try {
      return localStorage.getItem('photography-theme')
    } catch (error) {
      console.warn('Failed to get stored theme:', error)
      return null
    }
  }

  /**
   * 存储主题设置
   * Store theme setting
   */
  storeTheme(theme) {
    try {
      localStorage.setItem('photography-theme', theme)
    } catch (error) {
      console.warn('Failed to store theme:', error)
    }
  }

  /**
   * 获取系统主题偏好
   * Get system theme preference
   */
  getSystemTheme() {
    if (typeof window !== 'undefined' && window.matchMedia) {
      return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
    }
    return 'light'
  }

  /**
   * 应用主题
   * Apply theme
   */
  applyTheme(theme) {
    if (typeof document === 'undefined') return

    const root = document.documentElement
    
    // 移除所有主题类
    root.removeAttribute('data-theme')
    
    // 应用新主题
    if (theme === 'dark') {
      root.setAttribute('data-theme', 'dark')
    } else if (theme === 'auto') {
      const systemTheme = this.getSystemTheme()
      if (systemTheme === 'dark') {
        root.setAttribute('data-theme', 'dark')
      }
    }
    
    this.currentTheme = theme
    this.storeTheme(theme)
    
    // 触发主题变化事件
    this.emitThemeChange(theme)
  }

  /**
   * 切换主题
   * Toggle theme
   */
  toggleTheme() {
    const newTheme = this.currentTheme === 'light' ? 'dark' : 'light'
    this.setTheme(newTheme)
  }

  /**
   * 设置主题
   * Set theme
   */
  setTheme(theme) {
    if (!['light', 'dark', 'auto'].includes(theme)) {
      console.warn('Invalid theme:', theme)
      return
    }
    
    this.applyTheme(theme)
  }

  /**
   * 获取当前主题
   * Get current theme
   */
  getTheme() {
    return this.currentTheme
  }

  /**
   * 获取实际应用的主题（考虑auto模式）
   * Get actual applied theme (considering auto mode)
   */
  getAppliedTheme() {
    if (this.currentTheme === 'auto') {
      return this.getSystemTheme()
    }
    return this.currentTheme
  }

  /**
   * 监听系统主题变化
   * Watch system theme changes
   */
  watchSystemTheme() {
    if (typeof window === 'undefined' || !window.matchMedia) return

    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    
    const handleChange = () => {
      if (this.currentTheme === 'auto') {
        this.applyTheme('auto')
      }
    }

    // 现代浏览器
    if (mediaQuery.addEventListener) {
      mediaQuery.addEventListener('change', handleChange)
    } else {
      // 兼容旧浏览器
      mediaQuery.addListener(handleChange)
    }
  }

  /**
   * 监听存储变化（多标签页同步）
   * Watch storage changes (multi-tab sync)
   */
  watchStorageChange() {
    if (typeof window === 'undefined') return

    window.addEventListener('storage', (event) => {
      if (event.key === 'photography-theme' && event.newValue) {
        this.applyTheme(event.newValue)
      }
    })
  }

  /**
   * 触发主题变化事件
   * Emit theme change event
   */
  emitThemeChange(theme) {
    if (typeof window === 'undefined') return

    const event = new CustomEvent('themechange', {
      detail: {
        theme,
        appliedTheme: this.getAppliedTheme()
      }
    })
    
    window.dispatchEvent(event)
  }

  /**
   * 监听主题变化
   * Listen to theme changes
   */
  onThemeChange(callback) {
    if (typeof window === 'undefined') return

    const handleThemeChange = (event) => {
      callback(event.detail)
    }

    window.addEventListener('themechange', handleThemeChange)
    
    // 返回取消监听的函数
    return () => {
      window.removeEventListener('themechange', handleThemeChange)
    }
  }

  /**
   * 获取主题相关的CSS类名
   * Get theme-related CSS classes
   */
  getThemeClasses() {
    const appliedTheme = this.getAppliedTheme()
    return {
      'theme-light': appliedTheme === 'light',
      'theme-dark': appliedTheme === 'dark',
      'theme-auto': this.currentTheme === 'auto'
    }
  }

  /**
   * 预加载主题资源
   * Preload theme resources
   */
  preloadThemeResources() {
    // 预加载深色模式图片资源
    if (this.getAppliedTheme() === 'dark') {
      this.preloadDarkModeImages()
    }
  }

  /**
   * 预加载深色模式图片
   * Preload dark mode images
   */
  preloadDarkModeImages() {
    const darkModeImages = [
      // 在这里添加深色模式专用的图片URL
    ]

    darkModeImages.forEach(src => {
      const img = new Image()
      img.src = src
    })
  }
}

// 创建全局主题管理器实例
const themeManager = new ThemeManager()

// 导出主题管理器和便捷方法
export default themeManager

export const {
  setTheme,
  getTheme,
  toggleTheme,
  getAppliedTheme,
  onThemeChange,
  getThemeClasses
} = themeManager

// Vue 3 组合式API支持
export function useTheme() {
  const { ref, onMounted, onUnmounted } = require('vue')
  
  const theme = ref(themeManager.getTheme())
  const appliedTheme = ref(themeManager.getAppliedTheme())
  
  let unsubscribe = null
  
  onMounted(() => {
    unsubscribe = themeManager.onThemeChange((data) => {
      theme.value = data.theme
      appliedTheme.value = data.appliedTheme
    })
  })
  
  onUnmounted(() => {
    if (unsubscribe) {
      unsubscribe()
    }
  })
  
  return {
    theme,
    appliedTheme,
    setTheme: themeManager.setTheme.bind(themeManager),
    toggleTheme: themeManager.toggleTheme.bind(themeManager),
    getThemeClasses: themeManager.getThemeClasses.bind(themeManager)
  }
}