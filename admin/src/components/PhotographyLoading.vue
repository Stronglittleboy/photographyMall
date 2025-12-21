<template>
  <div :class="loadingClasses">
    <!-- 加载图标 -->
    <div class="loading-icon">
      <!-- 图标内容由CSS生成 -->
    </div>
    
    <!-- 加载文字 -->
    <div v-if="text" class="photography-loading__text">
      {{ text }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

// Props定义
const props = defineProps({
  // 加载动画类型
  type: {
    type: String,
    default: 'shutter',
    validator: (value) => ['shutter', 'focus', 'lens', 'film'].includes(value)
  },
  // 加载文字
  text: {
    type: String,
    default: ''
  },
  // 尺寸
  size: {
    type: String,
    default: 'medium',
    validator: (value) => ['small', 'medium', 'large'].includes(value)
  }
})

// 计算样式类
const loadingClasses = computed(() => {
  const classes = ['photography-loading']
  
  // 动画类型
  classes.push(`photography-loading--${props.type}`)
  
  // 尺寸
  if (props.size !== 'medium') {
    classes.push(`photography-loading--${props.size}`)
  }
  
  return classes
})
</script>

<style lang="scss" scoped>
// 尺寸变体
.photography-loading--small {
  .loading-icon {
    transform: scale(0.8);
  }
  
  .photography-loading__text {
    font-size: var(--font-size-sm);
  }
}

.photography-loading--large {
  .loading-icon {
    transform: scale(1.2);
  }
  
  .photography-loading__text {
    font-size: var(--font-size-lg);
  }
}
</style>