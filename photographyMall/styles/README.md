# 摄影主题样式系统 - SCSS架构文档

## 📁 文件组织结构

```
styles/
├── base/                      # 基础层 - 变量、函数、混合器
│   ├── _functions.scss       # SCSS函数库
│   ├── _variables.scss       # SCSS变量系统
│   ├── _mixins.scss          # SCSS混合器库
│   ├── _index.scss           # 基础模块入口
│   └── reset.css             # CSS重置样式
│
├── components/                # 组件层 - 可复用组件样式
│   ├── _buttons.scss         # 按钮组件
│   ├── _cards.scss           # 卡片组件
│   ├── _forms.scss           # 表单组件
│   ├── _navigation.scss      # 导航组件
│   ├── _layout.scss          # 布局组件
│   ├── _index.scss           # 组件模块入口
│   ├── button.css            # 按钮组件(CSS版本)
│   ├── card.css              # 卡片组件(CSS版本)
│   ├── form.css              # 表单组件(CSS版本)
│   ├── navigation.css        # 导航组件(CSS版本)
│   └── layout.css            # 布局组件(CSS版本)
│
├── utilities/                 # 工具层 - 工具类样式
│   ├── _spacing.scss         # 间距工具类
│   ├── _typography.scss      # 文字工具类
│   ├── _colors.scss          # 颜色工具类
│   ├── _layout.scss          # 布局工具类
│   ├── _index.scss           # 工具模块入口
│   ├── spacing.css           # 间距工具类(CSS版本)
│   ├── typography.css        # 文字工具类(CSS版本)
│   ├── colors.css            # 颜色工具类(CSS版本)
│   └── layout.css            # 布局工具类(CSS版本)
│
├── pages/                     # 页面层 - 页面特定样式
│   ├── _index.scss           # 首页样式
│   ├── _profile.scss         # 个人中心样式
│   ├── _booking.scss         # 预约页面样式
│   ├── _orders.scss          # 订单页面样式
│   ├── _index.scss           # 页面模块入口
│   ├── index.css             # 首页样式(CSS版本)
│   ├── profile.css           # 个人中心样式(CSS版本)
│   ├── booking.css           # 预约页面样式(CSS版本)
│   └── orders.css            # 订单页面样式(CSS版本)
│
├── theme/                     # 主题层 - 主题特定样式
│   ├── variables.css         # CSS变量系统
│   ├── photography.css       # 摄影主题样式
│   └── dark-mode.css         # 深色模式样式
│
├── main.scss                  # 主SCSS入口文件
├── main.css                   # 主CSS入口文件
├── scss.config.js            # SCSS编译配置
└── README.md                  # 本文档
```

## 🎨 设计系统

### 色彩系统
- **主色调**: 暖金色 (#D4AF37) - 体现摄影的温暖质感
- **辅助色**: 专业黑白灰系列
- **功能色**: 成功、警告、错误、信息色

### 字体系统
- **主字体**: PingFang SC (无衬线)
- **标题字体**: Source Han Serif SC (衬线)
- **等宽字体**: SF Mono (代码显示)

### 间距系统
- **基础单位**: 8rpx
- **语义化间距**: xs, sm, base, md, lg, xl, 2xl, 3xl

### 圆角系统
- **按钮圆角**: 48rpx (完全圆角)
- **卡片圆角**: 20rpx (大圆角)
- **输入框圆角**: 12rpx (基础圆角)

## 📝 CSS类命名规范 (BEM方法论)

### BEM命名结构
```
.block                    # 块
.block__element          # 元素
.block--modifier         # 修饰符
.block__element--modifier # 元素修饰符
```

### 示例
```scss
// 按钮组件
.btn                     // 基础按钮
.btn--primary           // 主要按钮
.btn--secondary         // 次要按钮
.btn--lg                // 大尺寸按钮
.btn__icon              // 按钮图标
.btn__text              // 按钮文字

// 卡片组件
.card                    // 基础卡片
.card--photography      // 摄影主题卡片
.card__header           // 卡片头部
.card__body             // 卡片主体
.card__footer           // 卡片底部
.card__title            // 卡片标题
```

## 🔧 SCSS功能使用指南

### 1. 使用变量
```scss
// 导入变量
@import 'base/variables';

// 使用变量
.my-component {
  color: $primary-color;
  font-size: $font-size-base;
  padding: $spacing-lg;
  border-radius: $border-radius-card;
}
```

### 2. 使用混合器 (Mixins)
```scss
// 导入混合器
@import 'base/mixins';

// 使用混合器
.my-button {
  @include button-base();
  @include button-gradient();
  @include photography-shadow(base);
}

.my-card {
  @include card-base();
  @include card-hover();
}

.my-text {
  @include text-ellipsis(2); // 2行省略
  @include text-gradient();
}
```

### 3. 使用函数
```scss
// 导入函数
@import 'base/functions';

// 使用函数
.my-element {
  color: photography-color(light);
  box-shadow: photography-shadow(lg);
  padding: spacing(md);
  font-size: font-size(xl);
  
  // 颜色函数
  background: alpha-color($primary-color, 0.1);
  border-color: tint($primary-color, 20%);
}
```

### 4. 响应式设计
```scss
// 使用响应式混合器
.my-component {
  padding: spacing(lg);
  
  @include respond-to(md) {
    padding: spacing(md);
  }
  
  @include respond-to(xs) {
    padding: spacing(sm);
  }
}

// 自定义断点
.my-element {
  @include respond-between(480px, 768px) {
    display: none;
  }
}
```

### 5. 深色模式适配
```scss
.my-component {
  background: $surface-color;
  color: $text-primary;
  
  @include dark-mode {
    background: dark-color(surface);
    color: dark-color(text-primary);
  }
}
```

### 6. 可访问性增强
```scss
.my-component {
  transition: all $duration-base $ease-out;
  
  @include high-contrast {
    border-width: 3rpx;
  }
  
  @include reduced-motion {
    transition: none;
  }
}
```

## 🚀 编译和构建

### 开发环境
```bash
# 编译SCSS到CSS
npm run scss:dev

# 监听文件变化并自动编译
npm run scss:watch
```

### 生产环境
```bash
# 编译并压缩SCSS
npm run scss:build

# 编译并生成源映射
npm run scss:build:map
```

### 配置说明
编译配置位于 `scss.config.js`，包括：
- SASS编译选项
- PostCSS插件配置
- 文件路径配置
- 别名配置
- 代码质量检查

## 📦 导入顺序

在SCSS文件中，按以下顺序导入模块：

```scss
// 1. 基础层 (必须最先导入)
@import 'base/index';

// 2. 组件层
@import 'components/buttons';
@import 'components/cards';

// 3. 工具层
@import 'utilities/spacing';

// 4. 页面层
@import 'pages/index';

// 5. 主题层
@import 'theme/photography';
```

## 🎯 最佳实践

### 1. 变量命名
- 使用语义化命名：`$primary-color` 而不是 `$gold-color`
- 使用连字符分隔：`$font-size-base` 而不是 `$fontSizeBase`
- 使用 `!default` 标志允许覆盖：`$primary-color: #D4AF37 !default;`

### 2. 混合器使用
- 为可复用的样式模式创建混合器
- 使用参数提供灵活性
- 避免过度嵌套（最多3层）

### 3. 函数使用
- 为计算逻辑创建函数
- 函数应该是纯函数（无副作用）
- 提供合理的默认值

### 4. 选择器嵌套
```scss
// ✅ 好的做法
.card {
  padding: spacing(lg);
  
  &__header {
    border-bottom: 1rpx solid $border-color;
  }
  
  &--photography {
    background: photography-gradient();
  }
}

// ❌ 避免过度嵌套
.card {
  .card-header {
    .card-title {
      .card-title-text {
        // 嵌套太深
      }
    }
  }
}
```

### 5. 性能优化
- 使用 `@extend` 时要谨慎（可能导致CSS膨胀）
- 优先使用混合器而不是 `@extend`
- 避免在循环中使用 `@extend`
- 使用 `will-change` 优化动画性能

## 🔍 调试技巧

### 1. 使用调试类
```html
<div class="debug">
  <!-- 所有元素会显示边框 -->
</div>
```

### 2. 源映射
开发环境下会生成源映射文件，可以在浏览器开发工具中查看原始SCSS代码。

### 3. 变量检查
```scss
@debug "Primary color: #{$primary-color}";
@warn "This is a warning message";
@error "This is an error message";
```

## 📚 参考资源

- [SCSS官方文档](https://sass-lang.com/documentation)
- [BEM命名规范](http://getbem.com/)
- [CSS架构最佳实践](https://www.smashingmagazine.com/2018/05/guide-css-layout/)
- [摄影主题设计规范](../.kiro/specs/photography-styling-optimization/design.md)

## 🤝 贡献指南

1. 遵循BEM命名规范
2. 保持代码简洁和可读性
3. 添加必要的注释
4. 测试响应式和深色模式
5. 确保可访问性标准

## 📄 许可证

本项目样式系统遵循项目整体许可证。