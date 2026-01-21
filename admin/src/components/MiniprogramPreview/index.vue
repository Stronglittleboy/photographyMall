<template>
  <div class="miniprogram-preview">
    <div class="preview-header">
      <h3>{{ title }}</h3>
      <div class="preview-actions">
        <el-button size="small" @click="refreshPreview">
          <el-icon><Refresh /></el-icon>
          刷新预览
        </el-button>
      </div>
    </div>

    <!-- 小程序模拟器 -->
    <div class="miniprogram-simulator">
      <div class="phone-frame">
        <div class="phone-screen">
          <!-- 小程序状态栏 -->
          <div class="status-bar">
            <span class="time">{{ currentTime }}</span>
            <div class="status-icons">
              <span class="signal">●●●</span>
              <span class="wifi">📶</span>
              <span class="battery">🔋</span>
            </div>
          </div>

          <!-- 小程序导航栏 -->
          <div class="nav-bar">
            <div class="nav-left">
              <el-icon class="back-icon"><ArrowLeft /></el-icon>
            </div>
            <div class="nav-title">{{ navTitle }}</div>
            <div class="nav-right">
              <el-icon><MoreFilled /></el-icon>
            </div>
          </div>

          <!-- 小程序内容区域 -->
          <div class="miniprogram-content">
            <slot></slot>
          </div>

          <!-- 小程序底部导航 -->
          <div class="bottom-nav">
            <div class="nav-item" :class="{ active: activeTab === 'home' }">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </div>
            <div class="nav-item" :class="{ active: activeTab === 'service' }">
              <el-icon><Grid /></el-icon>
              <span>服务</span>
            </div>
            <div class="nav-item" :class="{ active: activeTab === 'appointment' }">
              <el-icon><Calendar /></el-icon>
              <span>预约</span>
            </div>
            <div class="nav-item" :class="{ active: activeTab === 'profile' }">
              <el-icon><User /></el-icon>
              <span>我的</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import {
  Refresh,
  ArrowLeft,
  MoreFilled,
  HomeFilled,
  Grid,
  Calendar,
  User
} from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    default: '小红书小程序预览'
  },
  navTitle: {
    type: String,
    default: '蔓莎公主摄影工作室'
  },
  activeTab: {
    type: String,
    default: 'home'
  }
})

const emit = defineEmits(['refresh'])

// 当前时间
const currentTime = ref('')

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit',
    hour12: false 
  })
}

// 刷新预览
const refreshPreview = () => {
  emit('refresh')
}

let timeInterval = null

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
.miniprogram-preview {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-shrink: 0;
}

.preview-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
  font-weight: 600;
}

/* 小程序模拟器 */
.miniprogram-simulator {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding-top: 20px;
}

.phone-frame {
  width: 375px;
  height: 667px;
  background: linear-gradient(145deg, #e6e6e6, #ffffff);
  border-radius: 30px;
  padding: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  position: relative;
}

.phone-screen {
  width: 100%;
  height: 100%;
  background-color: #ffffff;
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 状态栏 */
.status-bar {
  height: 44px;
  background-color: #000000;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.status-icons {
  display: flex;
  gap: 5px;
}

/* 导航栏 */
.nav-bar {
  height: 44px;
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
  color: #333333;
}

.back-icon {
  color: #666666;
}

/* 小程序内容 */
.miniprogram-content {
  flex: 1;
  overflow-y: auto;
  background-color: #f8f8f8;
}

/* 底部导航 */
.bottom-nav {
  height: 60px;
  background-color: white;
  display: flex;
  border-top: 1px solid #f0f0f0;
  flex-shrink: 0;
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999999;
  font-size: 12px;
  cursor: pointer;
  transition: color 0.3s;
}

.nav-item.active {
  color: #2C2C2C; /* --brand-primary equivalent */
}

.nav-item .el-icon {
  margin-bottom: 4px;
}
</style>