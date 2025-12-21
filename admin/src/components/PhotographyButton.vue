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
// 组件样式已在全局样式中定义，这里可以添加特定的组件样式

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

// 摄影主题特殊效果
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
    border: 2px solid currentColor;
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
</style>