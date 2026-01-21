/**
 * 数据刷新事件总线
 * 用于跨组件的数据刷新通知
 */
import { ref } from 'vue'

// 创建事件总线
const eventBus = ref(new Map())

/**
 * 刷新事件类型
 */
export const REFRESH_EVENTS = {
  // 店铺相关
  SHOP_INFO: 'shop:info',
  SHOP_IMAGES: 'shop:images',
  
  // 服务相关
  SERVICE_CATEGORIES: 'service:categories',
  SERVICE_ITEMS: 'service:items',
  SERVICE_DISCOUNTS: 'service:discounts',
  
  // 订单相关
  ORDERS: 'orders:list',
  ORDER_DETAIL: 'orders:detail',
  
  // 预约相关
  APPOINTMENTS: 'appointments:list',
  APPOINTMENT_DETAIL: 'appointments:detail',
  
  // 反馈相关
  FEEDBACK: 'feedback:list',
  
  // 全局刷新
  ALL: 'global:all'
}

/**
 * 数据刷新管理器
 */
class RefreshManager {
  constructor() {
    this.listeners = new Map()
  }

  /**
   * 注册刷新监听器
   * @param {string} event 事件名称
   * @param {Function} callback 回调函数
   * @returns {Function} 取消监听的函数
   */
  on(event, callback) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, new Set())
    }
    
    this.listeners.get(event).add(callback)
    
    // 返回取消监听的函数
    return () => {
      this.off(event, callback)
    }
  }

  /**
   * 取消监听器
   * @param {string} event 事件名称
   * @param {Function} callback 回调函数
   */
  off(event, callback) {
    if (this.listeners.has(event)) {
      this.listeners.get(event).delete(callback)
      
      // 如果没有监听器了，删除事件
      if (this.listeners.get(event).size === 0) {
        this.listeners.delete(event)
      }
    }
  }

  /**
   * 触发刷新事件
   * @param {string} event 事件名称
   * @param {any} data 传递的数据
   */
  emit(event, data = null) {
    console.log(`触发刷新事件: ${event}`, data)
    
    // 触发具体事件的监听器
    if (this.listeners.has(event)) {
      this.listeners.get(event).forEach(callback => {
        try {
          callback(data)
        } catch (error) {
          console.error(`刷新事件回调执行失败: ${event}`, error)
        }
      })
    }
    
    // 触发全局监听器（除非本身就是全局事件）
    if (event !== REFRESH_EVENTS.ALL && this.listeners.has(REFRESH_EVENTS.ALL)) {
      this.listeners.get(REFRESH_EVENTS.ALL).forEach(callback => {
        try {
          callback({ event, data })
        } catch (error) {
          console.error(`全局刷新事件回调执行失败`, error)
        }
      })
    }
  }

  /**
   * 批量触发多个事件
   * @param {string[]} events 事件名称数组
   * @param {any} data 传递的数据
   */
  emitMultiple(events, data = null) {
    events.forEach(event => {
      this.emit(event, data)
    })
  }

  /**
   * 清除所有监听器
   */
  clear() {
    this.listeners.clear()
  }

  /**
   * 获取当前监听器数量
   */
  getListenerCount(event = null) {
    if (event) {
      return this.listeners.has(event) ? this.listeners.get(event).size : 0
    }
    
    let total = 0
    this.listeners.forEach(listeners => {
      total += listeners.size
    })
    return total
  }
}

// 创建全局实例
export const refreshManager = new RefreshManager()

/**
 * 便捷的刷新函数
 */
export const refresh = {
  // 店铺相关
  shopInfo: (data) => refreshManager.emit(REFRESH_EVENTS.SHOP_INFO, data),
  shopImages: (data) => refreshManager.emit(REFRESH_EVENTS.SHOP_IMAGES, data),
  
  // 服务相关
  serviceCategories: (data) => refreshManager.emit(REFRESH_EVENTS.SERVICE_CATEGORIES, data),
  serviceItems: (data) => refreshManager.emit(REFRESH_EVENTS.SERVICE_ITEMS, data),
  serviceDiscounts: (data) => refreshManager.emit(REFRESH_EVENTS.SERVICE_DISCOUNTS, data),
  
  // 订单相关
  orders: (data) => refreshManager.emit(REFRESH_EVENTS.ORDERS, data),
  orderDetail: (data) => refreshManager.emit(REFRESH_EVENTS.ORDER_DETAIL, data),
  
  // 预约相关
  appointments: (data) => refreshManager.emit(REFRESH_EVENTS.APPOINTMENTS, data),
  appointmentDetail: (data) => refreshManager.emit(REFRESH_EVENTS.APPOINTMENT_DETAIL, data),
  
  // 反馈相关
  feedback: (data) => refreshManager.emit(REFRESH_EVENTS.FEEDBACK, data),
  
  // 全局刷新
  all: (data) => refreshManager.emit(REFRESH_EVENTS.ALL, data)
}

/**
 * 组合式函数：监听刷新事件
 * 注意：此函数需要在 Vue 组件的 setup 函数中使用
 * @param {string|string[]} events 要监听的事件
 * @param {Function} callback 回调函数
 * @returns {Function} 取消监听的函数
 */
export function useRefreshListener(events, callback) {
  const eventList = Array.isArray(events) ? events : [events]
  const unsubscribers = []
  
  // 注册监听器
  eventList.forEach(event => {
    const unsubscribe = refreshManager.on(event, callback)
    unsubscribers.push(unsubscribe)
  })
  
  // 返回手动取消监听的函数
  const cleanup = () => {
    unsubscribers.forEach(unsubscribe => unsubscribe())
  }
  
  // 如果在 Vue 组件中使用，需要手动在 onUnmounted 中调用 cleanup
  // 或者使用 useDataRefresh 等已经集成了生命周期的组合式函数
  
  return cleanup
}