# 摄影主题样式属性测试

## 概述

本测试套件用于验证摄影小程序的主题样式系统，确保色彩一致性、可访问性和视觉规范的正确实现。

## 测试架构

### 属性测试 (Property-Based Testing)
使用 `fast-check` 库进行属性测试，每个属性运行100次迭代，确保在各种输入条件下的正确性。

### 测试框架
- **Jest**: 测试运行器和断言库
- **fast-check**: 属性测试库
- **JSDOM**: DOM环境模拟
- **Puppeteer**: 浏览器自动化测试

## 属性测试列表

### 属性 1: 摄影主题色彩一致性
**验证需求**: Requirements 1.1, 3.1

**测试目标**: 验证所有页面和组件都使用预定义的摄影主题色彩系统，主色调为暖金色(#D4AF37)

**测试用例**:
1. 所有摄影主题组件都使用预定义的色彩系统
2. 主色调必须是暖金色(#D4AF37)
3. CSS变量必须正确定义摄影主题色彩
4. 深色模式下的色彩一致性
5. 颜色对比度符合可访问性要求(≥4.5:1)
6. 渐变色必须使用主题色彩
7. 色彩系统性能测试
8. 边界情况测试

## 安装和运行

### 1. 安装依赖

```bash
cd tests
npm install
```

### 2. 运行所有测试

```bash
npm test
```

### 3. 运行特定属性测试

```bash
# 运行色彩一致性测试
npm run test:property -- color-consistency

# 运行样式相关测试
npm run test:style
```

### 4. 生成覆盖率报告

```bash
npm run test:coverage
```

### 5. 监听模式运行

```bash
npm run test:watch
```

## 快速验证

如果无法运行完整的Jest测试环境，可以使用简化的验证脚本：

### 在小程序中验证

1. 将 `validate-colors.js` 复制到小程序项目中
2. 在页面中引入并运行：

```javascript
// 在页面的 onLoad 或 onReady 中调用
const { validatePhotographyThemeColors } = require('./validate-colors.js');

Page({
  onReady() {
    // 验证摄影主题色彩
    const result = validatePhotographyThemeColors();
    console.log('色彩验证结果:', result);
  }
});
```

### 在浏览器中验证

1. 打开浏览器开发者工具
2. 加载包含样式的页面
3. 在控制台中运行验证脚本

## 测试配置

### Jest 配置 (package.json)

```json
{
  "jest": {
    "testEnvironment": "jsdom",
    "setupFilesAfterEnv": ["<rootDir>/setup.js"],
    "testMatch": [
      "<rootDir>/**/*.test.js",
      "<rootDir>/**/*.property.test.js"
    ]
  }
}
```

### 环境设置 (setup.js)

- 模拟小程序环境 (`wx` 对象)
- 加载CSS样式文件
- 提供测试工具函数
- 设置DOM清理

## 测试工具函数

### `getCSSVariable(variableName)`
获取CSS变量的值

### `createTestElement(tagName, className, styles)`
创建测试元素

### `validatePhotographyThemeColor(color)`
验证颜色是否属于摄影主题色彩系统

### `calculateContrastRatio(color1, color2)`
计算两个颜色之间的对比度

### `hasPhotographyThemeStyles(element)`
检查元素是否使用摄影主题样式

## 摄影主题色彩系统

### 主色系 - 摄影暖金色调
- `--primary-color`: #D4AF37 (暖金色主色)
- `--primary-light`: #F4E4BC (浅金色)
- `--primary-lighter`: #FAF0D7 (极浅金色)
- `--primary-dark`: #B8941F (深金色)
- `--primary-darker`: #9A7B1A (极深金色)

### 辅助色系 - 专业黑白灰
- `--secondary-color`: #2C2C2C (深灰色)
- `--secondary-light`: #4A4A4A (中灰色)
- `--secondary-lighter`: #6B6B6B (浅灰色)
- `--secondary-lightest`: #8E8E8E (极浅灰)

### 背景色系
- `--background-color`: #FAFAFA (主背景色)
- `--background-secondary`: #F5F5F5 (次要背景)
- `--surface-color`: #FFFFFF (表面色)

### 功能色系
- `--success-color`: #52C41A (成功绿)
- `--warning-color`: #FAAD14 (警告橙)
- `--error-color`: #F5222D (错误红)
- `--info-color`: #1890FF (信息蓝)

## 可访问性标准

### WCAG 2.1 AA 级别要求
- 文字与背景对比度 ≥ 4.5:1
- 大文字与背景对比度 ≥ 3:1
- 非文字元素对比度 ≥ 3:1

### 测试覆盖的对比度组合
- 主要文字 (#2C2C2C) vs 白色背景 (#FFFFFF)
- 次要文字 (#4A4A4A) vs 白色背景 (#FFFFFF)
- 白色文字 (#FFFFFF) vs 主色背景 (#D4AF37)

## 故障排除

### 常见问题

1. **CSS文件加载失败**
   - 检查文件路径是否正确
   - 确认样式文件存在

2. **CSS变量未定义**
   - 检查 `variables.css` 是否正确加载
   - 确认变量名拼写正确

3. **测试环境问题**
   - 确保Node.js版本 ≥ 16
   - 检查依赖是否正确安装

4. **小程序环境差异**
   - 使用简化验证脚本
   - 检查小程序开发者工具控制台

### 调试技巧

1. **启用详细输出**
   ```bash
   npm test -- --verbose
   ```

2. **运行单个测试**
   ```bash
   npm test -- --testNamePattern="属性1.1"
   ```

3. **查看测试覆盖率**
   ```bash
   npm run test:coverage
   open coverage/lcov-report/index.html
   ```

## 贡献指南

### 添加新的属性测试

1. 在 `properties/` 目录下创建新的测试文件
2. 使用 `fc.property()` 定义属性测试
3. 确保测试运行100次迭代
4. 添加适当的文档和注释

### 测试命名规范

- 文件名: `{feature}.property.test.js`
- 测试名: `属性{编号}.{子编号}: {描述}`
- 注释: 包含验证的需求编号

### 代码质量要求

- 所有测试必须通过
- 代码覆盖率 ≥ 80%
- 遵循ESLint规则
- 包含适当的错误处理

## 参考资料

- [Jest 文档](https://jestjs.io/docs/getting-started)
- [fast-check 文档](https://fast-check.dev/)
- [WCAG 2.1 指南](https://www.w3.org/WAI/WCAG21/quickref/)
- [CSS 变量规范](https://www.w3.org/TR/css-variables-1/)