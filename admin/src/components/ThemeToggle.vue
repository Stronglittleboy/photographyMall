<template>
  <div class="theme-toggle">
    <PhotographyButton
      :type="isDark ? 'secondary' : 'primary'"
      size="medium"
      :icon-left="isDark ? 'el-icon-sunny' : 'el-icon-moon'"
      @click="toggleTheme"
      class="theme-toggle__button"
    >
      {{ isDark ? '浅色模式' : '深色模式' }}
    </PhotographyButton>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import PhotographyButton from './PhotographyButton.vue'

// 响应式数据
const isDark = ref(false)

// 切换主题
const toggleTheme = () => {
  isDark.value = !isDark.value
  applyTheme(isDark.value)
  saveThemePreference(isDark.value)
}

// 应用主题
const applyTheme = (dark) => {
  const html = document.documentElement
  
  if (dark) {
    html.setAttribute('data-theme', 'dark')
    html.classList.add('dark-theme')
  } else {
    html.removeAttribute('data-theme')
    html.classList.remove('dark-theme')
  }
  
  // 添加切换动画类
  html.classList.add('theme-transitioning')
  
  // 动画完成后移除类
  setTimeout(() => {
    html.classList.remove('theme-transitioning')
  }, 300)
}

// 保存主题偏好
const saveThemePreference = (dark) => {
  localStorage.setItem('photography-theme', dark ? 'dark' : 'light')
}

// 加载主题偏好
const loadThemePreference = () => {
  const saved = localStorage.getItem('photography-theme')
  
  if (saved) {
    isDark.value = saved === 'dark'
  } else {
    // 检测系统主题偏好
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
    isDark.value = prefersDark
  }
  
  applyTheme(isDark.value)
}

// 监听系统主题变化
const watchSystemTheme = () => {
  const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
  
  mediaQuery.addEventListener('change', (e) => {
    // 只有在没有手动设置主题时才跟随系统
    const saved = localStorage.getItem('photography-theme')
    if (!saved) {
      isDark.value = e.matches
      applyTheme(isDark.value)
    }
  })
}

// 生命周期
onMounted(() => {
  loadThemePreference()
  watchSystemTheme()
})

// 暴露方法
defineExpose({
  isDark,
  toggleTheme,
  applyTheme
})
</script>

<style lang="scss" scoped>
.theme-toggle {
  &__button {
    transition: var(--transition-all);
    
    &:hover {
      transform: translateY(-2px) scale(1.05);
    }
  }
}

// 全局主题切换动画
:global(.theme-transitioning) {
  * {
    transition: background-color 0.3s ease, color 0.3s ease, border-color 0.3s ease !important;
  }
}
</style>