# 蔓莎公主摄影小程序 - 组件使用指南

## 概述

本指南提供了蔓莎公主摄影小程序UI组件的正确使用方法、代码示例和最佳实践。所有组件都遵循高端极简摄影风格设计系统，确保视觉一致性和用户体验的统一。

## 设计原则

### 高端极简摄影风格
- **色彩**: 以黑灰色系为主色调，香槟金为点缀色
- **布局**: 简洁明了，突出摄影作品
- **交互**: 优雅的过渡效果和微交互
- **响应式**: 适配各种屏幕尺寸

### 设计令牌系统
所有组件都基于统一的设计令牌系统，确保颜色、字体、间距、阴影等的一致性。

---

## 1. 标签组件 (Tag Component)

### 基本用法

标签组件用于显示分类、状态或属性信息。

```html
<!-- 基础标签 -->
<span class="tag">人像摄影</span>

<!-- 强调标签 -->
<span class="tag tag--accent">热门</span>

<!-- 金色点缀标签 -->
<span class="tag tag--gold">推荐</span>
```

### 在摄影卡片中使用

```html
<div class="photography-card">
  <div class="photography-card__tags">
    <span class="photography-card__tag">婚纱摄影</span>
    <span class="photography-card__tag photography-card__tag--accent">热门</span>
    <span class="photography-card__tag photography-card__tag--gold">推荐</span>
  </div>
</div>
```

### 最佳实践

1. **颜色使用**: 优先使用默认样式，仅在需要强调时使用 `--accent` 或 `--gold`
2. **文字长度**: 标签文字建议控制在2-6个字符
3. **数量控制**: 单个区域标签数量不超过5个
4. **语义化**: 使用有意义的标签文字，避免技术术语

### 样式变体

```css
/* 基础标签 - 适用于一般分类 */
.tag {
  background: var(--surface-light);
  color: var(--text-secondary);
  border: 1rpx solid var(--border-light);
}

/* 强调标签 - 适用于重要信息 */
.tag--accent {
  color: var(--brand-primary);
  background: linear-gradient(135deg, #F5F5F5 0%, #EEEEEE 100%);
  border-color: var(--brand-secondary);
}

/* 金色标签 - 适用于特殊推荐 */
.tag--gold {
  color: var(--accent-gold);
  background: rgba(212, 175, 55, 0.1);
  border-color: var(--accent-gold);
}
```

---

## 2. 按钮组件 (Button Component)

### 基本用法

按钮组件提供多种样式和尺寸，适用于不同的交互场景。

```html
<!-- 主要按钮 - 黑灰色系渐变 -->
<button class="btn-primary">立即预约</button>

<!-- 次要按钮 - 描边样式 -->
<button class="btn-secondary">了解更多</button>

<!-- 点缀按钮 - 香槟金渐变 -->
<button class="btn-accent">特别推荐</button>

<!-- 文字按钮 - 极简风格 -->
<button class="btn-text">查看详情</button>
```

### Vue组件用法

```vue
<template>
  <!-- 基础用法 -->
  <PhotographyButton type="primary" @click="handleBooking">
    立即预约
  </PhotographyButton>
  
  <!-- 带图标的按钮 -->
  <PhotographyButton 
    type="secondary" 
    icon-left="el-icon-camera"
    @click="viewGallery"
  >
    查看作品集
  </PhotographyButton>
  
  <!-- 加载状态 -->
  <PhotographyButton 
    type="primary" 
    :loading="isSubmitting"
    @click="submitForm"
  >
    提交预约
  </PhotographyButton>
  
  <!-- 块级按钮 -->
  <PhotographyButton 
    type="accent" 
    block
    @click="contactUs"
  >
    联系我们
  </PhotographyButton>
</template>
```

### 按钮尺寸

```html
<!-- 小尺寸按钮 -->
<button class="btn-primary btn-xs">小按钮</button>

<!-- 标准尺寸按钮 -->
<button class="btn-primary">标准按钮</button>

<!-- 大尺寸按钮 -->
<button class="btn-primary btn-lg">大按钮</button>

<!-- 特大尺寸按钮 -->
<button class="btn-primary btn-xl">特大按钮</button>
```

### 最佳实践

1. **主次分明**: 页面中主要按钮不超过2个
2. **语义化**: 按钮文字要明确表达操作意图
3. **状态反馈**: 重要操作要提供加载状态
4. **触摸友好**: 移动端按钮最小尺寸44rpx

---

## 3. 卡片组件 (Card Component)

### 基本用法

卡片组件用于展示内容块，支持多种布局和样式。

```html
<!-- 基础卡片 -->
<div class="card">
  <div class="card-body">
    <h3>卡片标题</h3>
    <p>卡片内容描述</p>
  </div>
</div>

<!-- 带头部和底部的卡片 -->
<div class="card">
  <div class="card-header">
    <h3 class="card-title">摄影服务</h3>
    <p class="card-subtitle">专业摄影团队</p>
  </div>
  <div class="card-body">
    <p>提供高品质的摄影服务</p>
  </div>
  <div class="card-footer">
    <button class="btn-primary">了解更多</button>
  </div>
</div>
```

### 摄影主题卡片

```html
<!-- 摄影作品卡片 -->
<div class="card-photography card-artwork">
  <img src="artwork.jpg" alt="摄影作品" class="card-image">
  <div class="card-content">
    <h3 class="artwork-title">浪漫婚纱照</h3>
    <p class="artwork-description">记录最美好的时刻</p>
    <div class="artwork-meta">
      <span class="artwork-date">2024-01-15</span>
      <span class="artwork-category">婚纱摄影</span>
    </div>
  </div>
</div>

<!-- 服务项目卡片 -->
<div class="card-photography card-service">
  <div class="service-icon">
    <i class="icon-camera"></i>
  </div>
  <h3 class="service-title">个人写真</h3>
  <p class="service-description">专业个人形象照拍摄</p>
  <div class="service-price">
    <span class="currency">¥</span>999
    <span class="period">/套</span>
  </div>
  <ul class="service-features">
    <li>专业摄影师</li>
    <li>精修20张</li>
    <li>服装搭配建议</li>
  </ul>
  <button class="btn-primary">立即预约</button>
</div>
```

### Vue组件用法

```vue
<template>
  <!-- 摄影作品卡片 -->
  <PhotographyCard
    type="work"
    :image="artwork.image"
    :title="artwork.title"
    :description="artwork.description"
    :tags="artwork.tags"
    :photographer="artwork.photographer"
    @click="viewArtwork"
  />
  
  <!-- 服务项目卡片 -->
  <PhotographyCard
    type="service"
    :title="service.name"
    :description="service.description"
    :price="service.price"
    :features="service.features"
    :service-icon="service.icon"
  >
    <template #footer>
      <PhotographyButton type="primary" block>
        立即预约
      </PhotographyButton>
    </template>
  </PhotographyCard>
</template>
```

### 卡片变体

```html
<!-- 紧凑卡片 -->
<div class="card card-compact">
  <div class="card-body">紧凑内容</div>
</div>

<!-- 宽松卡片 -->
<div class="card card-spacious">
  <div class="card-body">宽松内容</div>
</div>

<!-- 扁平卡片 - 无阴影 -->
<div class="card card-flat">
  <div class="card-body">扁平样式</div>
</div>

<!-- 悬浮卡片 - 强阴影 -->
<div class="card card-elevated">
  <div class="card-body">悬浮效果</div>
</div>

<!-- 最小化卡片 - 极简风格 -->
<div class="card card-minimal">
  <div class="card-body">极简样式</div>
</div>
```

### 最佳实践

1. **内容层次**: 使用标题、描述、元信息建立清晰层次
2. **图片优化**: 摄影作品图片建议使用16:9或4:3比例
3. **交互反馈**: 可点击卡片要有明确的悬停效果
4. **信息密度**: 避免在单个卡片中放置过多信息

---

## 4. 导航组件 (Navigation Component)

### 基本用法

导航组件保持与整体风格的一致性，优化导航的视觉层次。

```html
<!-- 主导航 -->
<nav class="main-navigation">
  <ul class="nav-list">
    <li class="nav-item">
      <a href="#home" class="nav-link active">首页</a>
    </li>
    <li class="nav-item">
      <a href="#gallery" class="nav-link">作品集</a>
    </li>
    <li class="nav-item">
      <a href="#services" class="nav-link">服务项目</a>
    </li>
    <li class="nav-item">
      <a href="#about" class="nav-link">关于我们</a>
    </li>
  </ul>
</nav>

<!-- 面包屑导航 -->
<nav class="breadcrumb">
  <a href="#home" class="breadcrumb-item">首页</a>
  <span class="breadcrumb-separator">/</span>
  <a href="#gallery" class="breadcrumb-item">作品集</a>
  <span class="breadcrumb-separator">/</span>
  <span class="breadcrumb-item active">婚纱摄影</span>
</nav>
```

### 最佳实践

1. **层次清晰**: 使用不同的字体权重和颜色区分导航层级
2. **状态明确**: 当前页面导航项要有明确的激活状态
3. **响应式**: 移动端考虑使用汉堡菜单或底部导航
4. **可访问性**: 提供键盘导航支持

---

## 5. 轮播图组件 (Carousel Component)

### 基本用法

轮播图组件调整指示器颜色为协调色系，优化轮播图的视觉效果。

```html
<!-- 基础轮播图 -->
<div class="carousel">
  <div class="carousel-container">
    <div class="carousel-item active">
      <img src="slide1.jpg" alt="摄影作品1">
    </div>
    <div class="carousel-item">
      <img src="slide2.jpg" alt="摄影作品2">
    </div>
    <div class="carousel-item">
      <img src="slide3.jpg" alt="摄影作品3">
    </div>
  </div>
  
  <!-- 指示器 - 使用协调色系 -->
  <div class="carousel-indicators">
    <button class="indicator active"></button>
    <button class="indicator"></button>
    <button class="indicator"></button>
  </div>
  
  <!-- 导航按钮 -->
  <button class="carousel-prev">‹</button>
  <button class="carousel-next">›</button>
</div>
```

### Vue组件用法

```vue
<template>
  <PhotographyCarousel
    :images="galleryImages"
    :autoplay="true"
    :interval="5000"
    show-indicators
    show-arrows
  >
    <template #slide="{ image, index }">
      <div class="slide-content">
        <img :src="image.url" :alt="image.title">
        <div class="slide-overlay">
          <h3>{{ image.title }}</h3>
          <p>{{ image.description }}</p>
        </div>
      </div>
    </template>
  </PhotographyCarousel>
</template>
```

### 最佳实践

1. **图片质量**: 使用高质量的摄影作品图片
2. **加载优化**: 实现图片懒加载和预加载
3. **触摸支持**: 移动端支持滑动手势
4. **自动播放**: 提供暂停/播放控制

---

## 6. 公告组件 (Notice Component)

### 基本用法

公告组件采用与品牌调性匹配的配色方案，保持信息的清晰传达。

```html
<!-- 基础公告 -->
<div class="notice">
  <div class="notice-icon">
    <i class="icon-info"></i>
  </div>
  <div class="notice-content">
    <h4 class="notice-title">重要通知</h4>
    <p class="notice-message">春节期间营业时间调整通知</p>
  </div>
  <button class="notice-close">×</button>
</div>

<!-- 不同类型的公告 -->
<div class="notice notice--info">
  <div class="notice-content">
    <p>新增摄影套餐，欢迎咨询</p>
  </div>
</div>

<div class="notice notice--warning">
  <div class="notice-content">
    <p>预约已满，请选择其他时间</p>
  </div>
</div>

<div class="notice notice--success">
  <div class="notice-content">
    <p>预约成功，我们将尽快联系您</p>
  </div>
</div>
```

### 最佳实践

1. **信息层次**: 重要信息使用标题+内容的结构
2. **颜色语义**: 不同类型使用对应的语义化颜色
3. **关闭功能**: 提供关闭按钮，避免干扰用户
4. **动画效果**: 使用淡入淡出等优雅的动画

---

## 7. 表单组件 (Form Component)

### 基本用法

表单组件遵循高端极简风格，提供清晰的输入体验。

```html
<!-- 预约表单 -->
<form class="photography-form">
  <div class="form-group">
    <label class="form-label">姓名</label>
    <input type="text" class="form-input" placeholder="请输入您的姓名">
  </div>
  
  <div class="form-group">
    <label class="form-label">联系电话</label>
    <input type="tel" class="form-input" placeholder="请输入手机号码">
  </div>
  
  <div class="form-group">
    <label class="form-label">拍摄类型</label>
    <select class="form-select">
      <option value="">请选择拍摄类型</option>
      <option value="portrait">个人写真</option>
      <option value="wedding">婚纱摄影</option>
      <option value="family">全家福</option>
    </select>
  </div>
  
  <div class="form-group">
    <label class="form-label">预约时间</label>
    <input type="date" class="form-input">
  </div>
  
  <div class="form-group">
    <label class="form-label">特殊要求</label>
    <textarea class="form-textarea" placeholder="请描述您的特殊要求"></textarea>
  </div>
  
  <div class="form-actions">
    <button type="submit" class="btn-primary">提交预约</button>
    <button type="reset" class="btn-secondary">重置</button>
  </div>
</form>
```

### 最佳实践

1. **标签清晰**: 每个输入框都要有明确的标签
2. **验证反馈**: 提供实时的输入验证和错误提示
3. **占位符**: 使用有意义的占位符文字
4. **提交状态**: 提交时显示加载状态

---

## 8. 响应式设计

### 断点系统

```scss
// 响应式断点
$breakpoints: (
  xs: 320px,   // 小屏手机
  sm: 576px,   // 大屏手机
  md: 768px,   // 平板
  lg: 992px,   // 小屏电脑
  xl: 1200px   // 大屏电脑
);
```

### 响应式用法

```scss
// 移动端优先
.component {
  // 基础样式（移动端）
  padding: var(--spacing-base);
  
  // 平板及以上
  @media (min-width: 768px) {
    padding: var(--spacing-lg);
  }
  
  // 桌面端
  @media (min-width: 992px) {
    padding: var(--spacing-xl);
  }
}
```

---

## 9. 可访问性指南

### 颜色对比度

确保文字与背景的对比度符合WCAG标准：
- 正常文字：至少4.5:1
- 大文字：至少3:1

### 键盘导航

```html
<!-- 提供键盘导航支持 -->
<button tabindex="0" aria-label="查看摄影作品">
  <img src="artwork.jpg" alt="婚纱摄影作品">
</button>
```

### 屏幕阅读器

```html
<!-- 为屏幕阅读器提供描述 -->
<div role="img" aria-label="摄影师正在为新人拍摄婚纱照">
  <img src="wedding-photo.jpg" alt="">
</div>
```

---

## 10. 性能优化

### 图片优化

1. **格式选择**: 优先使用WebP格式，降级到JPEG
2. **尺寸适配**: 提供多种尺寸的图片
3. **懒加载**: 实现图片懒加载
4. **压缩**: 适当压缩图片文件大小

### CSS优化

1. **关键CSS**: 内联关键路径CSS
2. **压缩**: 生产环境压缩CSS文件
3. **缓存**: 设置合适的缓存策略

---

## 总结

本指南涵盖了蔓莎公主摄影小程序的主要UI组件使用方法。遵循这些指南可以确保：

1. **视觉一致性**: 所有组件都遵循统一的设计系统
2. **用户体验**: 提供优雅、直观的交互体验
3. **可维护性**: 代码结构清晰，易于维护和扩展
4. **性能优化**: 确保良好的加载性能和用户体验

在使用组件时，请始终参考设计令牌系统，确保颜色、字体、间距等的一致性。如有疑问，请参考设计文档或联系开发团队。