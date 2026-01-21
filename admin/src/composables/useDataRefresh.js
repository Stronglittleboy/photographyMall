/**
 * 数据刷新组合式函数
 * 提供统一的数据加载和刷新机制
 */
import { ref, onMounted, onActivated, onUnmounted } from 'vue'
import { useRouteRefresh } from './useRouteRefresh'
import { useRefreshListener } from '@/utils/refreshBus'

export function useDataRefresh(loadDataFn, options = {}) {
  const {
    immediate = true,           // 是否立即加载
    watchRoute = true,          // 是否监听路由变化
    watchParams = [],           // 监听的路由参数
    watchQuery = [],            // 监听的查询参数
    refreshEvents = [],         // 监听的刷新事件
    debounce = 300             // 防抖延迟
  } = options

  const loading = ref(false)
  const error = ref(null)
  
  let debounceTimer = null

  /**
   * 加载数据的包装函数
   */
  const loadData = async (...args) => {
    if (loading.value) return
    
    try {
      loading.value = true
      error.value = null
      await loadDataFn(...args)
    } catch (err) {
      error.value = err
      console.error('数据加载失败:', err)
    } finally {
      loading.value = false
    }
  }

  /**
   * 防抖刷新函数
   */
  const refresh = (...args) => {
    if (debounceTimer) {
      clearTimeout(debounceTimer)
    }
    
    debounceTimer = setTimeout(() => {
      loadData(...args)
    }, debounce)
  }

  /**
   * 立即刷新（不防抖）
   */
  const refreshImmediate = (...args) => {
    if (debounceTimer) {
      clearTimeout(debounceTimer)
    }
    loadData(...args)
  }

  // 使用路由刷新功能
  if (watchRoute) {
    useRouteRefresh(refresh, {
      watchParams,
      watchQuery,
      debounce: debounce / 2  // 路由变化使用更短的防抖时间
    })
  }

  // 监听刷新事件
  if (refreshEvents.length > 0) {
    const cleanup = useRefreshListener(refreshEvents, (data) => {
      console.log('收到刷新事件，刷新数据:', data)
      refresh()
    })
    
    // 组件卸载时清理监听器
    onUnmounted(() => {
      cleanup()
    })
  }

  // 组件挂载时加载数据
  if (immediate) {
    onMounted(() => {
      loadData()
    })
  }

  // keep-alive 组件激活时刷新数据
  onActivated(() => {
    refresh()
  })

  return {
    loading,
    error,
    loadData,
    refresh,
    refreshImmediate
  }
}

/**
 * 列表数据刷新组合式函数
 * 专门用于列表页面的数据管理
 */
export function useListRefresh(loadListFn, options = {}) {
  const {
    pagination = true,          // 是否启用分页
    enableSearch = true,        // 是否启用搜索
    ...refreshOptions
  } = options

  const currentPage = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const searchParams = ref({})

  /**
   * 包装的加载函数，包含分页和搜索参数
   */
  const wrappedLoadFn = async () => {
    const params = {
      ...(pagination && {
        page: currentPage.value,
        size: pageSize.value
      }),
      ...(enableSearch && searchParams.value)
    }
    
    const result = await loadListFn(params)
    
    // 如果返回结果包含分页信息，更新分页状态
    if (result && typeof result === 'object') {
      if (result.total !== undefined) {
        total.value = result.total
      }
      if (result.current !== undefined) {
        currentPage.value = result.current
      }
    }
    
    return result
  }

  const { loading, error, refresh, refreshImmediate } = useDataRefresh(
    wrappedLoadFn,
    refreshOptions
  )

  /**
   * 搜索函数
   */
  const search = (params = {}) => {
    searchParams.value = { ...params }
    currentPage.value = 1  // 搜索时重置到第一页
    refreshImmediate()
  }

  /**
   * 重置搜索
   */
  const resetSearch = () => {
    searchParams.value = {}
    currentPage.value = 1
    refreshImmediate()
  }

  /**
   * 分页变化处理
   */
  const handlePageChange = (page) => {
    currentPage.value = page
    refreshImmediate()
  }

  /**
   * 页面大小变化处理
   */
  const handleSizeChange = (size) => {
    pageSize.value = size
    currentPage.value = 1
    refreshImmediate()
  }

  return {
    loading,
    error,
    refresh,
    refreshImmediate,
    // 分页相关
    currentPage,
    pageSize,
    total,
    handlePageChange,
    handleSizeChange,
    // 搜索相关
    searchParams,
    search,
    resetSearch
  }
}