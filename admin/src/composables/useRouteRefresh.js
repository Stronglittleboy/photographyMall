/**
 * 路由刷新组合式函数
 * 专门处理路由切换时的数据刷新逻辑
 */
import { watch, nextTick } from 'vue'
import { useRoute } from 'vue-router'

export function useRouteRefresh(refreshCallback, options = {}) {
  const {
    immediate = false,          // 是否立即执行
    watchFullPath = true,       // 是否监听完整路径
    watchParams = [],           // 监听的特定参数
    watchQuery = [],            // 监听的查询参数
    debounce = 100             // 防抖延迟
  } = options

  const route = useRoute()
  let debounceTimer = null

  /**
   * 防抖执行刷新回调
   */
  const debouncedRefresh = (...args) => {
    if (debounceTimer) {
      clearTimeout(debounceTimer)
    }
    
    debounceTimer = setTimeout(() => {
      nextTick(() => {
        refreshCallback(...args)
      })
    }, debounce)
  }

  // 监听完整路径变化
  if (watchFullPath) {
    watch(
      () => route.fullPath,
      (newPath, oldPath) => {
        // 避免初始化时的触发
        if (oldPath && newPath !== oldPath) {
          console.log('路由变化，刷新数据:', { from: oldPath, to: newPath })
          debouncedRefresh()
        }
      },
      { immediate }
    )
  }

  // 监听特定路由参数
  if (watchParams.length > 0) {
    watch(
      () => watchParams.map(param => route.params[param]),
      (newParams, oldParams) => {
        if (oldParams && JSON.stringify(newParams) !== JSON.stringify(oldParams)) {
          console.log('路由参数变化，刷新数据:', { params: newParams })
          debouncedRefresh()
        }
      },
      { immediate, deep: true }
    )
  }

  // 监听查询参数
  if (watchQuery.length > 0) {
    watch(
      () => watchQuery.map(query => route.query[query]),
      (newQuery, oldQuery) => {
        if (oldQuery && JSON.stringify(newQuery) !== JSON.stringify(oldQuery)) {
          console.log('查询参数变化，刷新数据:', { query: newQuery })
          debouncedRefresh()
        }
      },
      { immediate, deep: true }
    )
  }

  return {
    debouncedRefresh
  }
}

/**
 * 页面激活时刷新数据
 * 适用于 keep-alive 缓存的页面组件
 * 注意：需要在组件中手动导入 onActivated 并调用此函数返回的回调
 */
export function usePageActivation(refreshCallback) {
  // 返回激活时的回调函数，需要在组件中手动使用 onActivated
  return () => {
    console.log('页面激活，刷新数据')
    refreshCallback()
  }
}