<template>
  <div :class="cardClasses">
    <!-- 卡片图片 -->
    <div v-if="image || $slots.image" class="photography-card__image">
      <slot name="image">
        <img :src="image" :alt="title" />
      </slot>
      
      <!-- 图片标签 -->
      <div v-if="tag" class="photography-card__image-tag">
        {{ tag }}
      </div>
      
      <!-- 图片遮罩层 -->
      <div v-if="$slots.overlay" class="photography-card__image-overlay">
        <slot name="overlay"></slot>
      </div>
      
      <!-- 服务图标叠加 -->
      <div v-if="serviceIcon" class="photography-card__image-icon">
        <i :class="serviceIcon"></i>
      </div>
      
      <!-- 作品信息叠加 -->
      <div v-if="workInfo" class="photography-card__image-info">
        <h3>{{ workInfo.title }}</h3>
        <p>{{ workInfo.description }}</p>
      </div>
    </div>
    
    <!-- 卡片内容 -->
    <div class="photography-card__content">
      <!-- 标题 -->
      <h3 v-if="title" class="photography-card__title">
        {{ title }}
      </h3>
      
      <!-- 描述 -->
      <p v-if="description" class="photography-card__description">
        {{ description }}
      </p>
      
      <!-- 元信息 -->
      <div v-if="meta && meta.length" class="photography-card__meta">
        <div
          v-for="(item, index) in meta"
          :key="index"
          class="photography-card__meta-item"
        >
          <i v-if="item.icon" :class="item.icon"></i>
          <span>{{ item.text }}</span>
        </div>
      </div>
      
      <!-- 标签组 -->
      <div v-if="tags && tags.length" class="photography-card__tags">
        <span
          v-for="(tag, index) in tags"
          :key="index"
          class="photography-card__tag"
        >
          {{ tag }}
        </span>
      </div>
      
      <!-- 服务特点 -->
      <ul v-if="features && features.length" class="photography-card__features">
        <li v-for="(feature, index) in features" :key="index">
          {{ feature }}
        </li>
      </ul>
      
      <!-- 价格 -->
      <div v-if="price" class="photography-card__price">
        ¥{{ price }}
        <span v-if="priceUnit" class="photography-card__price-unit">{{ priceUnit }}</span>
        <span v-if="originalPrice" class="photography-card__price-original">
          ¥{{ originalPrice }}
        </span>
      </div>
      
      <!-- 自定义内容 -->
      <slot></slot>
    </div>
    
    <!-- 摄影师信息 -->
    <div v-if="photographer" class="photography-card__photographer">
      <img
        :src="photographer.avatar"
        :alt="photographer.name"
        class="photography-card__photographer-avatar"
      />
      <div class="photography-card__photographer-info">
        <div class="name">{{ photographer.name }}</div>
        <div class="role">{{ photographer.role }}</div>
      </div>
    </div>
    
    <!-- 卡片底部 -->
    <div v-if="$slots.footer" class="photography-card__footer">
      <slot name="footer"></slot>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

// Props定义
const props = defineProps({
  // 卡片类型
  type: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'work', 'service', 'compact', 'horizontal'].includes(value)
  },
  // 卡片样式
  variant: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'borderless', 'shadow'].includes(value)
  },
  // 图片
  image: {
    type: String,
    default: ''
  },
  // 标题
  title: {
    type: String,
    default: ''
  },
  // 描述
  description: {
    type: String,
    default: ''
  },
  // 价格
  price: {
    type: [String, Number],
    default: null
  },
  // 价格单位
  priceUnit: {
    type: String,
    default: ''
  },
  // 原价
  originalPrice: {
    type: [String, Number],
    default: null
  },
  // 图片标签
  tag: {
    type: String,
    default: ''
  },
  // 标签组
  tags: {
    type: Array,
    default: () => []
  },
  // 元信息
  meta: {
    type: Array,
    default: () => []
  },
  // 服务特点
  features: {
    type: Array,
    default: () => []
  },
  // 服务图标
  serviceIcon: {
    type: String,
    default: ''
  },
  // 作品信息
  workInfo: {
    type: Object,
    default: null
  },
  // 摄影师信息
  photographer: {
    type: Object,
    default: null
  },
  // 是否加载中
  loading: {
    type: Boolean,
    default: false
  },
  // 是否可点击
  clickable: {
    type: Boolean,
    default: false
  }
})

// Emits定义
const emit = defineEmits(['click'])

// 计算卡片样式类
const cardClasses = computed(() => {
  const classes = ['photography-card']
  
  // 卡片类型
  if (props.type !== 'default') {
    classes.push(`photography-card--${props.type}`)
  }
  
  // 卡片样式变体
  if (props.variant !== 'default') {
    classes.push(`photography-card--${props.variant}`)
  }
  
  // 加载状态
  if (props.loading) {
    classes.push('photography-card--loading')
  }
  
  // 可点击
  if (props.clickable) {
    classes.push('photography-card--clickable')
  }
  
  return classes
})

// 点击事件处理
const handleClick = (event) => {
  if (props.clickable) {
    emit('click', event)
  }
}
</script>

<style lang="scss" scoped>
// 可点击卡片样式
.photography-card--clickable {
  cursor: pointer;
  
  &:active {
    transform: translateY(-2px) scale(0.98);
  }
}

// 加载状态特殊处理
.photography-card--loading {
  pointer-events: none;
}
</style>