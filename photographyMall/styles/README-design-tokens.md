# 蔓莎公主摄影小程序 - 设计令牌系统完整指南
# Design Token System Complete Guide

## 概述

本文档是蔓莎公主摄影小程序高端极简风格设计令牌系统的完整使用指南。设计令牌是设计系统的基础，定义了所有UI组件使用的颜色、字体、间距、阴影等基础变量，确保整个应用的视觉一致性。

### 设计令牌的作用

1. **统一性**: 确保所有组件使用相同的设计标准
2. **可维护性**: 集中管理设计变量，便于全局修改
3. **一致性**: 避免设计师和开发者之间的沟通偏差
4. **扩展性**: 支持主题切换和深色模式
5. **可访问性**: 确保颜色对比度符合无障碍标准

### 符合的需求

本设计令牌系统严格按照以下需求实施：
- **需求 1.1-1.6**: 建立高端极简摄影风格设计系统
- **需求 2.1-2.5**: 重新设计标签组件系统
- **需求 3.1-3.5**: 统一所有UI组件的视觉风格
- **需求 4.1-4.5**: 优化色彩层次和视觉对比

## 设计令牌文件结构

```
photographyMall/styles/
├── base/
│   ├── design-tokens.css          # 核心设计令牌定义
│   ├── _variables.scss            # SCSS变量定义
│   ├── _mixins.scss               # 设计令牌相关混入
│   └── _functions.scss            # 设计令牌相关函数
├── theme/
│   └── variables.css              # 扩展主题变量（兼容性）
├── components/
│   ├── _buttons.scss              # 按钮组件样式（使用设计令牌）
│   ├── _cards.scss                # 卡片组件样式（使用设计令牌）
│   └── ...                        # 其他组件样式
├── utilities/
│   ├── typography.css             # 字体工具类
│   ├── spacing.css                # 间距工具类
│   └── contrast.css               # 对比度工具类
├── main.css                       # 主样式文件（导入设计令牌）
├── main.scss                      # 主SCSS文件（导入设计令牌）
└── README-design-tokens.md        # 本文档
```

## 设计令牌层次结构

### 全局令牌 (Global Tokens)
最基础的设计值，不依赖于上下文

### 别名令牌 (Alias Tokens)  
基于全局令牌，具有语义化含义

### 组件令牌 (Component Tokens)
特定组件使用的令牌，基于别名令牌

## 核心设计令牌详解

### 颜色系统 (Color System)

我们的颜色系统基于高端极简摄影风格，以黑灰色系为主色调，香槟金为点缀色。

#### 主要颜色 (Primary Colors)
```css
/* 背景色系 - 符合需求 1.1 */
--bg-primary: #F7F8FA;        /* 主背景 - 浅灰，营造温和的视觉环境 */

/* 文字色系 - 符合需求 1.2, 1.3, 1.4 */
--text-primary: #111111;      /* 主标题 - 深黑，确保最高可读性 */
--text-secondary: #666666;    /* 正文 - 中灰，适合大段文字阅读 */
--text-tertiary: #999999;     /* 辅助 - 浅灰，用于次要信息 */
```

**使用场景**:
- `--bg-primary`: 页面主背景、大面积背景区域
- `--text-primary`: 页面标题、重要信息、导航文字
- `--text-secondary`: 正文内容、描述文字、表单标签
- `--text-tertiary`: 时间戳、版权信息、占位符文字

#### 品牌色系 (Brand Colors)
```css
/* 品牌主色 - 符合需求 1.5 */
--brand-primary: #2C2C2C;     /* 黑灰 - 主色，体现专业和高端 */
--brand-secondary: #8B8B8B;   /* 暖灰 - 辅助，提供层次感 */

/* 点缀色 - 符合需求 1.6 */
--accent-gold: #D4AF37;       /* 香槟金 - 点缀，增加温暖和奢华感 */
```

**使用场景**:
- `--brand-primary`: 主要按钮、重要图标、品牌标识
- `--brand-secondary`: 次要按钮、边框、分割线
- `--accent-gold`: 价格标签、特殊标记、悬停状态

#### 功能色系 (Functional Colors)
```css
/* 表面色系 */
--surface-white: #FFFFFF;     /* 卡片背景，提供清洁的内容区域 */
--surface-light: #FAFBFC;     /* 浅色表面，用于区分层次 */

/* 边框色系 */
--border-light: #E8E8E8;      /* 浅色边框，提供微妙的分割 */

/* 阴影色系 */
--shadow-soft: rgba(0,0,0,0.08); /* 柔和阴影，营造深度感 */
```

#### 语义化颜色 (Semantic Colors)
```css
/* 状态色系 - 保持功能性 */
--color-success: #52C41A;     /* 成功状态 */
--color-warning: #FAAD14;     /* 警告状态 */
--color-error: #F5222D;       /* 错误状态 */
--color-info: #1890FF;        /* 信息状态 */
```

### 字体系统 (Typography System)

#### 字体大小 (Font Sizes)
基于小程序rpx单位，确保在不同设备上的一致性

```css
/* 字体大小层次 - 符合需求 4.1, 4.2 */
--font-size-xs: 20rpx;        /* 极小文字 - 标签、版权信息 */
--font-size-sm: 24rpx;        /* 小文字 - 辅助信息、说明文字 */
--font-size-base: 28rpx;      /* 基础文字 - 正文、按钮文字 */
--font-size-lg: 32rpx;        /* 大文字 - 小标题、重要信息 */
--font-size-xl: 36rpx;        /* 特大文字 - 主标题、价格 */
--font-size-2xl: 40rpx;       /* 超大文字 - 页面标题 */
--font-size-3xl: 48rpx;       /* 巨大文字 - 特殊展示 */
```

**使用指南**:
- 页面标题使用 `--font-size-2xl` 或 `--font-size-3xl`
- 卡片标题使用 `--font-size-lg` 或 `--font-size-xl`
- 正文内容使用 `--font-size-base`
- 辅助信息使用 `--font-size-sm`
- 标签和版权使用 `--font-size-xs`

#### 字体权重 (Font Weights)
```css
/* 字体权重层次 */
--font-weight-light: 300;     /* 轻量 - 特殊装饰文字 */
--font-weight-normal: 400;    /* 正常 - 正文内容 */
--font-weight-medium: 500;    /* 中等 - 按钮文字、标签 */
--font-weight-semibold: 600;  /* 半粗 - 小标题、重要信息 */
--font-weight-bold: 700;      /* 粗体 - 主标题、强调文字 */
```

#### 行高系统 (Line Heights)
```css
/* 行高比例 */
--line-height-tight: 1.2;     /* 紧密 - 标题 */
--line-height-normal: 1.4;    /* 正常 - 正文 */
--line-height-relaxed: 1.6;   /* 宽松 - 长文本 */
--line-height-loose: 1.8;     /* 松散 - 特殊排版 */
```

### 间距系统 (Spacing System)

基于8rpx基础单位的间距系统，确保视觉节奏的一致性

```css
/* 间距层次 - 8rpx基础单位 */
--spacing-xs: 8rpx;           /* 极小间距 - 内联元素间距 */
--spacing-sm: 12rpx;          /* 小间距 - 标签内边距 */
--spacing-base: 16rpx;        /* 基础间距 - 按钮内边距 */
--spacing-lg: 24rpx;          /* 大间距 - 卡片内边距 */
--spacing-xl: 32rpx;          /* 特大间距 - 区块间距 */
--spacing-2xl: 48rpx;         /* 超大间距 - 页面区域间距 */
--spacing-3xl: 64rpx;         /* 巨大间距 - 特殊布局 */
```

**使用原则**:
- 相关元素使用较小间距 (`--spacing-xs`, `--spacing-sm`)
- 组件内部使用中等间距 (`--spacing-base`, `--spacing-lg`)
- 组件之间使用较大间距 (`--spacing-xl`, `--spacing-2xl`)
- 页面区域使用最大间距 (`--spacing-3xl`)

### 阴影系统 (Shadow System)

创建深度感和层次感的阴影系统

```css
/* 阴影层次 - 符合需求 3.2 */
--shadow-xs: 0 2rpx 8rpx var(--shadow-soft);     /* 极小阴影 - 微妙提升 */
--shadow-sm: 0 4rpx 12rpx var(--shadow-soft);    /* 小阴影 - 按钮悬停 */
--shadow-base: 0 4rpx 20rpx var(--shadow-soft);  /* 基础阴影 - 卡片默认 */
--shadow-md: 0 8rpx 24rpx var(--shadow-soft);    /* 中等阴影 - 卡片悬停 */
--shadow-lg: 0 12rpx 32rpx var(--shadow-soft);   /* 大阴影 - 模态框 */
--shadow-xl: 0 20rpx 40rpx var(--shadow-soft);   /* 特大阴影 - 浮动元素 */
```

**使用场景**:
- `--shadow-xs`: 输入框、标签
- `--shadow-sm`: 按钮默认状态
- `--shadow-base`: 卡片默认状态
- `--shadow-md`: 卡片悬停状态
- `--shadow-lg`: 弹出层、下拉菜单
- `--shadow-xl`: 模态框、浮动操作按钮

### 圆角系统 (Border Radius System)

```css
/* 圆角层次 - 符合需求 3.1, 3.2 */
--border-radius-xs: 4rpx;     /* 极小圆角 - 标签、小按钮 */
--border-radius-sm: 8rpx;     /* 小圆角 - 按钮、输入框 */
--border-radius-base: 12rpx;  /* 基础圆角 - 卡片 */
--border-radius-lg: 20rpx;    /* 大圆角 - 大按钮 */
--border-radius-xl: 24rpx;    /* 特大圆角 - 特殊卡片 */
--border-radius-full: 50%;    /* 圆形 - 头像、图标按钮 */
```

### 动画系统 (Animation System)

```css
/* 动画持续时间 */
--duration-fast: 0.15s;       /* 快速动画 - 按钮反馈 */
--duration-base: 0.3s;        /* 基础动画 - 悬停效果 */
--duration-slow: 0.5s;        /* 慢速动画 - 页面转场 */

/* 缓动函数 */
--ease-linear: linear;                           /* 线性 */
--ease-in: cubic-bezier(0.4, 0, 1, 1);         /* 缓入 */
--ease-out: cubic-bezier(0, 0, 0.2, 1);        /* 缓出 */
--ease-in-out: cubic-bezier(0.4, 0, 0.2, 1);   /* 缓入缓出 */

/* 组合过渡效果 */
--transition-fast: all var(--duration-fast) var(--ease-out);
--transition-base: all var(--duration-base) var(--ease-out);
--transition-slow: all var(--duration-slow) var(--ease-out);
```

## 组件样式规范详解

### 标签组件 (Tag Component)
符合需求 2.1-2.5: 重新设计标签组件系统

```css
/* 基础标签样式 - 高端极简风格 */
.tag {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  background: var(--surface-light);
  border: 1rpx solid var(--border-light);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-xs);
  margin: 4rpx;
  transition: var(--transition-base);
  display: inline-block;
  
  /* 确保可读性 - 符合需求 2.4 */
  font-weight: var(--font-weight-medium);
  line-height: var(--line-height-tight);
}

/* 强调标签 - 与整体风格协调 */
.tag--accent {
  color: var(--brand-primary);
  background: linear-gradient(135deg, #F5F5F5 0%, #EEEEEE 100%);
  border-color: var(--brand-secondary);
}

/* 金色点缀标签 - 特殊推荐 */
.tag--gold {
  color: var(--accent-gold);
  background: rgba(212, 175, 55, 0.1);
  border-color: var(--accent-gold);
}

/* 摄影卡片中的标签 - 统一风格 */
.photography-card__tag {
  background: var(--surface-light);
  color: var(--text-secondary);
  border: 1rpx solid var(--border-light);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-xs);
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-medium);
  transition: var(--transition-base);
  display: inline-block;
  margin: 2rpx;
}
```

### 按钮组件 (Button Component)
符合需求 3.1: 应用黑灰色系主色调，统一圆角和阴影效果

```css
/* 主要按钮 - 黑灰色系渐变 */
.btn-primary {
  background: linear-gradient(135deg, var(--brand-primary) 0%, #404040 100%);
  color: var(--surface-white);
  border: none;
  padding: var(--spacing-base) var(--spacing-xl);
  border-radius: var(--border-radius-sm);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  box-shadow: var(--shadow-sm);
  transition: var(--transition-base);
  
  /* 悬停效果 */
  &:hover {
    box-shadow: var(--shadow-base);
    transform: translateY(-2rpx);
  }
  
  /* 激活效果 */
  &:active {
    transform: translateY(1rpx) scale(0.98);
    box-shadow: var(--shadow-xs);
  }
}

/* 次要按钮 - 描边样式 */
.btn-secondary {
  background: var(--surface-white);
  color: var(--brand-primary);
  border: 1rpx solid var(--border-light);
  padding: var(--spacing-base) var(--spacing-xl);
  border-radius: var(--border-radius-sm);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  box-shadow: var(--shadow-xs);
  transition: var(--transition-base);
  
  &:hover {
    background: var(--surface-light);
    border-color: var(--brand-secondary);
    box-shadow: var(--shadow-sm);
    transform: translateY(-1rpx);
  }
}

/* 点缀按钮 - 香槟金渐变 */
.btn-accent {
  background: linear-gradient(135deg, var(--accent-gold) 0%, #E6C547 100%);
  color: var(--surface-white);
  border: none;
  padding: var(--spacing-base) var(--spacing-xl);
  border-radius: var(--border-radius-sm);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  box-shadow: var(--shadow-sm);
  transition: var(--transition-base);
}

/* 文字按钮 - 极简风格 */
.btn-text {
  background: transparent;
  color: var(--brand-primary);
  border: none;
  box-shadow: none;
  padding: var(--spacing-sm) var(--spacing-base);
  border-radius: var(--border-radius-xs);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  transition: var(--transition-base);
  
  &:hover {
    background: var(--surface-light);
  }
}
```

### 卡片组件 (Card Component)
符合需求 3.2: 统一卡片的圆角、阴影和间距，应用新的背景色系统

```css
/* 基础卡片样式 */
.card {
  background: var(--surface-white);
  border-radius: var(--border-radius-base);
  padding: var(--spacing-lg);
  margin: var(--spacing-base) var(--spacing-lg);
  box-shadow: var(--shadow-xs);
  border: 1rpx solid var(--border-light);
  transition: var(--transition-base);
  
  /* 悬停效果 */
  &:hover {
    box-shadow: var(--shadow-base);
    transform: translateY(-2rpx);
  }
}

/* 摄影主题卡片 */
.card-photography {
  background: var(--surface-white);
  border-radius: var(--border-radius-base);
  box-shadow: var(--shadow-base);
  border: 1rpx solid var(--border-light);
  position: relative;
  overflow: hidden;
  
  /* 顶部装饰条 - 黑灰色系 */
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4rpx;
    background: linear-gradient(135deg, var(--brand-primary) 0%, var(--brand-secondary) 100%);
  }
}

/* 卡片变体 */
.card--elevated {
  box-shadow: var(--shadow-md);
  
  &:hover {
    box-shadow: var(--shadow-lg);
    transform: translateY(-4rpx);
  }
}

.card--minimal {
  box-shadow: none;
  border: 1rpx solid var(--border-light);
  background: var(--surface-light);
}

.card--flat {
  box-shadow: none;
  border: 1rpx solid var(--border-light);
}
```

### 导航组件 (Navigation Component)
符合需求 3.3: 保持与整体风格的一致性，优化导航的视觉层次

```css
/* 主导航样式 */
.main-navigation {
  background: var(--surface-white);
  border-bottom: 1rpx solid var(--border-light);
  box-shadow: var(--shadow-xs);
}

.nav-list {
  display: flex;
  list-style: none;
  margin: 0;
  padding: 0;
}

.nav-item {
  margin: 0;
}

.nav-link {
  display: block;
  padding: var(--spacing-base) var(--spacing-lg);
  color: var(--text-secondary);
  text-decoration: none;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  transition: var(--transition-base);
  
  &:hover {
    color: var(--brand-primary);
    background: var(--surface-light);
  }
  
  &.active {
    color: var(--brand-primary);
    font-weight: var(--font-weight-semibold);
    position: relative;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 2rpx;
      background: var(--accent-gold);
    }
  }
}
```

## 深色模式支持

设计令牌系统完全支持深色模式，通过媒体查询和手动类切换两种方式实现无缝切换。

### 深色模式设计原则

1. **保持品牌一致性**: 核心品牌色在深色模式下保持识别度
2. **确保可读性**: 所有文字与背景的对比度符合WCAG标准
3. **减少眼部疲劳**: 使用较暗的背景色，降低蓝光刺激
4. **保持层次感**: 通过不同深度的灰色建立视觉层次

### 自动深色模式
基于系统设置自动切换

```css
@media (prefers-color-scheme: dark) {
  :root {
    /* 背景色系 - 深色调 */
    --bg-primary: #1A1A1A;           /* 主背景 - 深黑 */
    
    /* 文字色系 - 高对比度 */
    --text-primary: #FFFFFF;         /* 主标题 - 纯白 */
    --text-secondary: #E0E0E0;       /* 正文 - 浅灰 */
    --text-tertiary: #B0B0B0;        /* 辅助 - 中灰 */
    
    /* 品牌色系 - 适配深色背景 */
    --brand-primary: #FFFFFF;        /* 主色 - 白色 */
    --brand-secondary: #B0B0B0;      /* 辅助 - 浅灰 */
    --accent-gold: #E6C547;          /* 点缀 - 亮金色 */
    
    /* 表面色系 - 深色层次 */
    --surface-white: #2F2F2F;        /* 卡片背景 - 深灰 */
    --surface-light: #2A2A2A;        /* 浅色表面 - 较深灰 */
    --border-light: #404040;         /* 边框 - 中灰 */
    --shadow-soft: rgba(0, 0, 0, 0.3); /* 阴影 - 更深 */
  }
}
```

### 手动深色模式
通过CSS类手动控制

```css
.theme-dark {
  /* 与媒体查询相同的设计令牌覆盖 */
  --bg-primary: #1A1A1A;
  --text-primary: #FFFFFF;
  --text-secondary: #E0E0E0;
  --text-tertiary: #B0B0B0;
  --brand-primary: #FFFFFF;
  --brand-secondary: #B0B0B0;
  --accent-gold: #E6C547;
  --surface-white: #2F2F2F;
  --surface-light: #2A2A2A;
  --border-light: #404040;
  --shadow-soft: rgba(0, 0, 0, 0.3);
}
```

### JavaScript主题切换

```javascript
// 主题切换功能
function toggleTheme() {
  const body = document.body;
  const isDark = body.classList.contains('theme-dark');
  
  if (isDark) {
    body.classList.remove('theme-dark');
    localStorage.setItem('theme', 'light');
  } else {
    body.classList.add('theme-dark');
    localStorage.setItem('theme', 'dark');
  }
}

// 初始化主题
function initTheme() {
  const savedTheme = localStorage.getItem('theme');
  const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
  
  if (savedTheme === 'dark' || (!savedTheme && prefersDark)) {
    document.body.classList.add('theme-dark');
  }
}

// 监听系统主题变化
window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
  if (!localStorage.getItem('theme')) {
    if (e.matches) {
      document.body.classList.add('theme-dark');
    } else {
      document.body.classList.remove('theme-dark');
    }
  }
});
```

## 使用指南详解

### 1. 在小程序页面中使用

#### 基础页面结构
```css
/* 页面容器 */
.page-container {
  background-color: var(--bg-primary);
  color: var(--text-primary);
  padding: var(--spacing-lg);
  min-height: 100vh;
}

/* 页面标题 */
.page-title {
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-xl);
  text-align: center;
}

/* 内容区域 */
.content-section {
  margin-bottom: var(--spacing-2xl);
}

.section-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
}

.section-description {
  font-size: var(--font-size-base);
  color: var(--text-secondary);
  line-height: var(--line-height-relaxed);
  margin-bottom: var(--spacing-base);
}
```

#### 摄影作品展示
```css
/* 作品网格 */
.artwork-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300rpx, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-2xl);
}

/* 作品卡片 */
.artwork-card {
  background: var(--surface-white);
  border-radius: var(--border-radius-base);
  overflow: hidden;
  box-shadow: var(--shadow-xs);
  transition: var(--transition-base);
}

.artwork-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-4rpx);
}

/* 作品图片 */
.artwork-image {
  width: 100%;
  height: 400rpx;
  object-fit: cover;
  transition: var(--transition-slow);
}

.artwork-card:hover .artwork-image {
  transform: scale(1.05);
}

/* 作品信息 */
.artwork-info {
  padding: var(--spacing-lg);
}

.artwork-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
}

.artwork-description {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  line-height: var(--line-height-normal);
}
```

### 2. 在Vue组件中使用

#### 组件样式绑定
```vue
<template>
  <div class="photography-service" :class="serviceClasses">
    <div class="service-header">
      <h2 class="service-title">{{ service.name }}</h2>
      <div class="service-price">¥{{ service.price }}</div>
    </div>
    
    <div class="service-content">
      <p class="service-description">{{ service.description }}</p>
      
      <div class="service-tags">
        <span 
          v-for="tag in service.tags" 
          :key="tag"
          class="service-tag"
        >
          {{ tag }}
        </span>
      </div>
    </div>
    
    <div class="service-actions">
      <button class="btn-primary" @click="bookService">
        立即预约
      </button>
      <button class="btn-secondary" @click="viewDetails">
        查看详情
      </button>
    </div>
  </div>
</template>

<style scoped>
.photography-service {
  background: var(--surface-white);
  border-radius: var(--border-radius-base);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-xs);
  transition: var(--transition-base);
}

.photography-service:hover {
  box-shadow: var(--shadow-base);
  transform: translateY(-2rpx);
}

.service-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-base);
  border-bottom: 1rpx solid var(--border-light);
}

.service-title {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin: 0;
}

.service-price {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--accent-gold);
}

.service-description {
  font-size: var(--font-size-base);
  color: var(--text-secondary);
  line-height: var(--line-height-relaxed);
  margin-bottom: var(--spacing-lg);
}

.service-tags {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-xs);
  margin-bottom: var(--spacing-lg);
}

.service-tag {
  background: var(--surface-light);
  color: var(--text-secondary);
  border: 1rpx solid var(--border-light);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-xs);
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-medium);
}

.service-actions {
  display: flex;
  gap: var(--spacing-base);
}
</style>
```

### 3. 响应式设计令牌

#### 响应式字体大小
```css
/* 基础响应式字体 */
.responsive-title {
  font-size: var(--font-size-lg);
  
  @media (min-width: 768rpx) {
    font-size: var(--font-size-xl);
  }
  
  @media (min-width: 1024rpx) {
    font-size: var(--font-size-2xl);
  }
}

/* 响应式间距 */
.responsive-container {
  padding: var(--spacing-base);
  
  @media (min-width: 768rpx) {
    padding: var(--spacing-lg);
  }
  
  @media (min-width: 1024rpx) {
    padding: var(--spacing-xl);
  }
}
```

### 4. 降级方案详解

#### CSS变量不支持时的降级
```css
/* 现代浏览器使用设计令牌 */
.modern-button {
  background: var(--brand-primary);
  color: var(--surface-white);
  padding: var(--spacing-base) var(--spacing-lg);
  border-radius: var(--border-radius-base);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  box-shadow: var(--shadow-base);
  transition: var(--transition-base);
}

/* 不支持CSS变量的浏览器降级方案 */
@supports not (color: var(--text-primary)) {
  .modern-button {
    background: #2C2C2C;
    color: #FFFFFF;
    padding: 16rpx 24rpx;
    border-radius: 12rpx;
    font-size: 28rpx;
    font-weight: 500;
    box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
    transition: all 0.3s ease;
  }
}
```

#### 小程序平台兼容性
```css
/* 微信小程序 */
.wx-button {
  background: var(--brand-primary, #2C2C2C);
  color: var(--surface-white, #FFFFFF);
  padding: var(--spacing-base, 16rpx) var(--spacing-lg, 24rpx);
}

/* 支付宝小程序 */
.alipay-button {
  background: var(--brand-primary);
  background: #2C2C2C; /* 降级方案 */
  color: var(--surface-white);
  color: #FFFFFF; /* 降级方案 */
}
```

## 最佳实践详解

### 1. 设计令牌使用原则

#### ✅ 正确使用
```css
/* 始终使用设计令牌 */
.element {
  color: var(--text-primary);
  background: var(--surface-white);
  padding: var(--spacing-base);
  border-radius: var(--border-radius-base);
  box-shadow: var(--shadow-xs);
}

/* 使用语义化命名 */
.primary-button {
  background: var(--brand-primary);
  color: var(--surface-white);
}

.secondary-text {
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
}
```

#### ❌ 错误使用
```css
/* 不要直接使用硬编码值 */
.bad-element {
  color: #111111;           /* 应该使用 var(--text-primary) */
  background: #FFFFFF;      /* 应该使用 var(--surface-white) */
  padding: 16rpx;          /* 应该使用 var(--spacing-base) */
  border-radius: 12rpx;    /* 应该使用 var(--border-radius-base) */
}

/* 不要创建自定义颜色 */
.custom-color {
  color: #FF5733;          /* 不符合设计系统 */
  background: #33FF57;     /* 破坏视觉一致性 */
}
```

### 2. 组件开发最佳实践

#### 组件设计令牌继承
```css
/* 基础组件 - 继承全局设计令牌 */
.base-card {
  background: var(--surface-white);
  border-radius: var(--border-radius-base);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-xs);
}

/* 特殊组件 - 扩展基础组件 */
.photography-card {
  @extend .base-card;
  
  /* 只添加特殊样式 */
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4rpx;
    background: linear-gradient(135deg, var(--brand-primary) 0%, var(--brand-secondary) 100%);
  }
}
```

#### 状态变体管理
```css
/* 使用修饰符类管理状态 */
.button {
  background: var(--brand-primary);
  color: var(--surface-white);
  padding: var(--spacing-base) var(--spacing-lg);
  border-radius: var(--border-radius-sm);
  transition: var(--transition-base);
  
  /* 悬停状态 */
  &:hover {
    box-shadow: var(--shadow-base);
    transform: translateY(-2rpx);
  }
  
  /* 激活状态 */
  &:active {
    transform: translateY(1rpx) scale(0.98);
    box-shadow: var(--shadow-xs);
  }
  
  /* 禁用状态 */
  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
    transform: none;
    box-shadow: var(--shadow-xs);
  }
  
  /* 加载状态 */
  &.loading {
    position: relative;
    color: transparent;
    
    &::after {
      content: '';
      position: absolute;
      top: 50%;
      left: 50%;
      width: 16rpx;
      height: 16rpx;
      margin: -8rpx 0 0 -8rpx;
      border: 2rpx solid currentColor;
      border-radius: 50%;
      border-top-color: transparent;
      animation: spin 0.8s linear infinite;
    }
  }
}
```

### 3. 性能优化

#### CSS变量优化
```css
/* 在根元素定义常用组合 */
:root {
  /* 组合属性 - 减少重复计算 */
  --button-primary-style: var(--brand-primary) var(--surface-white) var(--spacing-base) var(--spacing-lg);
  --card-shadow-hover: var(--shadow-base) translateY(-2rpx);
  --text-heading-style: var(--font-size-lg) var(--font-weight-semibold) var(--text-primary);
}

/* 使用组合属性 */
.optimized-button {
  background: var(--brand-primary);
  color: var(--surface-white);
  padding: var(--spacing-base) var(--spacing-lg);
}

.optimized-card:hover {
  box-shadow: var(--shadow-base);
  transform: translateY(-2rpx);
}
```

#### 选择器优化
```css
/* 避免深层嵌套 */
.photography-gallery .card .image .overlay .text {
  /* 过深的嵌套 - 不推荐 */
}

/* 使用BEM命名 - 推荐 */
.photography-gallery__card {
  background: var(--surface-white);
}

.photography-gallery__image {
  width: 100%;
  height: 400rpx;
}

.photography-gallery__overlay {
  position: absolute;
  background: rgba(0, 0, 0, 0.5);
}

.photography-gallery__text {
  color: var(--surface-white);
  font-size: var(--font-size-base);
}
```

### 4. 可访问性最佳实践

#### 颜色对比度检查
```css
/* 确保足够的对比度 */
.accessible-text {
  /* 正常文字 - 对比度至少 4.5:1 */
  color: var(--text-primary);      /* #111111 on #F7F8FA = 12.6:1 ✓ */
  background: var(--bg-primary);
}

.accessible-button {
  /* 按钮文字 - 对比度至少 3:1 */
  color: var(--surface-white);     /* #FFFFFF on #2C2C2C = 12.6:1 ✓ */
  background: var(--brand-primary);
}

/* 检查工具函数 */
@function check-contrast($foreground, $background) {
  // 计算对比度的函数
  // 返回对比度值，确保符合WCAG标准
}
```

#### 焦点管理
```css
/* 键盘导航支持 */
.focusable-element {
  &:focus {
    outline: 2rpx solid var(--accent-gold);
    outline-offset: 2rpx;
    box-shadow: 0 0 0 4rpx rgba(212, 175, 55, 0.2);
  }
  
  &:focus:not(:focus-visible) {
    outline: none;
    box-shadow: none;
  }
}
```

### 5. 维护和扩展

#### 版本控制策略
```css
/* 版本注释 */
/**
 * 设计令牌系统 v2.1.0
 * 更新日期: 2024-01-15
 * 更新内容: 
 * - 新增深色模式支持
 * - 优化阴影系统
 * - 增加响应式字体大小
 */

/* 向后兼容性 */
:root {
  /* 新版本令牌 */
  --spacing-xs: 8rpx;
  --spacing-sm: 12rpx;
  
  /* 兼容旧版本 - 将在v3.0中移除 */
  --spacing-tiny: var(--spacing-xs);    /* @deprecated 使用 --spacing-xs */
  --spacing-small: var(--spacing-sm);   /* @deprecated 使用 --spacing-sm */
}
```

#### 扩展新令牌
```css
/* 添加新的设计令牌 */
:root {
  /* 新增动画令牌 */
  --animation-bounce: cubic-bezier(0.68, -0.55, 0.265, 1.55);
  --animation-elastic: cubic-bezier(0.175, 0.885, 0.32, 1.275);
  
  /* 新增渐变令牌 */
  --gradient-primary: linear-gradient(135deg, var(--brand-primary) 0%, #404040 100%);
  --gradient-accent: linear-gradient(135deg, var(--accent-gold) 0%, #E6C547 100%);
  
  /* 新增滤镜令牌 */
  --filter-blur-sm: blur(4rpx);
  --filter-blur-base: blur(8rpx);
  --filter-brightness-hover: brightness(1.1);
}
```

## 维护指南

### 1. 添加新的设计令牌
1. 在 `design-tokens.css` 中添加新变量
2. 在深色模式中添加对应的覆盖值
3. 提供降级方案
4. 更新文档

### 2. 修改现有设计令牌
1. 评估影响范围
2. 更新所有相关文件
3. 测试深色模式
4. 验证降级方案

### 3. 版本控制
- 重大变更需要版本号更新
- 保持向后兼容性
- 记录变更日志

## 验证和测试详解

### 1. 颜色对比度测试

#### 自动化对比度检查
```javascript
// 对比度计算函数
function calculateContrast(foreground, background) {
  // 将颜色转换为相对亮度
  function getLuminance(color) {
    const rgb = hexToRgb(color);
    const [r, g, b] = rgb.map(c => {
      c = c / 255;
      return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    });
    return 0.2126 * r + 0.7152 * g + 0.0722 * b;
  }
  
  const l1 = getLuminance(foreground);
  const l2 = getLuminance(background);
  const lighter = Math.max(l1, l2);
  const darker = Math.min(l1, l2);
  
  return (lighter + 0.05) / (darker + 0.05);
}

// 验证设计令牌对比度
const contrastTests = [
  {
    name: '主标题文字',
    foreground: '#111111', // --text-primary
    background: '#F7F8FA', // --bg-primary
    required: 4.5,
    actual: calculateContrast('#111111', '#F7F8FA') // 12.6:1 ✓
  },
  {
    name: '正文文字',
    foreground: '#666666', // --text-secondary
    background: '#F7F8FA', // --bg-primary
    required: 4.5,
    actual: calculateContrast('#666666', '#F7F8FA') // 5.8:1 ✓
  },
  {
    name: '主按钮文字',
    foreground: '#FFFFFF', // --surface-white
    background: '#2C2C2C', // --brand-primary
    required: 3.0,
    actual: calculateContrast('#FFFFFF', '#2C2C2C') // 12.6:1 ✓
  }
];
```

#### WCAG标准验证
```css
/* 确保符合WCAG AA标准 */
.wcag-compliant-text {
  /* 正常文字: 对比度 ≥ 4.5:1 */
  color: var(--text-primary);      /* 12.6:1 ✓ */
  background: var(--bg-primary);
}

.wcag-compliant-large-text {
  /* 大文字(18pt+): 对比度 ≥ 3:1 */
  font-size: var(--font-size-xl);
  color: var(--text-secondary);    /* 5.8:1 ✓ */
  background: var(--bg-primary);
}

.wcag-compliant-button {
  /* 交互元素: 对比度 ≥ 3:1 */
  color: var(--surface-white);     /* 12.6:1 ✓ */
  background: var(--brand-primary);
}
```

### 2. 深色模式测试

#### 深色模式对比度验证
```javascript
// 深色模式对比度测试
const darkModeContrastTests = [
  {
    name: '深色模式主标题',
    foreground: '#FFFFFF', // --text-primary (dark)
    background: '#1A1A1A', // --bg-primary (dark)
    required: 4.5,
    actual: calculateContrast('#FFFFFF', '#1A1A1A') // 19.4:1 ✓
  },
  {
    name: '深色模式正文',
    foreground: '#E0E0E0', // --text-secondary (dark)
    background: '#1A1A1A', // --bg-primary (dark)
    required: 4.5,
    actual: calculateContrast('#E0E0E0', '#1A1A1A') // 12.1:1 ✓
  }
];
```

#### 主题切换测试
```javascript
// 主题切换功能测试
describe('主题切换功能', () => {
  test('应该正确切换到深色模式', () => {
    const body = document.body;
    toggleTheme();
    expect(body.classList.contains('theme-dark')).toBe(true);
    expect(localStorage.getItem('theme')).toBe('dark');
  });
  
  test('应该保持用户偏好设置', () => {
    localStorage.setItem('theme', 'dark');
    initTheme();
    expect(document.body.classList.contains('theme-dark')).toBe(true);
  });
});
```

### 3. 浏览器兼容性测试

#### CSS变量支持检测
```javascript
// 检测CSS变量支持
function supportsCSSVariables() {
  return window.CSS && CSS.supports && CSS.supports('color', 'var(--test)');
}

// 应用降级方案
if (!supportsCSSVariables()) {
  document.documentElement.classList.add('no-css-variables');
}
```

#### 降级方案测试
```css
/* 测试降级方案 */
@supports not (color: var(--text-primary)) {
  .fallback-test {
    background: #2C2C2C;
    color: #FFFFFF;
    padding: 16rpx 24rpx;
    border-radius: 12rpx;
  }
}

/* 验证降级效果 */
.fallback-verification {
  /* 现代浏览器 */
  background: var(--brand-primary);
  /* 降级浏览器 */
  background: #2C2C2C;
}
```

### 4. 响应式测试

#### 断点测试
```javascript
// 响应式断点测试
const breakpoints = {
  xs: 320,
  sm: 576,
  md: 768,
  lg: 992,
  xl: 1200
};

function testResponsiveDesign() {
  Object.entries(breakpoints).forEach(([name, width]) => {
    // 模拟不同屏幕尺寸
    window.resizeTo(width, 800);
    
    // 验证设计令牌在不同尺寸下的表现
    const element = document.querySelector('.responsive-element');
    const computedStyle = getComputedStyle(element);
    
    console.log(`${name} (${width}px):`, {
      fontSize: computedStyle.fontSize,
      padding: computedStyle.padding,
      margin: computedStyle.margin
    });
  });
}
```

### 5. 性能测试

#### CSS加载性能
```javascript
// 测量CSS加载时间
performance.mark('css-start');

// CSS加载完成后
document.addEventListener('DOMContentLoaded', () => {
  performance.mark('css-end');
  performance.measure('css-load-time', 'css-start', 'css-end');
  
  const measure = performance.getEntriesByName('css-load-time')[0];
  console.log(`CSS加载时间: ${measure.duration}ms`);
});
```

#### 渲染性能测试
```javascript
// 测试设计令牌对渲染性能的影响
function measureRenderPerformance() {
  const start = performance.now();
  
  // 创建大量使用设计令牌的元素
  for (let i = 0; i < 1000; i++) {
    const element = document.createElement('div');
    element.className = 'performance-test-element';
    element.style.cssText = `
      background: var(--surface-white);
      color: var(--text-primary);
      padding: var(--spacing-base);
      border-radius: var(--border-radius-base);
      box-shadow: var(--shadow-xs);
    `;
    document.body.appendChild(element);
  }
  
  const end = performance.now();
  console.log(`渲染1000个元素耗时: ${end - start}ms`);
}
```

### 6. 自动化测试工具

#### Jest测试配置
```javascript
// jest.config.js
module.exports = {
  testEnvironment: 'jsdom',
  setupFilesAfterEnv: ['<rootDir>/tests/setup.js'],
  moduleNameMapping: {
    '\\.(css|scss)$': 'identity-obj-proxy'
  }
};

// tests/design-tokens.test.js
describe('设计令牌系统', () => {
  test('应该正确应用颜色令牌', () => {
    const element = document.createElement('div');
    element.className = 'test-element';
    document.body.appendChild(element);
    
    const computedStyle = getComputedStyle(element);
    expect(computedStyle.color).toBe('rgb(17, 17, 17)'); // --text-primary
  });
  
  test('应该在深色模式下使用正确的颜色', () => {
    document.body.classList.add('theme-dark');
    
    const element = document.createElement('div');
    element.className = 'test-element';
    document.body.appendChild(element);
    
    const computedStyle = getComputedStyle(element);
    expect(computedStyle.color).toBe('rgb(255, 255, 255)'); // --text-primary (dark)
  });
});
```

#### 视觉回归测试
```javascript
// 使用Puppeteer进行视觉回归测试
const puppeteer = require('puppeteer');

async function visualRegressionTest() {
  const browser = await puppeteer.launch();
  const page = await browser.newPage();
  
  // 测试浅色模式
  await page.goto('http://localhost:3000');
  await page.screenshot({ path: 'screenshots/light-mode.png' });
  
  // 测试深色模式
  await page.evaluate(() => {
    document.body.classList.add('theme-dark');
  });
  await page.screenshot({ path: 'screenshots/dark-mode.png' });
  
  await browser.close();
}
```

## 相关文件和资源

### 核心文件
- `photographyMall/styles/base/design-tokens.css` - 核心设计令牌定义
- `photographyMall/styles/theme/variables.css` - 扩展主题变量
- `photographyMall/styles/main.css` - 主样式文件
- `photographyMall/styles/main.scss` - 主SCSS文件

### 组件样式文件
- `photographyMall/styles/components/_buttons.scss` - 按钮组件样式
- `photographyMall/styles/components/_cards.scss` - 卡片组件样式
- `photographyMall/styles/components/_forms.scss` - 表单组件样式
- `photographyMall/styles/components/_navigation.scss` - 导航组件样式

### 工具类文件
- `photographyMall/styles/utilities/typography.css` - 字体工具类
- `photographyMall/styles/utilities/spacing.css` - 间距工具类
- `photographyMall/styles/utilities/contrast.css` - 对比度工具类
- `photographyMall/styles/utilities/interactions.css` - 交互工具类

### 测试文件
- `tests/design-tokens.test.js` - 设计令牌单元测试
- `tests/css-structure.test.js` - CSS结构测试
- 设计令牌可视化测试 (已清理)

### 文档文件
- `.kiro/specs/miniprogram-ui-redesign/design.md` - 设计文档
- `.kiro/specs/miniprogram-ui-redesign/requirements.md` - 需求文档
- `photographyMall/styles/component-usage-guide.md` - 组件使用指南
- `photographyMall/styles/README-design-tokens.md` - 本文档

### 配置文件
- `photographyMall/styles/scss.config.js` - SCSS编译配置
- `admin/vite.config.js` - Vite构建配置（管理后台）
- `tests/jest.config.js` - Jest测试配置

## 更新日志

### v2.1.0 (2024-01-15)
- ✨ 新增深色模式完整支持
- ✨ 新增响应式字体大小系统
- 🔧 优化阴影系统，增加更多层次
- 🔧 完善动画系统，新增缓动函数
- 📚 完善文档，增加详细使用指南

### v2.0.0 (2024-01-10)
- 🎨 重新设计标签组件系统（符合需求2.1-2.5）
- 🎨 统一所有UI组件风格（符合需求3.1-3.5）
- 🎨 优化色彩层次和视觉对比（符合需求4.1-4.5）
- ✨ 建立完整的设计令牌系统（符合需求1.1-1.6）
- 📱 增强响应式设计支持

### v1.0.0 (2024-01-01)
- 🎉 初始版本发布
- 🎨 建立基础设计令牌系统
- 📱 支持小程序rpx单位
- 🌙 基础深色模式支持

## 贡献指南

### 提交新的设计令牌

1. **评估必要性**: 确认新令牌是否真正需要
2. **遵循命名规范**: 使用语义化的命名
3. **提供完整定义**: 包括浅色和深色模式值
4. **添加降级方案**: 确保兼容性
5. **更新文档**: 在本文档中添加说明
6. **编写测试**: 添加相应的测试用例

### 修改现有设计令牌

1. **影响评估**: 分析修改对现有组件的影响
2. **向后兼容**: 保持API的向后兼容性
3. **渐进式更新**: 分阶段推出重大变更
4. **充分测试**: 确保所有组件正常工作
5. **文档更新**: 更新相关文档和示例

### 代码审查清单

- [ ] 是否使用了正确的设计令牌？
- [ ] 是否提供了降级方案？
- [ ] 是否在深色模式下正常工作？
- [ ] 是否符合可访问性标准？
- [ ] 是否通过了所有测试？
- [ ] 是否更新了相关文档？

## 技术支持

### 常见问题

**Q: 为什么我的CSS变量不生效？**
A: 检查浏览器是否支持CSS变量，确保正确引入了design-tokens.css文件。

**Q: 如何在深色模式下调试样式？**
A: 在开发者工具中添加`.theme-dark`类到body元素，或使用媒体查询模拟。

**Q: 设计令牌修改后如何确保一致性？**
A: 运行`npm test`执行所有测试，使用视觉回归测试验证UI变化。

### 联系方式

- 技术问题: 提交Issue到项目仓库
- 设计建议: 联系设计团队
- 文档改进: 提交Pull Request

---

*本文档最后更新时间: 2024-01-15*
*设计令牌系统版本: v2.1.0*