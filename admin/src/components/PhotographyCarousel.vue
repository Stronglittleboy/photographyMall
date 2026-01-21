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
// 轮播图组件样式 - 协调色系和优化视觉效果
// 符合需求 3.4: 调整指示器颜色为协调色系，优化轮播图的视觉效果

// 基础轮播样式
.photography-carousel {
  position: relative;
  width: 100%;
  height: 600rpx;
  overflow: hidden;
  border-radius: var(--border-radius-base, 12rpx);
  box-shadow: var(--shadow-base, 0 4rpx 20rpx rgba(0, 0, 0, 0.08));
  
  // 轮播容器
  &__container {
    display: flex;
    width: 100%;
    height: 100%;
    transition: var(--transition-base, all 0.3s ease);
    will-change: transform;
  }
  
  // 轮播项
  &__item {
    position: relative;
    flex: 0 0 100%;
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    
    // 背景图片
    &-bg {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      object-fit: cover;
      z-index: 1;
    }
    
    // 渐变遮罩 - 使用黑灰色系
    &-overlay {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: linear-gradient(
        135deg,
        rgba(44, 44, 44, 0.3) 0%,
        rgba(139, 139, 139, 0.2) 50%,
        rgba(44, 44, 44, 0.4) 100%
      );
      z-index: 2;
    }
    
    // 内容区域
    &-content {
      position: relative;
      z-index: 3;
      text-align: center;
      color: var(--surface-white, #FFFFFF);
      padding: var(--spacing-2xl, 48rpx);
      max-width: 800rpx;
    }
    
    // 标题
    &-title {
      font-size: var(--font-size-xl, 36rpx);
      font-weight: var(--font-weight-semibold, 600);
      margin-bottom: var(--spacing-base, 16rpx);
      text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.3);
    }
    
    // 副标题
    &-subtitle {
      font-size: var(--font-size-lg, 32rpx);
      font-weight: var(--font-weight-medium, 500);
      margin-bottom: var(--spacing-sm, 12rpx);
      opacity: 0.9;
      text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.3);
    }
    
    // 描述
    &-description {
      font-size: var(--font-size-base, 28rpx);
      line-height: 1.6;
      margin-bottom: var(--spacing-lg, 24rpx);
      opacity: 0.8;
      text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.3);
    }
    
    // 操作按钮
    &-actions {
      display: flex;
      gap: var(--spacing-base, 16rpx);
      justify-content: center;
      flex-wrap: wrap;
    }
  }
  
  // 指示器 - 使用协调色系
  &__indicators {
    position: absolute;
    bottom: var(--spacing-lg, 24rpx);
    left: 50%;
    transform: translateX(-50%);
    display: flex;
    gap: var(--spacing-sm, 12rpx);
    z-index: 4;
    
    &-item {
      width: 12rpx;
      height: 12rpx;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.4);
      cursor: pointer;
      transition: var(--transition-base, all 0.3s ease);
      
      &:hover {
        background: rgba(255, 255, 255, 0.6);
        transform: scale(1.2);
      }
      
      &.is-active {
        background: var(--accent-gold, #D4AF37);
        transform: scale(1.3);
        box-shadow: 0 0 12rpx rgba(212, 175, 55, 0.5);
      }
    }
  }
  
  // 控制按钮 - 使用黑灰色系
  &__controls {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    z-index: 4;
    
    .control-button {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
      background: rgba(44, 44, 44, 0.8);
      color: var(--surface-white, #FFFFFF);
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      transition: var(--transition-base, all 0.3s ease);
      backdrop-filter: blur(10rpx);
      
      &:hover {
        background: rgba(44, 44, 44, 0.9);
        transform: scale(1.1);
        box-shadow: var(--shadow-base, 0 4rpx 20rpx rgba(0, 0, 0, 0.08));
      }
      
      i {
        font-size: var(--font-size-lg, 32rpx);
      }
    }
    
    &--prev {
      left: var(--spacing-lg, 24rpx);
    }
    
    &--next {
      right: var(--spacing-lg, 24rpx);
    }
  }
  
  // 进度条 - 使用香槟金色
  &__progress {
    position: absolute;
    bottom: 0;
    left: 0;
    width: 100%;
    height: 4rpx;
    background: rgba(255, 255, 255, 0.2);
    z-index: 4;
    
    &-bar {
      height: 100%;
      background: linear-gradient(90deg, var(--accent-gold, #D4AF37) 0%, #E6C547 100%);
      transition: width 0.1s linear;
    }
  }
  
  // 缩略图导航
  &__thumbnails {
    position: absolute;
    bottom: var(--spacing-lg, 24rpx);
    left: 50%;
    transform: translateX(-50%);
    display: flex;
    gap: var(--spacing-sm, 12rpx);
    z-index: 4;
    
    &-item {
      width: 120rpx;
      height: 80rpx;
      border-radius: var(--border-radius-xs, 4rpx);
      overflow: hidden;
      cursor: pointer;
      transition: var(--transition-base, all 0.3s ease);
      border: 2rpx solid transparent;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      &:hover {
        transform: scale(1.05);
        border-color: rgba(255, 255, 255, 0.5);
      }
      
      &.is-active {
        border-color: var(--accent-gold, #D4AF37);
        box-shadow: 0 0 12rpx rgba(212, 175, 55, 0.5);
      }
    }
  }
  
  // 轮播类型变体
  &--fullscreen {
    height: 100vh;
    border-radius: 0;
  }
  
  &--compact {
    height: 400rpx;
  }
  
  &--card {
    border-radius: var(--border-radius-lg, 20rpx);
    box-shadow: var(--shadow-lg, 0 12rpx 32rpx rgba(0, 0, 0, 0.08));
  }
  
  // 动画效果变体
  &--fade {
    .photography-carousel__item {
      position: absolute;
      opacity: 0;
      transition: opacity var(--duration-base, 0.3s) var(--ease-out, ease-out);
      
      &.is-active {
        opacity: 1;
      }
    }
  }
  
  &--parallax {
    .photography-carousel__item-bg {
      transform: scale(1.1);
      transition: transform var(--duration-slow, 0.5s) var(--ease-out, ease-out);
    }
    
    .photography-carousel__item.is-active .photography-carousel__item-bg {
      transform: scale(1);
    }
  }
  
  // 触摸设备优化
  @media (hover: none) and (pointer: coarse) {
    &__controls {
      opacity: 0.8;
      
      .control-button {
        width: 100rpx;
        height: 100rpx;
      }
    }
    
    &__indicators {
      bottom: var(--spacing-xl, 32rpx);
      
      &-item {
        width: 16rpx;
        height: 16rpx;
      }
    }
  }
  
  // 响应式适配
  @media screen and (max-width: 768px) {
    height: 500rpx;
    
    &__item-content {
      padding: var(--spacing-lg, 24rpx);
    }
    
    &__item-title {
      font-size: var(--font-size-lg, 32rpx);
    }
    
    &__item-subtitle {
      font-size: var(--font-size-base, 28rpx);
    }
    
    &__item-description {
      font-size: var(--font-size-sm, 24rpx);
    }
    
    &__controls .control-button {
      width: 60rpx;
      height: 60rpx;
      
      i {
        font-size: var(--font-size-base, 28rpx);
      }
    }
  }
  
  @media screen and (max-width: 480px) {
    height: 400rpx;
    
    &__item-content {
      padding: var(--spacing-base, 16rpx);
    }
    
    &__thumbnails {
      display: none;
    }
    
    &__controls {
      &--prev {
        left: var(--spacing-base, 16rpx);
      }
      
      &--next {
        right: var(--spacing-base, 16rpx);
      }
    }
  }
  
  // 深色模式适配
  @media (prefers-color-scheme: dark) {
    &__item-overlay {
      background: linear-gradient(
        135deg,
        rgba(255, 255, 255, 0.1) 0%,
        rgba(176, 176, 176, 0.05) 50%,
        rgba(255, 255, 255, 0.15) 100%
      );
    }
    
    &__controls .control-button {
      background: rgba(255, 255, 255, 0.8);
      color: var(--brand-primary, #2C2C2C);
      
      &:hover {
        background: rgba(255, 255, 255, 0.9);
      }
    }
  }
  
  // 减少动画模式
  @media (prefers-reduced-motion: reduce) {
    &__container,
    &__item,
    &__indicators-item,
    &__controls .control-button,
    &__thumbnails-item {
      transition: none;
    }
    
    &__item-bg {
      transform: none !important;
    }
  }
}
</style>