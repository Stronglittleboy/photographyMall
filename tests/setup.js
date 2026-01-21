/**
 * 摄影主题样式测试环境设置
 * Photography Theme Style Test Environment Setup
 */

// 设置TextEncoder/TextDecoder polyfill
const { TextEncoder, TextDecoder } = require('util');
global.TextEncoder = TextEncoder;
global.TextDecoder = TextDecoder;

const { JSDOM } = require('jsdom');
const fs = require('fs');
const path = require('path');

// 设置JSDOM环境
const dom = new JSDOM('<!DOCTYPE html><html><body></body></html>', {
  url: 'http://localhost',
  pretendToBeVisual: true,
  resources: 'usable'
});

global.window = dom.window;
global.document = dom.window.document;
global.navigator = dom.window.navigator;

// 模拟小程序环境
global.wx = {
  getSystemInfoSync: () => ({
    windowWidth: 375,
    windowHeight: 667,
    pixelRatio: 2,
    platform: 'ios'
  }),
  createSelectorQuery: () => ({
    select: () => ({
      boundingClientRect: () => ({
        exec: (callback) => callback([{
          width: 375,
          height: 200,
          top: 0,
          left: 0
        }])
      })
    })
  })
};

// 加载CSS变量和样式
const loadCSS = (cssPath) => {
  try {
    const fullPath = path.resolve(process.cwd(), '..', cssPath);
    const cssContent = fs.readFileSync(fullPath, 'utf8');
    
    // 创建style元素并添加到head
    const style = document.createElement('style');
    style.textContent = cssContent;
    document.head.appendChild(style);
    
    return cssContent;
  } catch (error) {
    console.warn(`Failed to load CSS: ${cssPath}`, error.message);
    return '';
  }
};

// 加载主题变量
loadCSS('styles/theme/variables.css');
loadCSS('styles/base/reset.css');
loadCSS('styles/main.css');

// 工具函数：获取CSS变量值
global.getCSSVariable = (variableName, element = document.documentElement) => {
  return getComputedStyle(element).getPropertyValue(variableName).trim();
};

// 工具函数：创建测试元素
global.createTestElement = (tagName = 'div', className = '', styles = {}) => {
  const element = document.createElement(tagName);
  if (className) {
    element.className = className;
  }
  
  Object.assign(element.style, styles);
  document.body.appendChild(element);
  
  return element;
};

// 工具函数：清理测试元素
global.cleanupTestElements = () => {
  document.body.innerHTML = '';
};

// 工具函数：解析颜色值
global.parseColor = (colorString) => {
  const div = document.createElement('div');
  div.style.color = colorString;
  document.body.appendChild(div);
  
  const computedColor = getComputedStyle(div).color;
  document.body.removeChild(div);
  
  return computedColor;
};

// 工具函数：计算颜色对比度
global.calculateContrastRatio = (color1, color2) => {
  const getRGB = (color) => {
    const div = document.createElement('div');
    div.style.color = color;
    document.body.appendChild(div);
    
    const computed = getComputedStyle(div).color;
    document.body.removeChild(div);
    
    const match = computed.match(/rgb\((\d+),\s*(\d+),\s*(\d+)\)/);
    if (match) {
      return [parseInt(match[1]), parseInt(match[2]), parseInt(match[3])];
    }
    return [0, 0, 0];
  };
  
  const getLuminance = (rgb) => {
    const [r, g, b] = rgb.map(c => {
      c = c / 255;
      return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    });
    return 0.2126 * r + 0.7152 * g + 0.0722 * b;
  };
  
  const rgb1 = getRGB(color1);
  const rgb2 = getRGB(color2);
  
  const lum1 = getLuminance(rgb1);
  const lum2 = getLuminance(rgb2);
  
  const brightest = Math.max(lum1, lum2);
  const darkest = Math.min(lum1, lum2);
  
  return (brightest + 0.05) / (darkest + 0.05);
};

// 工具函数：验证摄影主题色彩
global.validatePhotographyThemeColor = (color) => {
  const themeColors = [
    '#D4AF37', // primary-color
    '#F4E4BC', // primary-light
    '#FAF0D7', // primary-lighter
    '#B8941F', // primary-dark
    '#9A7B1A', // primary-darker
    '#2C2C2C', // secondary-color
    '#4A4A4A', // secondary-light
    '#6B6B6B', // secondary-lighter
    '#8E8E8E', // secondary-lightest
    '#FAFAFA', // background-color
    '#F5F5F5', // background-secondary
    '#FFFFFF', // surface-color
    '#52C41A', // success-color
    '#FAAD14', // warning-color
    '#F5222D', // error-color
    '#1890FF'  // info-color
  ];
  
  const normalizedColor = parseColor(color);
  return themeColors.some(themeColor => {
    const normalizedThemeColor = parseColor(themeColor);
    return normalizedColor === normalizedThemeColor;
  });
};

// 工具函数：检查元素是否使用摄影主题样式
global.hasPhotographyThemeStyles = (element) => {
  const computedStyle = getComputedStyle(element);
  
  // 检查是否使用了主题色彩
  const backgroundColor = computedStyle.backgroundColor;
  const color = computedStyle.color;
  const borderColor = computedStyle.borderColor;
  
  return (
    validatePhotographyThemeColor(backgroundColor) ||
    validatePhotographyThemeColor(color) ||
    validatePhotographyThemeColor(borderColor)
  );
};

// 在每个测试后清理
afterEach(() => {
  cleanupTestElements();
});