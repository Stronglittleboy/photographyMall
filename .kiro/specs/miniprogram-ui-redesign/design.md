# 小程序UI风格重设计 - 设计文档

## 概述

本设计文档定义了蔓莎公主摄影小程序的高端极简风格设计系统，旨在创建统一、专业、优雅的用户界面，突出摄影工作室的品牌调性。

## 架构

### 设计系统架构

```
设计系统
├── 设计令牌 (Design Tokens)
│   ├── 颜色系统
│   ├── 字体系统
│   ├── 间距系统
│   └── 阴影系统
├── 基础组件 (Base Components)
│   ├── 标签组件
│   ├── 按钮组件
│   ├── 卡片组件
│   └── 导航组件
└── 复合组件 (Composite Components)
    ├── 轮播图组件
    ├── 商品展示组件
    └── 信息展示组件
```

## 组件和接口

### 1. 设计令牌系统

#### 颜色系统
```css
/* 主要颜色 */
--bg-primary: #F7F8FA;        /* 主背景 - 浅灰 */
--text-primary: #111111;      /* 主标题 - 深黑 */
--text-secondary: #666666;    /* 正文 - 中灰 */
--text-tertiary: #999999;     /* 辅助 - 浅灰 */

/* 品牌色系 */
--brand-primary: #2C2C2C;     /* 黑灰 - 主色 */
--brand-secondary: #8B8B8B;   /* 暖灰 - 辅助 */
--accent-gold: #D4AF37;       /* 香槟金 - 点缀 */

/* 功能色系 */
--surface-white: #FFFFFF;     /* 卡片背景 */
--surface-light: #FAFBFC;     /* 浅色表面 */
--border-light: #E8E8E8;      /* 浅色边框 */
--shadow-soft: rgba(0,0,0,0.08); /* 柔和阴影 */
```

#### 字体系统
```css
/* 字体大小 */
--font-size-xs: 20rpx;        /* 极小文字 */
--font-size-sm: 24rpx;        /* 小文字 */
--font-size-base: 28rpx;      /* 基础文字 */
--font-size-lg: 32rpx;        /* 大文字 */
--font-size-xl: 36rpx;        /* 特大文字 */

/* 字体权重 */
--font-weight-normal: 400;
--font-weight-medium: 500;
--font-weight-semibold: 600;
```

#### 间距系统
```css
/* 间距 */
--spacing-xs: 8rpx;
--spacing-sm: 12rpx;
--spacing-base: 16rpx;
--spacing-lg: 24rpx;
--spacing-xl: 32rpx;
--spacing-2xl: 48rpx;
```

### 2. 标签组件重设计

#### 标签样式规范
```css
.tag {
  /* 基础样式 */
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  background: var(--surface-light);
  border: 1rpx solid var(--border-light);
  
  /* 布局 */
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: 4rpx;
  margin: 4rpx;
  
  /* 交互 */
  transition: all 0.2s ease;
  display: inline-block;
}

.tag--accent {
  color: var(--brand-primary);
  background: linear-gradient(135deg, #F5F5F5 0%, #EEEEEE 100%);
  border-color: var(--brand-secondary);
}

.tag--gold {
  color: var(--accent-gold);
  background: rgba(212, 175, 55, 0.1);
  border-color: var(--accent-gold);
}
```

### 3. 按钮组件系统

#### 主要按钮
```css
.btn-primary {
  background: linear-gradient(135deg, var(--brand-primary) 0%, #404040 100%);
  color: var(--surface-white);
  border: none;
  padding: var(--spacing-base) var(--spacing-xl);
  border-radius: 8rpx;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  box-shadow: 0 4rpx 12rpx var(--shadow-soft);
}

.btn-secondary {
  background: var(--surface-white);
  color: var(--brand-primary);
  border: 1rpx solid var(--border-light);
  padding: var(--spacing-base) var(--spacing-xl);
  border-radius: 8rpx;
}

.btn-accent {
  background: linear-gradient(135deg, var(--accent-gold) 0%, #E6C547 100%);
  color: var(--surface-white);
  border: none;
}
```

### 4. 卡片组件系统

#### 基础卡片
```css
.card {
  background: var(--surface-white);
  border-radius: 12rpx;
  padding: var(--spacing-lg);
  margin: var(--spacing-base) var(--spacing-lg);
  box-shadow: 0 2rpx 8rpx var(--shadow-soft);
  border: 1rpx solid var(--border-light);
}

.card--elevated {
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.12);
}

.card--minimal {
  box-shadow: none;
  border: 1rpx solid var(--border-light);
}
```

## 数据模型

### 设计令牌接口
```typescript
interface DesignTokens {
  colors: {
    background: {
      primary: string;
      surface: string;
      light: string;
    };
    text: {
      primary: string;
      secondary: string;
      tertiary: string;
    };
    brand: {
      primary: string;
      secondary: string;
      accent: string;
    };
  };
  typography: {
    fontSize: Record<string, string>;
    fontWeight: Record<string, number>;
  };
  spacing: Record<string, string>;
}
```

### 组件属性接口
```typescript
interface TagProps {
  text: string;
  variant?: 'default' | 'accent' | 'gold';
  size?: 'small' | 'medium' | 'large';
}

interface ButtonProps {
  type: 'primary' | 'secondary' | 'accent';
  size?: 'small' | 'medium' | 'large';
  disabled?: boolean;
}

interface CardProps {
  elevation?: 'none' | 'low' | 'medium' | 'high';
  padding?: 'small' | 'medium' | 'large';
}
```

## 正确性属性

*属性是一个特征或行为，应该在系统的所有有效执行中保持为真。属性作为人类可读规范和机器可验证正确性保证之间的桥梁。*

### 属性 1: 颜色一致性
*对于任何* UI组件，使用的颜色必须来自定义的设计令牌系统，不得使用系统外的颜色值
**验证: 需求 1.1, 1.2, 1.3, 1.4, 1.5, 1.6**

### 属性 2: 标签风格统一性
*对于任何* 标签组件实例，其视觉风格必须与整体设计系统保持一致，不得出现突兀的颜色
**验证: 需求 2.1, 2.2, 2.5**

### 属性 3: 视觉层次清晰性
*对于任何* 页面布局，文字颜色的使用必须形成清晰的视觉层次（主标题 > 正文 > 辅助文字）
**验证: 需求 4.1, 4.2, 4.3**

### 属性 4: 组件一致性
*对于任何* 同类型的UI组件，其视觉样式必须保持一致（相同的圆角、阴影、间距等）
**验证: 需求 3.1, 3.2, 3.3, 3.4, 3.5**

### 属性 5: 可读性保证
*对于任何* 文字内容，其与背景的对比度必须满足可读性标准
**验证: 需求 2.4, 4.5**

### 属性 6: 摄影作品展示优先性
*对于任何* 包含摄影作品的页面，UI元素不得干扰作品的视觉表现
**验证: 需求 5.1, 5.2, 5.3, 5.4, 5.5**

## 错误处理

### 颜色使用错误
- **检测**: 通过CSS变量检查确保所有颜色都来自设计令牌
- **处理**: 提供fallback颜色值，记录错误日志
- **预防**: 使用CSS自定义属性和构建时检查

### 组件样式不一致
- **检测**: 通过样式审计工具检查组件一致性
- **处理**: 自动应用标准样式，发出警告
- **预防**: 使用组件库和样式指南

### 可读性问题
- **检测**: 自动对比度检查工具
- **处理**: 调整颜色值以满足WCAG标准
- **预防**: 在设计阶段进行可读性测试

## 测试策略

### 单元测试
- 测试设计令牌的正确应用
- 验证组件属性的有效性
- 检查颜色对比度计算

### 视觉回归测试
- 截图对比测试确保UI一致性
- 跨设备兼容性测试
- 主题切换功能测试

### 属性测试
- **属性测试配置**: 使用Jest + 自定义CSS检查器
- **最小100次迭代**: 每个属性测试运行100次以上
- **测试标签**: 每个测试标记为 **Feature: miniprogram-ui-redesign, Property {number}: {property_text}**

### 可访问性测试
- 颜色对比度自动检查
- 键盘导航测试
- 屏幕阅读器兼容性测试

### 性能测试
- CSS文件大小优化验证
- 渲染性能基准测试
- 动画流畅度测试