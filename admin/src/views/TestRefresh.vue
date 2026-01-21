<template>
  <div class="test-refresh">
    <el-card>
      <template #header>
        <span>数据刷新机制测试页面</span>
      </template>
      
      <div class="test-section">
        <h3>路由切换测试</h3>
        <p>在不同菜单间切换，观察控制台日志输出</p>
        <el-button-group>
          <el-button @click="$router.push('/shop/info')">店铺信息</el-button>
          <el-button @click="$router.push('/services/categories')">服务分类</el-button>
          <el-button @click="$router.push('/orders/list')">订单列表</el-button>
        </el-button-group>
      </div>

      <div class="test-section">
        <h3>手动触发刷新事件测试</h3>
        <p>点击按钮触发不同的刷新事件，观察其他页面的响应</p>
        <el-button-group>
          <el-button type="primary" @click="triggerShopRefresh">触发店铺刷新</el-button>
          <el-button type="success" @click="triggerServiceRefresh">触发服务刷新</el-button>
          <el-button type="warning" @click="triggerOrderRefresh">触发订单刷新</el-button>
          <el-button type="danger" @click="triggerGlobalRefresh">触发全局刷新</el-button>
        </el-button-group>
      </div>

      <div class="test-section">
        <h3>刷新监听器状态</h3>
        <p>当前注册的监听器数量: {{ listenerCount }}</p>
        <el-button @click="updateListenerCount">更新监听器数量</el-button>
      </div>

      <div class="test-section">
        <h3>测试数据</h3>
        <p>页面加载次数: {{ loadCount }}</p>
        <p>最后刷新时间: {{ lastRefreshTime }}</p>
        <el-button @click="manualRefresh">手动刷新本页面</el-button>
      </div>

      <div class="test-section">
        <h3>控制台日志</h3>
        <div class="log-container">
          <div v-for="(log, index) in logs" :key="index" class="log-item">
            <span class="log-time">{{ log.time }}</span>
            <span class="log-message">{{ log.message }}</span>
          </div>
        </div>
        <el-button @click="clearLogs">清空日志</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useDataRefresh } from '@/composables/useDataRefresh'
import { REFRESH_EVENTS, refresh, refreshManager } from '@/utils/refreshBus'

const loadCount = ref(0)
const lastRefreshTime = ref('')
const listenerCount = ref(0)
const logs = ref([])

// 添加日志函数
const addLog = (message) => {
  const time = new Date().toLocaleTimeString()
  logs.value.unshift({ time, message })
  // 只保留最近50条日志
  if (logs.value.length > 50) {
    logs.value = logs.value.slice(0, 50)
  }
  console.log(`[${time}] ${message}`)
}

// 使用数据刷新组合式函数
const { loading, refresh: refreshData } = useDataRefresh(async () => {
  loadCount.value++
  lastRefreshTime.value = new Date().toLocaleString()
  addLog(`页面数据刷新 - 第${loadCount.value}次`)
}, {
  refreshEvents: [
    REFRESH_EVENTS.ALL,
    REFRESH_EVENTS.SHOP_INFO,
    REFRESH_EVENTS.SERVICE_CATEGORIES,
    REFRESH_EVENTS.ORDERS
  ]
})

// 监听所有刷新事件
const unsubscribeAll = refreshManager.on(REFRESH_EVENTS.ALL, (data) => {
  addLog(`收到全局刷新事件: ${JSON.stringify(data)}`)
})

const unsubscribeShop = refreshManager.on(REFRESH_EVENTS.SHOP_INFO, () => {
  addLog('收到店铺信息刷新事件')
})

const unsubscribeService = refreshManager.on(REFRESH_EVENTS.SERVICE_CATEGORIES, () => {
  addLog('收到服务分类刷新事件')
})

const unsubscribeOrder = refreshManager.on(REFRESH_EVENTS.ORDERS, () => {
  addLog('收到订单刷新事件')
})

// 触发刷新事件的函数
const triggerShopRefresh = () => {
  refresh.shopInfo({ source: 'test-page', timestamp: Date.now() })
  addLog('手动触发店铺刷新事件')
}

const triggerServiceRefresh = () => {
  refresh.serviceCategories({ source: 'test-page', timestamp: Date.now() })
  addLog('手动触发服务分类刷新事件')
}

const triggerOrderRefresh = () => {
  refresh.orders({ source: 'test-page', timestamp: Date.now() })
  addLog('手动触发订单刷新事件')
}

const triggerGlobalRefresh = () => {
  refresh.all({ source: 'test-page', action: 'global-refresh', timestamp: Date.now() })
  addLog('手动触发全局刷新事件')
}

const manualRefresh = () => {
  refreshData()
  addLog('手动刷新本页面数据')
}

const updateListenerCount = () => {
  listenerCount.value = refreshManager.getListenerCount()
  addLog(`更新监听器数量: ${listenerCount.value}`)
}

const clearLogs = () => {
  logs.value = []
  addLog('日志已清空')
}

onMounted(() => {
  addLog('测试页面已挂载')
  updateListenerCount()
})

onUnmounted(() => {
  // 清理监听器
  unsubscribeAll()
  unsubscribeShop()
  unsubscribeService()
  unsubscribeOrder()
  addLog('测试页面已卸载，监听器已清理')
})
</script>

<style scoped>
.test-refresh {
  padding: 20px;
}

.test-section {
  margin-bottom: 30px;
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #fafafa;
}

.test-section h3 {
  margin-top: 0;
  color: #409eff;
}

.test-section p {
  margin: 10px 0;
  color: #606266;
}

.log-container {
  max-height: 300px;
  overflow-y: auto;
  background-color: #2d3748;
  color: #e2e8f0;
  padding: 15px;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 12px;
  margin: 10px 0;
}

.log-item {
  display: block;
  margin-bottom: 5px;
  line-height: 1.4;
}

.log-time {
  color: #68d391;
  margin-right: 10px;
}

.log-message {
  color: #e2e8f0;
}

.el-button-group {
  margin: 10px 0;
}

.el-button-group .el-button {
  margin-right: 0;
}
</style>