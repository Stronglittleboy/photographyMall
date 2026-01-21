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
// 摄影卡片组件样式 - 统一设计系统
// 符合需求 3.2: 统一卡片的圆角、阴影和间距，应用新的背景色系统

// 基础卡片样式
.photography-card {
  background: var(--surface-white, #FFFFFF);
  border-radius: var(--border-radius-base, 12rpx);
  box-shadow: var(--shadow-xs, 0 2rpx 8rpx rgba(0, 0, 0, 0.08));
  border: 1rpx solid var(--border-light, #E8E8E8);
  overflow: hidden;
  transition: var(--transition-base, all 0.3s ease);
  position: relative;
  
  &:hover {
    box-shadow: var(--shadow-base, 0 4rpx 20rpx rgba(0, 0, 0, 0.08));
    transform: translateY(-2rpx);
  }
}

// 卡片内容区域
.photography-card__content {
  padding: var(--spacing-lg, 24rpx);
}

// 卡片标题
.photography-card__title {
  font-size: var(--font-size-lg, 32rpx);
  font-weight: var(--font-weight-semibold, 600);
  color: var(--text-primary, #111111);
  line-height: 1.2;
  margin-bottom: var(--spacing-sm, 12rpx);
  
  // 文本溢出处理
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

// 卡片描述
.photography-card__description {
  font-size: var(--font-size-base, 28rpx);
  color: var(--text-secondary, #666666);
  line-height: 1.4;
  margin-bottom: var(--spacing-base, 16rpx);
  
  // 文本溢出处理
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

// 卡片图片
.photography-card__image {
  position: relative;
  width: 100%;
  height: 400rpx;
  overflow: hidden;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: var(--transition-slow, transform 0.5s ease-out);
  }
  
  &:hover img {
    transform: scale(1.05);
  }
}

// 图片标签
.photography-card__image-tag {
  position: absolute;
  top: var(--spacing-base, 16rpx);
  right: var(--spacing-base, 16rpx);
  background: var(--brand-primary, #2C2C2C);
  color: var(--surface-white, #FFFFFF);
  padding: var(--spacing-xs, 8rpx) var(--spacing-sm, 12rpx);
  border-radius: var(--border-radius-xs, 4rpx);
  font-size: var(--font-size-xs, 20rpx);
  font-weight: var(--font-weight-semibold, 600);
}

// 标签组
.photography-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-xs, 8rpx);
  margin-bottom: var(--spacing-base, 16rpx);
}

.photography-card__tag {
  // 使用新的设计令牌系统 - 高端极简风格
  background: var(--surface-light, #FAFBFC);
  color: var(--text-secondary, #666666);
  border: 1rpx solid var(--border-light, #E8E8E8);
  padding: var(--spacing-xs, 8rpx) var(--spacing-sm, 12rpx);
  border-radius: var(--border-radius-xs, 4rpx);
  font-size: var(--font-size-xs, 20rpx);
  font-weight: var(--font-weight-medium, 500);
  transition: var(--transition-base, all 0.3s ease);
}

// 价格区域
.photography-card__price {
  display: flex;
  align-items: baseline;
  gap: var(--spacing-xs, 8rpx);
  margin-bottom: var(--spacing-base, 16rpx);
  font-size: var(--font-size-xl, 36rpx);
  font-weight: var(--font-weight-semibold, 600);
  color: var(--accent-gold, #D4AF37);
}

.photography-card__price-unit {
  font-size: var(--font-size-sm, 24rpx);
  color: var(--text-tertiary, #999999);
}

.photography-card__price-original {
  font-size: var(--font-size-base, 28rpx);
  color: var(--text-tertiary, #999999);
  text-decoration: line-through;
}

// 元信息
.photography-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-base, 16rpx);
  margin-bottom: var(--spacing-base, 16rpx);
}

.photography-card__meta-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs, 8rpx);
  font-size: var(--font-size-sm, 24rpx);
  color: var(--text-tertiary, #999999);
}

// 服务特点
.photography-card__features {
  list-style: none;
  padding: 0;
  margin: 0 0 var(--spacing-base, 16rpx);
  
  li {
    font-size: var(--font-size-sm, 24rpx);
    color: var(--text-secondary, #666666);
    margin-bottom: var(--spacing-xs, 8rpx);
    position: relative;
    padding-left: var(--spacing-lg, 24rpx);
    
    &::before {
      content: '✓';
      position: absolute;
      left: 0;
      color: var(--accent-gold, #D4AF37);
      font-weight: var(--font-weight-semibold, 600);
    }
  }
}

// 摄影师信息
.photography-card__photographer {
  display: flex;
  align-items: center;
  gap: var(--spacing-base, 16rpx);
  padding: var(--spacing-lg, 24rpx);
  border-top: 1rpx solid var(--border-light, #E8E8E8);
}

.photography-card__photographer-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  object-fit: cover;
}

.photography-card__photographer-info {
  .name {
    font-size: var(--font-size-base, 28rpx);
    font-weight: var(--font-weight-semibold, 600);
    color: var(--text-primary, #111111);
    margin-bottom: var(--spacing-xs, 8rpx);
  }
  
  .role {
    font-size: var(--font-size-sm, 24rpx);
    color: var(--text-tertiary, #999999);
  }
}

// 卡片底部
.photography-card__footer {
  padding: var(--spacing-lg, 24rpx);
  border-top: 1rpx solid var(--border-light, #E8E8E8);
  background: var(--surface-light, #FAFBFC);
}

// 卡片类型变体
.photography-card--work {
  .photography-card__image {
    height: 300rpx;
  }
}

.photography-card--service {
  text-align: center;
  
  .photography-card__content {
    padding: var(--spacing-2xl, 48rpx) var(--spacing-lg, 24rpx);
  }
}

.photography-card--compact {
  .photography-card__content {
    padding: var(--spacing-base, 16rpx);
  }
  
  .photography-card__image {
    height: 200rpx;
  }
}

.photography-card--horizontal {
  display: flex;
  
  .photography-card__image {
    width: 200rpx;
    height: 150rpx;
    flex-shrink: 0;
  }
  
  .photography-card__content {
    flex: 1;
  }
}

// 卡片样式变体
.photography-card--borderless {
  border: none;
  box-shadow: none;
}

.photography-card--shadow {
  box-shadow: var(--shadow-md, 0 8rpx 24rpx rgba(0, 0, 0, 0.12));
  
  &:hover {
    box-shadow: var(--shadow-lg, 0 12rpx 32rpx rgba(0, 0, 0, 0.08));
    transform: translateY(-4rpx);
  }
}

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
  opacity: 0.6;
}

// 深色模式适配
@media (prefers-color-scheme: dark) {
  .photography-card {
    background: var(--surface-color);
    border-color: var(--border-color);
  }
  
  .photography-card__footer {
    background: var(--background-secondary);
  }
}
</style>