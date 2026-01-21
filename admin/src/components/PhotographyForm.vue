<template>
  <div :class="formClasses">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      :label-position="labelPosition"
      :label-width="labelWidth"
      :size="size"
      @submit.prevent="handleSubmit"
    >
      <slot></slot>
    </el-form>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

// Props定义
const props = defineProps({
  // 表单数据
  modelValue: {
    type: Object,
    default: () => ({})
  },
  // 验证规则
  rules: {
    type: Object,
    default: () => ({})
  },
  // 标签位置
  labelPosition: {
    type: String,
    default: 'right',
    validator: (value) => ['left', 'right', 'top'].includes(value)
  },
  // 标签宽度
  labelWidth: {
    type: String,
    default: '120px'
  },
  // 表单尺寸
  size: {
    type: String,
    default: 'default',
    validator: (value) => ['large', 'default', 'small'].includes(value)
  },
  // 表单主题
  theme: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'floating', 'themed'].includes(value)
  },
  // 是否禁用
  disabled: {
    type: Boolean,
    default: false
  }
})

// Emits定义
const emit = defineEmits(['update:modelValue', 'submit', 'validate'])

// 表单引用
const formRef = ref(null)

// 表单数据
const formData = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 表单规则
const formRules = computed(() => props.rules)

// 计算表单样式类
const formClasses = computed(() => {
  const classes = ['photography-form']
  
  // 表单主题
  if (props.theme !== 'default') {
    classes.push(`photography-form--${props.theme}`)
  }
  
  // 禁用状态
  if (props.disabled) {
    classes.push('photography-form--disabled')
  }
  
  return classes
})

// 表单提交处理
const handleSubmit = () => {
  formRef.value?.validate((valid, fields) => {
    if (valid) {
      emit('submit', formData.value)
    } else {
      emit('validate', { valid, fields })
    }
  })
}

// 表单验证
const validate = (callback) => {
  return formRef.value?.validate(callback)
}

// 验证指定字段
const validateField = (props, callback) => {
  return formRef.value?.validateField(props, callback)
}

// 重置表单
const resetFields = () => {
  formRef.value?.resetFields()
}

// 清除验证
const clearValidate = (props) => {
  formRef.value?.clearValidate(props)
}

// 暴露方法
defineExpose({
  validate,
  validateField,
  resetFields,
  clearValidate,
  formRef
})
</script>

<style lang="scss" scoped>
// 禁用状态
.photography-form--disabled {
  pointer-events: none;
  opacity: 0.6;
}
</style>