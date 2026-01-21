<template>
  <div class="content-management-container">
    <!-- 左侧管理面板 -->
    <div class="management-panel">
      <div class="panel-header">
        <h2>{{ title }}</h2>
        <p class="panel-subtitle">{{ subtitle }}</p>
      </div>

      <!-- 内容区域插槽 -->
      <div class="panel-content">
        <slot name="content"></slot>
      </div>
    </div>

    <!-- 右侧小程序预览面板 -->
    <div class="preview-panel">
      <div class="preview-header">
        <h3>小红书小程序预览</h3>
        <div class="preview-actions">
          <el-button size="small" @click="$emit('refresh-preview')">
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
              <span class="time">9:41</span>
              <div class="status-icons">
                <span class="signal">●●●</span>
                <span class="wifi">📶</span>
                <span class="battery">🔋</span>
              </div>
            </div>

            <!-- 小红书导航栏 -->
            <div class="xhs-nav-bar">
              <div class="nav-left">
                <el-icon class="back-icon"><ArrowLeft /></el-icon>
              </div>
              <div class="nav-title">{{ navTitle || '蔓莎公主摄影工作室' }}</div>
              <div class="nav-right">
                <el-icon><MoreFilled /></el-icon>
              </div>
            </div>

            <!-- 小程序内容区域 -->
            <div class="xhs-content">
              <!-- 预览内容插槽 -->
              <slot name="preview"></slot>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Refresh, ArrowLeft, MoreFilled } from '@element-plus/icons-vue'

defineProps({
  title: {
    type: String,
    required: true
  },
  subtitle: {
    type: String,
    default: '修改后右侧小程序页面会实时更新'
  },
  navTitle: {
    type: String,
    default: ''
  }
})

defineEmits(['refresh-preview'])
</script>

<style scoped>
.content-management-container {
  display: flex;
  height: 100vh;
  background-color: #f5f5f5;
}

/* 左侧管理面板 */
.management-panel {
  flex: 1;
  padding: 20px;
  background-color: white;
  overflow-y: auto;
  border-right: 1px solid #e4e7ed;
}

.panel-header {
  margin-bottom: 24px;
}

.panel-header h2 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.panel-subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.panel-content {
  max-width: 600px;
}

/* 右侧预览面板 */
.preview-panel {
  flex: 1;
  padding: 20px;
  background-color: #f8f9fa;
  overflow-y: auto;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.preview-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
  font-weight: 600;
}

/* 小程序模拟器 */
.miniprogram-simulator {
  display: flex;
  justify-content: center;
}

.phone-frame {
  width: 375px;
  height: 667px;
  background: linear-gradient(145deg, #e6e6e6, #ffffff);
  border-radius: 30px;
  padding: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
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
}

.status-icons {
  display: flex;
  gap: 5px;
}

/* 小红书导航栏 */
.xhs-nav-bar {
  height: 44px;
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  border-bottom: 1px solid #f0f0f0;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
  color: #333333;
}

.back-icon {
  color: #666666;
}

/* 小红书内容区域 */
.xhs-content {
  flex: 1;
  overflow-y: auto;
  background-color: #f5f5f5;
}
</style>