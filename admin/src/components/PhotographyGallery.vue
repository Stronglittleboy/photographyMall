<template>
  <div class="photography-gallery">
    <!-- 网格布局 -->
    <div v-if="layout === 'grid'" :class="gridClasses">
      <div
        v-for="(image, index) in images"
        :key="index"
        class="photography-gallery__item"
        @click="openViewer(index)"
      >
        <div class="photography-gallery__item-wrapper">
          <img
            v-if="!image.loading && !image.error"
            :src="image.src"
            :alt="image.alt"
            class="photography-gallery__image"
            @load="handleImageLoad(index)"
            @error="handleImageError(index)"
          />
          
          <!-- 加载状态 -->
          <div v-if="image.loading" class="photography-gallery__loading">
            <i class="el-icon-loading"></i>
          </div>
          
          <!-- 错误状态 -->
          <div v-if="image.error" class="photography-gallery__error">
            <i class="el-icon-picture-outline"></i>
            <span>加载失败</span>
          </div>
          
          <!-- 遮罩层 -->
          <div class="photography-gallery__overlay">
            <div v-if="image.title" class="photography-gallery__title">
              {{ image.title }}
            </div>
            <div v-if="image.description" class="photography-gallery__description">
              {{ image.description }}
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 瀑布流布局 -->
    <div v-else-if="layout === 'masonry'" class="photography-gallery__masonry">
      <div
        v-for="(image, index) in images"
        :key="index"
        class="photography-gallery__item"
        @click="openViewer(index)"
      >
        <img
          v-if="!image.loading && !image.error"
          :src="image.src"
          :alt="image.alt"
          class="photography-gallery__image"
          @load="handleImageLoad(index)"
          @error="handleImageError(index)"
        />
        
        <!-- 加载和错误状态 -->
        <div v-if="image.loading" class="photography-gallery__loading">
          <i class="el-icon-loading"></i>
        </div>
        
        <div v-if="image.error" class="photography-gallery__error">
          <i class="el-icon-picture-outline"></i>
          <span>加载失败</span>
        </div>
        
        <!-- 遮罩层 -->
        <div class="photography-gallery__overlay">
          <div v-if="image.title" class="photography-gallery__title">
            {{ image.title }}
          </div>
          <div v-if="image.description" class="photography-gallery__description">
            {{ image.description }}
          </div>
        </div>
      </div>
    </div>
    
    <!-- 图片查看器 -->
    <div
      v-if="showViewer"
      :class="['photography-viewer', { 'is-active': viewerActive }]"
      @click="closeViewer"
    >
      <!-- 关闭按钮 -->
      <div class="photography-viewer__close" @click="closeViewer">
        <i class="el-icon-close"></i>
      </div>
      
      <!-- 图片容器 -->
      <div class="photography-viewer__container" @click.stop>
        <img
          :src="currentImage?.src"
          :alt="currentImage?.alt"
          class="photography-viewer__image"
        />
        
        <!-- 导航按钮 -->
        <div
          v-if="images.length > 1"
          class="photography-viewer__nav photography-viewer__nav--prev"
          @click="prevImage"
        >
          <i class="el-icon-arrow-left"></i>
        </div>
        
        <div
          v-if="images.length > 1"
          class="photography-viewer__nav photography-viewer__nav--next"
          @click="nextImage"
        >
          <i class="el-icon-arrow-right"></i>
        </div>
        
        <!-- 图片信息 -->
        <div v-if="currentImage?.title || showCounter" class="photography-viewer__info">
          <div v-if="currentImage?.title" class="title">
            {{ currentImage.title }}
          </div>
          <div v-if="showCounter" class="counter">
            {{ currentIndex + 1 }} / {{ images.length }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

// Props定义
const props = defineProps({
  // 图片数据
  images: {
    type: Array,
    default: () => []
  },
  // 布局类型
  layout: {
    type: String,
    default: 'grid',
    validator: (value) => ['grid', 'masonry'].includes(value)
  },
  // 网格列数
  columns: {
    type: Number,
    default: 3,
    validator: (value) => [2, 3, 4].includes(value)
  },
  // 是否显示查看器
  enableViewer: {
    type: Boolean,
    default: true
  },
  // 是否显示计数器
  showCounter: {
    type: Boolean,
    default: true
  },
  // 懒加载
  lazyLoad: {
    type: Boolean,
    default: true
  }
})

// Emits定义
const emit = defineEmits(['image-click', 'image-load', 'image-error'])

// 响应式数据
const showViewer = ref(false)
const viewerActive = ref(false)
const currentIndex = ref(0)

// 计算属性
const gridClasses = computed(() => {
  return [
    'photography-gallery__grid',
    `photography-gallery__grid--${props.columns}-col`
  ]
})

const currentImage = computed(() => {
  return props.images[currentIndex.value]
})

// 打开查看器
const openViewer = (index) => {
  if (!props.enableViewer) {
    emit('image-click', { image: props.images[index], index })
    return
  }
  
  currentIndex.value = index
  showViewer.value = true
  
  // 延迟激活动画
  setTimeout(() => {
    viewerActive.value = true
  }, 10)
  
  // 禁用页面滚动
  document.body.style.overflow = 'hidden'
}

// 关闭查看器
const closeViewer = () => {
  viewerActive.value = false
  
  setTimeout(() => {
    showViewer.value = false
    document.body.style.overflow = ''
  }, 300)
}

// 上一张图片
const prevImage = () => {
  currentIndex.value = currentIndex.value > 0 
    ? currentIndex.value - 1 
    : props.images.length - 1
}

// 下一张图片
const nextImage = () => {
  currentIndex.value = currentIndex.value < props.images.length - 1 
    ? currentIndex.value + 1 
    : 0
}

// 图片加载完成
const handleImageLoad = (index) => {
  const image = props.images[index]
  if (image) {
    image.loading = false
    image.error = false
  }
  emit('image-load', { image, index })
}

// 图片加载错误
const handleImageError = (index) => {
  const image = props.images[index]
  if (image) {
    image.loading = false
    image.error = true
  }
  emit('image-error', { image, index })
}

// 键盘事件处理
const handleKeydown = (event) => {
  if (!showViewer.value) return
  
  switch (event.key) {
    case 'Escape':
      closeViewer()
      break
    case 'ArrowLeft':
      prevImage()
      break
    case 'ArrowRight':
      nextImage()
      break
  }
}

// 生命周期
onMounted(() => {
  document.addEventListener('keydown', handleKeydown)
  
  // 初始化图片加载状态
  props.images.forEach(image => {
    if (image.loading === undefined) {
      image.loading = true
    }
    if (image.error === undefined) {
      image.error = false
    }
  })
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown)
  document.body.style.overflow = ''
})

// 暴露方法
defineExpose({
  openViewer,
  closeViewer,
  prevImage,
  nextImage,
  currentIndex: computed(() => currentIndex.value)
})
</script>

<style lang="scss" scoped>
// 组件特定样式已在全局样式中定义
</style>