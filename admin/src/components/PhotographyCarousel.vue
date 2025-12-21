<template>
  <div :class="carouselClasses" @mouseenter="pauseAutoplay" @mouseleave="resumeAutoplay">
    <!-- 轮播容器 -->
    <div 
      class="photography-carousel__container"
      :style="containerStyle"
      @touchstart="handleTouchStart"
      @touchmove="handleTouchMove"
      @touchend="handleTouchEnd"
    >
      <div
        v-for="(item, index) in items"
        :key="index"
        :class="[
          'photography-carousel__item',
          { 'is-active': index === currentIndex }
        ]"
        :style="getItemStyle(item, index)"
      >
        <!-- 背景图片 -->
        <img
          v-if="item.image"
          :src="item.image"
          :alt="item.title"
          class="photography-carousel__item-bg"
        />
        
        <!-- 渐变遮罩 -->
        <div class="photography-carousel__item-overlay"></div>
        
        <!-- 内容区域 -->
        <div class="photography-carousel__item-content">
          <h1 v-if="item.title" class="photography-carousel__item-title">
            {{ item.title }}
          </h1>
          
          <h2 v-if="item.subtitle" class="photography-carousel__item-subtitle">
            {{ item.subtitle }}
          </h2>
          
          <p v-if="item.description" class="photography-carousel__item-description">
            {{ item.description }}
          </p>
          
          <div v-if="item.actions && item.actions.length" class="photography-carousel__item-actions">
            <PhotographyButton
              v-for="(action, actionIndex) in item.actions"
              :key="actionIndex"
              :type="action.type || 'primary'"
              :size="action.size || 'large'"
              @click="handleActionClick(action, item, index)"
            >
              {{ action.text }}
            </PhotographyButton>
          </div>
          
          <!-- 自定义内容插槽 -->
          <slot :item="item" :index="index" name="content"></slot>
        </div>
      </div>
    </div>
    
    <!-- 轮播指示器 -->
    <div v-if="showIndicators && items.length > 1" class="photography-carousel__indicators">
      <div
        v-for="(item, index) in items"
        :key="index"
        :class="[
          'photography-carousel__indicators-item',
          { 'is-active': index === currentIndex }
        ]"
        @click="goToSlide(index)"
      ></div>
    </div>
    
    <!-- 轮播控制按钮 -->
    <div v-if="showControls && items.length > 1" class="photography-carousel__controls photography-carousel__controls--prev">
      <div class="control-button" @click="prevSlide">
        <i class="el-icon-arrow-left"></i>
      </div>
    </div>
    
    <div v-if="showControls && items.length > 1" class="photography-carousel__controls photography-carousel__controls--next">
      <div class="control-button" @click="nextSlide">
        <i class="el-icon-arrow-right"></i>
      </div>
    </div>
    
    <!-- 进度条 -->
    <div v-if="showProgress" class="photography-carousel__progress">
      <div 
        class="photography-carousel__progress-bar"
        :style="{ width: progressWidth + '%' }"
      ></div>
    </div>
    
    <!-- 缩略图导航 -->
    <div v-if="showThumbnails && items.length > 1" class="photography-carousel__thumbnails">
      <div
        v-for="(item, index) in items"
        :key="index"
        :class="[
          'photography-carousel__thumbnails-item',
          { 'is-active': index === currentIndex }
        ]"
        @click="goToSlide(index)"
      >
        <img :src="item.thumbnail || item.image" :alt="item.title" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import PhotographyButton from './PhotographyButton.vue'

// Props定义
const props = defineProps({
  // 轮播数据
  items: {
    type: Array,
    default: () => []
  },
  // 轮播类型
  type: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'fullscreen', 'compact', 'card'].includes(value)
  },
  // 动画效果
  effect: {
    type: String,
    default: 'slide',
    validator: (value) => ['slide', 'fade', 'cube', 'parallax'].includes(value)
  },
  // 自动播放
  autoplay: {
    type: Boolean,
    default: true
  },
  // 自动播放间隔（毫秒）
  interval: {
    type: Number,
    default: 5000
  },
  // 是否循环
  loop: {
    type: Boolean,
    default: true
  },
  // 显示指示器
  showIndicators: {
    type: Boolean,
    default: true
  },
  // 显示控制按钮
  showControls: {
    type: Boolean,
    default: true
  },
  // 显示进度条
  showProgress: {
    type: Boolean,
    default: false
  },
  // 显示缩略图
  showThumbnails: {
    type: Boolean,
    default: false
  },
  // 初始索引
  initialIndex: {
    type: Number,
    default: 0
  }
})

// Emits定义
const emit = defineEmits(['change', 'action-click'])

// 响应式数据
const currentIndex = ref(props.initialIndex)
const isAutoplayPaused = ref(false)
const autoplayTimer = ref(null)
const progressTimer = ref(null)
const progressWidth = ref(0)
const touchStartX = ref(0)
const touchEndX = ref(0)

// 计算轮播样式类
const carouselClasses = computed(() => {
  const classes = ['photography-carousel']
  
  // 轮播类型
  if (props.type !== 'default') {
    classes.push(`photography-carousel--${props.type}`)
  }
  
  // 动画效果
  if (props.effect !== 'slide') {
    classes.push(`photography-carousel--${props.effect}`)
  }
  
  return classes
})

// 计算容器样式
const containerStyle = computed(() => {
  if (props.effect === 'slide') {
    return {
      transform: `translateX(-${currentIndex.value * 100}%)`
    }
  }
  return {}
})

// 获取轮播项样式
const getItemStyle = (item, index) => {
  const styles = {}
  
  if (item.backgroundColor) {
    styles.backgroundColor = item.backgroundColor
  }
  
  if (item.backgroundImage) {
    styles.backgroundImage = `url(${item.backgroundImage})`
  }
  
  return styles
}

// 切换到指定幻灯片
const goToSlide = (index) => {
  if (index >= 0 && index < props.items.length) {
    currentIndex.value = index
    emit('change', { index, item: props.items[index] })
    resetProgress()
  }
}

// 下一张幻灯片
const nextSlide = () => {
  let nextIndex = currentIndex.value + 1
  
  if (nextIndex >= props.items.length) {
    nextIndex = props.loop ? 0 : props.items.length - 1
  }
  
  goToSlide(nextIndex)
}

// 上一张幻灯片
const prevSlide = () => {
  let prevIndex = currentIndex.value - 1
  
  if (prevIndex < 0) {
    prevIndex = props.loop ? props.items.length - 1 : 0
  }
  
  goToSlide(prevIndex)
}

// 开始自动播放
const startAutoplay = () => {
  if (props.autoplay && props.items.length > 1 && !isAutoplayPaused.value) {
    autoplayTimer.value = setInterval(() => {
      nextSlide()
    }, props.interval)
    
    startProgress()
  }
}

// 停止自动播放
const stopAutoplay = () => {
  if (autoplayTimer.value) {
    clearInterval(autoplayTimer.value)
    autoplayTimer.value = null
  }
  
  stopProgress()
}

// 暂停自动播放
const pauseAutoplay = () => {
  isAutoplayPaused.value = true
  stopAutoplay()
}

// 恢复自动播放
const resumeAutoplay = () => {
  isAutoplayPaused.value = false
  startAutoplay()
}

// 开始进度条
const startProgress = () => {
  if (props.showProgress) {
    progressWidth.value = 0
    
    progressTimer.value = setInterval(() => {
      progressWidth.value += 100 / (props.interval / 50)
      
      if (progressWidth.value >= 100) {
        progressWidth.value = 100
        clearInterval(progressTimer.value)
      }
    }, 50)
  }
}

// 停止进度条
const stopProgress = () => {
  if (progressTimer.value) {
    clearInterval(progressTimer.value)
    progressTimer.value = null
  }
}

// 重置进度条
const resetProgress = () => {
  stopProgress()
  progressWidth.value = 0
  
  if (props.autoplay && !isAutoplayPaused.value) {
    startProgress()
  }
}

// 处理操作按钮点击
const handleActionClick = (action, item, index) => {
  emit('action-click', { action, item, index })
  
  if (action.handler && typeof action.handler === 'function') {
    action.handler(item, index)
  }
}

// 触摸事件处理
const handleTouchStart = (event) => {
  touchStartX.value = event.touches[0].clientX
}

const handleTouchMove = (event) => {
  event.preventDefault()
}

const handleTouchEnd = (event) => {
  touchEndX.value = event.changedTouches[0].clientX
  
  const deltaX = touchStartX.value - touchEndX.value
  const minSwipeDistance = 50
  
  if (Math.abs(deltaX) > minSwipeDistance) {
    if (deltaX > 0) {
      nextSlide()
    } else {
      prevSlide()
    }
  }
}

// 键盘事件处理
const handleKeydown = (event) => {
  switch (event.key) {
    case 'ArrowLeft':
      prevSlide()
      break
    case 'ArrowRight':
      nextSlide()
      break
    case ' ':
      event.preventDefault()
      if (isAutoplayPaused.value) {
        resumeAutoplay()
      } else {
        pauseAutoplay()
      }
      break
  }
}

// 监听当前索引变化
watch(currentIndex, () => {
  resetProgress()
})

// 生命周期
onMounted(() => {
  startAutoplay()
  document.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  stopAutoplay()
  document.removeEventListener('keydown', handleKeydown)
})

// 暴露方法
defineExpose({
  goToSlide,
  nextSlide,
  prevSlide,
  pauseAutoplay,
  resumeAutoplay,
  currentIndex: computed(() => currentIndex.value)
})
</script>

<style lang="scss" scoped>
// 组件特定样式
.photography-carousel {
  // 确保轮播容器正确显示
  &__container {
    will-change: transform;
  }
  
  // 触摸设备优化
  @media (hover: none) and (pointer: coarse) {
    &__controls {
      opacity: 0.8;
    }
  }
}
</style>