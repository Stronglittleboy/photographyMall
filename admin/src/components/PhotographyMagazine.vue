<template>
  <div :class="magazineClasses">
    <div class="photography-magazine__container">
      <!-- 杂志头部 -->
      <header v-if="showHeader" class="photography-magazine__header">
        <h1 class="title">{{ title }}</h1>
        <p v-if="subtitle" class="subtitle">{{ subtitle }}</p>
        <time v-if="date" class="date">{{ formatDate(date) }}</time>
      </header>
      
      <!-- 杂志内容 -->
      <div class="photography-magazine__content">
        <!-- 主要内容区域 -->
        <main class="photography-magazine__main">
          <article
            v-for="(article, index) in articles"
            :key="index"
            class="photography-magazine__article"
          >
            <!-- 文章标题 -->
            <h2 v-if="article.title" class="photography-magazine__article-title">
              {{ article.title }}
            </h2>
            
            <!-- 文章元信息 -->
            <div v-if="article.meta" class="photography-magazine__article-meta">
              <div v-if="article.meta.author" class="author">
                <img
                  v-if="article.meta.author.avatar"
                  :src="article.meta.author.avatar"
                  :alt="article.meta.author.name"
                  class="author-avatar"
                />
                <span class="author-name">{{ article.meta.author.name }}</span>
              </div>
              
              <div v-if="article.meta.date" class="date">
                <i class="el-icon-time"></i>
                <span>{{ formatDate(article.meta.date) }}</span>
              </div>
              
              <div v-if="article.meta.category" class="category">
                <i class="el-icon-collection-tag"></i>
                <span>{{ article.meta.category }}</span>
              </div>
              
              <div v-if="article.meta.readTime" class="read-time">
                <i class="el-icon-view"></i>
                <span>{{ article.meta.readTime }} 分钟阅读</span>
              </div>
            </div>
            
            <!-- 特色图片 -->
            <div v-if="article.featuredImage" class="photography-magazine__featured-image">
              <img :src="article.featuredImage.src" :alt="article.featuredImage.alt" />
              <div v-if="article.featuredImage.caption" class="caption">
                {{ article.featuredImage.caption }}
              </div>
            </div>
            
            <!-- 文章内容 -->
            <div class="photography-magazine__article-content">
              <!-- 渲染HTML内容 -->
              <div v-if="article.htmlContent" v-html="article.htmlContent"></div>
              
              <!-- 渲染段落内容 -->
              <template v-else-if="article.paragraphs">
                <p
                  v-for="(paragraph, pIndex) in article.paragraphs"
                  :key="pIndex"
                  v-html="paragraph"
                ></p>
              </template>
              
              <!-- 内联图片 -->
              <div
                v-for="(image, imgIndex) in article.inlineImages || []"
                :key="imgIndex"
                :class="[
                  'photography-magazine__inline-image',
                  { 'photography-magazine__inline-image--right': image.position === 'right' }
                ]"
              >
                <img :src="image.src" :alt="image.alt" />
                <div v-if="image.caption" class="caption">{{ image.caption }}</div>
              </div>
              
              <!-- 引用 -->
              <blockquote v-if="article.quote">
                {{ article.quote.text }}
                <cite v-if="article.quote.author">{{ article.quote.author }}</cite>
              </blockquote>
              
              <!-- 拉引号 -->
              <div v-if="article.pullquote" class="photography-magazine__pullquote">
                {{ article.pullquote }}
              </div>
              
              <!-- 图片网格 -->
              <div v-if="article.imageGrid" class="photography-magazine__image-grid">
                <div
                  v-for="(gridImage, gridIndex) in article.imageGrid"
                  :key="gridIndex"
                  class="grid-item"
                >
                  <img :src="gridImage.src" :alt="gridImage.alt" />
                  <div v-if="gridImage.caption" class="caption">{{ gridImage.caption }}</div>
                </div>
              </div>
            </div>
            
            <!-- 分隔线 -->
            <div v-if="index < articles.length - 1" class="photography-magazine__divider">
              <span class="ornament">❦</span>
            </div>
          </article>
        </main>
        
        <!-- 侧边栏 -->
        <aside v-if="sidebar" class="photography-magazine__sidebar">
          <h3 class="sidebar-title">{{ sidebar.title }}</h3>
          <div class="sidebar-content">
            <!-- 链接列表 -->
            <ul v-if="sidebar.links">
              <li v-for="(link, linkIndex) in sidebar.links" :key="linkIndex">
                <a :href="link.url" @click="handleLinkClick(link, $event)">
                  {{ link.text }}
                </a>
              </li>
            </ul>
            
            <!-- 自定义内容 -->
            <div v-if="sidebar.content" v-html="sidebar.content"></div>
            
            <!-- 侧边栏插槽 -->
            <slot name="sidebar" :sidebar="sidebar"></slot>
          </div>
        </aside>
      </div>
      
      <!-- 自定义内容插槽 -->
      <slot></slot>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

// Props定义
const props = defineProps({
  // 杂志标题
  title: {
    type: String,
    default: ''
  },
  // 副标题
  subtitle: {
    type: String,
    default: ''
  },
  // 日期
  date: {
    type: [String, Date],
    default: null
  },
  // 文章列表
  articles: {
    type: Array,
    default: () => []
  },
  // 侧边栏内容
  sidebar: {
    type: Object,
    default: null
  },
  // 布局类型
  layout: {
    type: String,
    default: 'default',
    validator: (value) => ['default', 'columns', 'with-sidebar', 'three-columns'].includes(value)
  },
  // 是否显示头部
  showHeader: {
    type: Boolean,
    default: true
  }
})

// Emits定义
const emit = defineEmits(['link-click'])

// 计算杂志样式类
const magazineClasses = computed(() => {
  const classes = ['photography-magazine']
  
  // 布局类型
  if (props.layout !== 'default') {
    classes.push(`photography-magazine--${props.layout}`)
  }
  
  return classes
})

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  
  const dateObj = typeof date === 'string' ? new Date(date) : date
  
  return dateObj.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

// 处理链接点击
const handleLinkClick = (link, event) => {
  if (link.preventDefault !== false) {
    event.preventDefault()
  }
  
  emit('link-click', { link, event })
  
  if (link.handler && typeof link.handler === 'function') {
    link.handler(link, event)
  }
}
</script>

<style lang="scss" scoped>
// 组件特定样式
.photography-magazine {
  // 确保内容正确显示
  word-wrap: break-word;
  hyphens: auto;
}

// 深度选择器用于处理v-html内容
:deep(.photography-magazine__article-content) {
  // 确保HTML内容样式正确应用
  h1, h2, h3, h4, h5, h6 {
    font-family: var(--font-family-title);
    color: var(--text-primary);
    margin: var(--spacing-lg) 0 var(--spacing-base);
  }
  
  ul, ol {
    margin: var(--spacing-base) 0;
    padding-left: var(--spacing-xl);
  }
  
  li {
    margin-bottom: var(--spacing-xs);
  }
  
  code {
    background: var(--background-color);
    padding: 2px 4px;
    border-radius: var(--border-radius-sm);
    font-family: var(--font-family-mono);
    font-size: 0.9em;
  }
  
  pre {
    background: var(--background-color);
    padding: var(--spacing-base);
    border-radius: var(--border-radius-base);
    overflow-x: auto;
    margin: var(--spacing-base) 0;
    
    code {
      background: none;
      padding: 0;
    }
  }
}
</style>