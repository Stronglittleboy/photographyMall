<template>
  <button
    :class="buttonClasses"
    :disabled="disabled || loading"
    @click="handleClick"
  >
    <!-- 左侧图标 -->
    <span
      v-if="iconLeft && !loading"
      class="photography-button__icon photography-button__icon--left"
    >
      <i :class="iconLeft"></i>
    </span>
    
    <!-- 加载图标 -->
    <span
      v-if="loading"
      class="photography-button__icon photography-button__icon--left"
    >
      <i class="el-icon-loading"></i>
    </span>
    
    <!-- 按钮文字 -->
    <span v-if="$slots.default" class="photography-button__text">
      <slot></slot>
    </span>
    
    <!-- 右侧图标 -->
    <span
      v-if="iconRight && !loading"
      class="photography-button__icon photography-button__icon--right"
    >
      <i :class="iconRight"></i>
    </span>
  </button>
</template>

<script setup>
import { computed } from 'vue'

// Props定义
const props = defineProps({
  // 按钮类型
  type: {
    type: String,
    default: 'primary',
    validator: (value) => ['primary', 'secondary', 'text', 'danger', 'success'].includes(value)
  },
  // 按钮尺寸
  size: {
    type: String,
    default: 'medium',
    validator: (value) => ['small', 'medium', 'large'].includes(value)
  },
  // 是否禁用
  disabled: {
    type: Boolean,
    default: false
  },
  // 是否加载中
  loading: {
    type: Boolean,
    default: false
  },
  // 是否为块级按钮
  block: {
    type: Boolean,
    default: false
  },
  // 是否为图标按钮
  iconOnly: {
    type: Boolean,
    default: false
  },
  // 左侧图标
  iconLeft: {
    type: String,
    default: ''
  },
  // 右侧图标
  iconRight: {
    type: String,
    default: ''
  },
  // 摄影主题装饰
  theme: {
    type: String,
    default: '',
    validator: (value) => ['', 'camera', 'aperture', 'pulse'].includes(value)
  }
})

// Emits定义
const emit = defineEmits(['click'])

// 计算按钮样式类
const buttonClasses = computed(() => {
  const classes = ['photography-button']
  
  // 按钮类型
  classes.push(`photography-button--${props.type}`)
  
  // 按钮尺寸
  classes.push(`photography-button--${props.size}`)
  
  // 块级按钮
  if (props.block) {
    classes.push('photography-button--block')
  }
  
  // 图标按钮
  if (props.iconOnly) {
    classes.push('photography-button--icon')
  }
  
  // 加载状态
  if (props.loading) {
    classes.push('is-loading')
  }
  
  // 禁用状态
  if (props.disabled) {
    classes.push('is-disabled')
  }
  
  // 摄影主题装饰
  if (props.theme) {
    classes.push(`photography-button--${props.theme}`)
  }
  
  return classes
})

// 点击事件处理
const handleClick = (event) => {
  if (!props.disabled && !props.loading) {
    emit('click', event)
  }
}
</script>

<style lang="scss" scoped>
// 按钮组件样式 - 应用黑灰色系主色调
// 符合需求 3.1: 应用黑灰色系主色调，统一圆角和阴影效果

// 基础按钮样式
.photography-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  
  // 基础样式 - 应用黑灰色系
  border: none;
  outline: none;
  cursor: pointer;
  text-decoration: none;
  font-family: var(--font-family-primary, 'PingFang SC', -apple-system, BlinkMacSystemFont, sans-serif);
  font-weight: var(--font-weight-medium);
  line-height: 1;
  white-space: nowrap;
  vertical-align: middle;
  
  // 统一圆角和阴影效果
  border-radius: var(--border-radius-sm, 8rpx);
  box-shadow: var(--shadow-xs, 0 2rpx 8rpx rgba(0,0,0,0.08));
  
  // 过渡效果
  transition: var(--transition-base, all 0.3s ease);
  
  // 触摸优化
  -webkit-tap-highlight-color: transparent;
  touch-action: manipulation;
  -webkit-user-select: none;
  user-select: none;
}

// 主要按钮 - 黑灰色系
.photography-button--primary {
  background: linear-gradient(135deg, var(--brand-primary, #2C2C2C) 0%, #404040 100%);
  color: var(--surface-white, #FFFFFF);
  padding: var(--spacing-base, 16rpx) var(--spacing-xl, 32rpx);
  font-size: var(--font-size-base, 28rpx);
  
  &:hover {
    box-shadow: var(--shadow-base, 0 4rpx 20rpx rgba(0,0,0,0.08));
    transform: translateY(-2rpx);
  }
  
  &:active {
    transform: translateY(1rpx) scale(0.98);
    box-shadow: var(--shadow-xs, 0 2rpx 8rpx rgba(0,0,0,0.08));
  }
}

// 次要按钮 - 描边样式
.photography-button--secondary {
  background: var(--surface-white, #FFFFFF);
  color: var(--brand-primary, #2C2C2C);
  border: 1rpx solid var(--border-light, #E8E8E8);
  padding: var(--spacing-base, 16rpx) var(--spacing-xl, 32rpx);
  font-size: var(--font-size-base, 28rpx);
  
  &:hover {
    background: var(--surface-light, #FAFBFC);
    border-color: var(--brand-secondary, #8B8B8B);
    box-shadow: var(--shadow-sm, 0 4rpx 12rpx rgba(0,0,0,0.08));
    transform: translateY(-1rpx);
  }
  
  &:active {
    background: var(--border-light, #E8E8E8);
    transform: scale(0.98);
  }
}

// 文字按钮 - 极简风格
.photography-button--text {
  background: transparent;
  color: var(--brand-primary, #2C2C2C);
  border: none;
  box-shadow: none;
  padding: var(--spacing-sm, 12rpx) var(--spacing-base, 16rpx);
  font-size: var(--font-size-base, 28rpx);
  
  &:hover {
    background: var(--surface-light, #FAFBFC);
  }
  
  &:active {
    background: var(--border-light, #E8E8E8);
    transform: scale(0.98);
  }
}

// 按钮尺寸
.photography-button--small {
  padding: var(--spacing-xs, 8rpx) var(--spacing-sm, 12rpx);
  font-size: var(--font-size-sm, 24rpx);
  border-radius: var(--border-radius-xs, 4rpx);
}

.photography-button--large {
  padding: var(--spacing-lg, 24rpx) var(--spacing-2xl, 48rpx);
  font-size: var(--font-size-lg, 32rpx);
  border-radius: var(--border-radius-base, 12rpx);
}

// 块级按钮
.photography-button--block {
  width: 100%;
}

// 禁用状态
.photography-button.is-disabled {
  opacity: 0.6;
  cursor: not-allowed;
  pointer-events: none;
}

// 加载动画
.photography-button.is-loading {
  .photography-button__icon {
    animation: rotate 1s linear infinite;
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// 摄影主题特殊效果 - 使用黑灰色系
.photography-button--camera {
  position: relative;
  
  &::after {
    content: '📷';
    position: absolute;
    right: 8px;
    top: 50%;
    transform: translateY(-50%);
    opacity: 0.3;
    font-size: 12px;
    transition: all 0.3s ease;
    color: var(--brand-secondary, #8B8B8B);
  }
  
  &:hover::after {
    opacity: 0.6;
    transform: translateY(-50%) scale(1.2);
  }
}

.photography-button--aperture {
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    width: 10px;
    height: 10px;
    border: 2px solid var(--brand-secondary, #8B8B8B);
    border-radius: 50%;
    transform: translate(-50%, -50%);
    opacity: 0;
    transition: all 0.3s ease;
  }
  
  &:hover::before {
    opacity: 0.3;
    width: 20px;
    height: 20px;
  }
}

// 图标样式
.photography-button__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  
  &--left {
    margin-right: var(--spacing-xs, 8rpx);
  }
  
  &--right {
    margin-left: var(--spacing-xs, 8rpx);
  }
}
</style>