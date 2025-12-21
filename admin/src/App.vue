<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
// App根组件
</script>

<style lang="scss">
// 导入摄影主题样式系统
@import './styles/main.scss';

#app {
  height: 100vh;
  font-family: var(--font-family-primary);
  color: var(--text-primary);
  background-color: var(--background-color);
  transition: var(--transition-colors);
}
</style>