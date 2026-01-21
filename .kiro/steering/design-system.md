---
inclusion: always
---

# 蔓莎公主摄影小程序设计系统规则

## 设计系统概述

本设计系统基于原子化分层架构理念，为蔓莎公主摄影小程序项目提供统一的UI组件和设计规范。系统支持小红书小程序和管理后台两个前端应用。

## 设计令牌 (Design Tokens)

### 颜色系统
基于 `photographyMall/styles/base/design-tokens.css` 和 `photographyMall/styles/theme/variables.css`：

```css
/* 主色调 - 摄影主题 */
--primary-color: #ff6b9d;        /* 粉色主色 */
--primary-light: #ffb3d1;       /* 浅粉色 */
--primary-dark: #e91e63;        /* 深粉色 */

/* 辅助色 */
--secondary-color: #9c27b0;     /* 紫色 */
--accent-color: #ffc107;        /* 金色强调 */

/* 中性色 */
--text-primary: #212121;        /* 主文本 */
--text-secondary: #757575;      /* 次要文本 */
--text-disabled: #bdbdbd;       /* 禁用文本 */

/* 背景色 */
--bg-primary: #ffffff;          /* 主背景 */
--bg-secondary: #f5f5f5;        /* 次要背景 */
--bg-card: #ffffff;             /* 卡片背景 */
```

### 字体系统
```css
/* 字体大小 */
--font-size-xs: 12px;
--font-size-sm: 14px;
--font-size-base: 16px;
--font-size-lg: 18px;
--font-size-xl: 20px;
--font-size-2xl: 24px;
--font-size-3xl: 32px;

/* 字重 */
--font-weight-normal: 400;
--font-weight-medium: 500;
--font-weight-semibold: 600;
--font-weight-bold: 700;

/* 行高 */
--line-height-tight: 1.2;
--line-height-normal: 1.5;
--line-height-relaxed: 1.75;
```

### 间距系统
```css
/* 间距 */
--spacing-xs: 4px;
--spacing-sm: 8px;
--spacing-md: 16px;
--spacing-lg: 24px;
--spacing-xl: 32px;
--spacing-2xl: 48px;

/* 圆角 */
--border-radius-sm: 4px;
--border-radius-md: 8px;
--border-radius-lg: 12px;
--border-radius-xl: 16px;
--border-radius-full: 50%;
```

## 组件架构规范

### 原子层组件 (L5-atoms)
最小的UI单元，不可再分割：

#### 按钮组件 (PhotographyButton)
- 位置: `admin/src/components/PhotographyButton.vue`
- 样式: `photographyMall/styles/components/_buttons.scss`
- 变体: primary, secondary, outline, ghost
- 尺寸: small, medium, large
- 状态: default, hover, active, disabled, loading

#### 卡片组件 (PhotographyCard)
- 位置: `admin/src/components/PhotographyCard.vue`
- 样式: `photographyMall/styles/components/_cards.scss`
- 类型: basic, elevated, outlined
- 内容区域: header, body, footer

### 分子层组件 (L4-molecules)
由原子组件组合而成的功能单元：

#### 轮播组件 (PhotographyCarousel)
- 位置: `admin/src/components/PhotographyCarousel.vue`
- 样式: `admin/src/styles/components/_carousel.scss`
- 功能: 自动播放、手动切换、指示器
- 响应式: 支持不同屏幕尺寸

### 组织层组件 (L3-organisms)
复杂的UI区块，由分子和原子组件组成：

#### 导航组件
- 样式: `photographyMall/styles/components/_navigation.scss`
- 类型: 顶部导航、底部导航、侧边导航
- 状态: 激活、非激活、禁用

## 响应式设计规范

### 断点系统
```css
/* 小红书小程序断点 */
--breakpoint-xs: 320px;   /* 小屏手机 */
--breakpoint-sm: 375px;   /* 标准手机 */
--breakpoint-md: 414px;   /* 大屏手机 */
--breakpoint-lg: 768px;   /* 平板 */

/* 管理后台断点 */
--breakpoint-tablet: 768px;
--breakpoint-desktop: 1024px;
--breakpoint-wide: 1440px;
```

### 响应式工具类
基于 `photographyMall/styles/utilities/responsive.css`：
- `.responsive-grid` - 响应式网格布局
- `.responsive-text` - 响应式文字大小
- `.responsive-spacing` - 响应式间距

## 交互设计规范

### 触摸交互
基于 `photographyMall/styles/utilities/touch-interactions.css`：
- 最小触摸目标: 44px × 44px
- 触摸反馈: 0.1s 过渡动画
- 手势支持: 滑动、点击、长按

### 动画规范
```css
/* 过渡动画 */
--transition-fast: 0.15s ease-out;
--transition-normal: 0.3s ease-out;
--transition-slow: 0.5s ease-out;

/* 缓动函数 */
--ease-in-out: cubic-bezier(0.4, 0, 0.2, 1);
--ease-out: cubic-bezier(0, 0, 0.2, 1);
--ease-in: cubic-bezier(0.4, 0, 1, 1);
```

## 无障碍设计规范

### 对比度要求
基于 `admin/src/styles/utilities/contrast.scss`：
- 正常文本: 最小对比度 4.5:1
- 大文本: 最小对比度 3:1
- 图标和UI元素: 最小对比度 3:1

### 键盘导航
- 所有交互元素支持键盘访问
- 清晰的焦点指示器
- 逻辑的Tab顺序

## 设备兼容性

### 小红书小程序
基于 `photographyMall/styles/utilities/device-compatibility.css`：
- iOS 微信 7.0+
- Android 微信 7.0+
- 小红书 App 7.0+

### 管理后台
- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## 组件使用指南

### 引用规范
```javascript
// Vue 3 组件引用
import PhotographyButton from '@/components/PhotographyButton.vue'
import PhotographyCard from '@/components/PhotographyCard.vue'
import PhotographyCarousel from '@/components/PhotographyCarousel.vue'
```

### 样式引用
```css
/* 设计令牌 */
@import '@/styles/design-tokens.css';

/* 组件样式 */
@import '@/styles/components/_buttons.scss';
@import '@/styles/components/_cards.scss';
@import '@/styles/components/_carousel.scss';
```

## Figma 集成规范

### 组件映射
- Figma组件名称应与Vue组件名称保持一致
- 使用相同的设计令牌值
- 保持视觉和行为的1:1对应

### 代码连接
- 每个组件应连接到对应的Figma设计
- 使用项目的设计令牌替代Tailwind类
- 保持现有的路由和状态管理模式

### 设计验证
- 最终UI应与Figma截图完全匹配
- 优先使用设计系统令牌
- 最小化间距和尺寸调整

## 开发工作流

### 新组件开发
1. 在Figma中设计组件
2. 使用设计令牌创建Vue组件
3. 编写组件文档和示例
4. 添加单元测试
5. 连接Figma设计

### 组件更新
1. 更新Figma设计
2. 同步Vue组件实现
3. 更新文档和测试
4. 验证设计一致性

## 质量保证

### 代码规范
- 遵循项目的中文注释规范
- 使用TypeScript类型定义
- 遵循Vue 3 Composition API最佳实践

### 测试要求
- 组件单元测试覆盖率 > 80%
- 视觉回归测试
- 无障碍测试
- 跨浏览器兼容性测试

### 性能标准
- 组件渲染时间 < 16ms
- 包大小增量 < 10KB
- 首屏加载时间 < 3s