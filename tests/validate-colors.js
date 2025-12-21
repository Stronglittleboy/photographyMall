/**
 * 摄影主题色彩验证脚本
 * Photography Theme Color Validation Script
 * 
 * 简化版本的色彩一致性验证，可在小程序环境中运行
 */

// 摄影主题色彩定义
const PHOTOGRAPHY_THEME_COLORS = {
  // 主色系 - 摄影暖金色调
  '--primary-color': '#D4AF37',
  '--primary-light': '#F4E4BC',
  '--primary-lighter': '#FAF0D7',
  '--primary-dark': '#B8941F',
  '--primary-darker': '#9A7B1A',
  
  // 辅助色系 - 专业黑白灰
  '--secondary-color': '#2C2C2C',
  '--secondary-light': '#4A4A4A',
  '--secondary-lighter': '#6B6B6B',
  '--secondary-lightest': '#8E8E8E',
  
  // 背景色系
  '--background-color': '#FAFAFA',
  '--background-secondary': '#F5F5F5',
  '--surface-color': '#FFFFFF',
  '--surface-elevated': '#FFFFFF',
  
  // 功能色系
  '--success-color': '#52C41A',
  '--warning-color': '#FAAD14',
  '--error-color': '#F5222D',
  '--info-color': '#1890FF'
};

/**
 * 验证CSS变量是否正确定义
 */
function validateCSSVariables() {
  console.log('🎨 验证摄影主题CSS变量...');
  
  const results = [];
  const rootElement = document.documentElement;
  
  Object.entries(PHOTOGRAPHY_THEME_COLORS).forEach(([variable, expectedValue]) => {
    const actualValue = getComputedStyle(rootElement).getPropertyValue(variable).trim();
    const isValid = actualValue === expectedValue;
    
    results.push({
      variable,
      expected: expectedValue,
      actual: actualValue,
      valid: isValid
    });
    
    if (!isValid) {
      console.warn(`❌ ${variable}: 期望 ${expectedValue}, 实际 ${actualValue}`);
    } else {
      console.log(`✅ ${variable}: ${actualValue}`);
    }
  });
  
  const validCount = results.filter(r => r.valid).length;
  const totalCount = results.length;
  
  console.log(`\n📊 CSS变量验证结果: ${validCount}/${totalCount} 通过`);
  
  return {
    passed: validCount === totalCount,
    results,
    summary: `${validCount}/${totalCount} CSS变量验证通过`
  };
}

/**
 * 验证主题色彩在组件中的应用
 */
function validateComponentColors() {
  console.log('\n🧩 验证组件色彩应用...');
  
  const testCases = [
    {
      name: '主按钮',
      className: 'btn-primary',
      expectedColors: ['#D4AF37', '#F4E4BC'] // 渐变色
    },
    {
      name: '次要按钮',
      className: 'btn-secondary',
      expectedColors: ['#D4AF37'] // 边框和文字色
    },
    {
      name: '卡片组件',
      className: 'card',
      expectedColors: ['#FFFFFF'] // 背景色
    },
    {
      name: '主要文字',
      className: 'text-primary',
      expectedColors: ['#2C2C2C']
    },
    {
      name: '价格文字',
      className: 'text-price',
      expectedColors: ['#D4AF37']
    }
  ];
  
  const results = [];
  
  testCases.forEach(testCase => {
    // 创建测试元素
    const element = document.createElement('div');
    element.className = testCase.className;
    element.textContent = '测试内容';
    document.body.appendChild(element);
    
    // 获取计算样式
    const computedStyle = getComputedStyle(element);
    const backgroundColor = computedStyle.backgroundColor;
    const color = computedStyle.color;
    const borderColor = computedStyle.borderColor;
    
    // 验证颜色
    let isValid = false;
    const actualColors = [backgroundColor, color, borderColor].filter(c => c && c !== 'rgba(0, 0, 0, 0)');
    
    // 检查是否包含期望的颜色
    testCase.expectedColors.forEach(expectedColor => {
      if (actualColors.some(actualColor => actualColor.includes(expectedColor.toLowerCase()) || 
                                          actualColor.includes(expectedColor.toUpperCase()))) {
        isValid = true;
      }
    });
    
    results.push({
      name: testCase.name,
      className: testCase.className,
      expected: testCase.expectedColors,
      actual: actualColors,
      valid: isValid
    });
    
    if (!isValid) {
      console.warn(`❌ ${testCase.name} (${testCase.className}): 未找到期望颜色`);
      console.log(`   期望: ${testCase.expectedColors.join(', ')}`);
      console.log(`   实际: ${actualColors.join(', ')}`);
    } else {
      console.log(`✅ ${testCase.name}: 色彩应用正确`);
    }
    
    // 清理测试元素
    document.body.removeChild(element);
  });
  
  const validCount = results.filter(r => r.valid).length;
  const totalCount = results.length;
  
  console.log(`\n📊 组件色彩验证结果: ${validCount}/${totalCount} 通过`);
  
  return {
    passed: validCount === totalCount,
    results,
    summary: `${validCount}/${totalCount} 组件色彩验证通过`
  };
}

/**
 * 验证颜色对比度
 */
function validateColorContrast() {
  console.log('\n🔍 验证颜色对比度...');
  
  const contrastTests = [
    {
      name: '主要文字对比度',
      textColor: '#2C2C2C',
      backgroundColor: '#FFFFFF'
    },
    {
      name: '次要文字对比度',
      textColor: '#4A4A4A',
      backgroundColor: '#FFFFFF'
    },
    {
      name: '主按钮文字对比度',
      textColor: '#FFFFFF',
      backgroundColor: '#D4AF37'
    }
  ];
  
  const results = [];
  
  contrastTests.forEach(test => {
    const ratio = calculateContrastRatio(test.textColor, test.backgroundColor);
    const isValid = ratio >= 4.5; // WCAG AA 标准
    
    results.push({
      name: test.name,
      textColor: test.textColor,
      backgroundColor: test.backgroundColor,
      ratio: ratio.toFixed(2),
      valid: isValid
    });
    
    if (!isValid) {
      console.warn(`❌ ${test.name}: 对比度 ${ratio.toFixed(2)}:1 (需要 ≥4.5:1)`);
    } else {
      console.log(`✅ ${test.name}: 对比度 ${ratio.toFixed(2)}:1`);
    }
  });
  
  const validCount = results.filter(r => r.valid).length;
  const totalCount = results.length;
  
  console.log(`\n📊 对比度验证结果: ${validCount}/${totalCount} 通过`);
  
  return {
    passed: validCount === totalCount,
    results,
    summary: `${validCount}/${totalCount} 对比度验证通过`
  };
}

/**
 * 计算颜色对比度
 */
function calculateContrastRatio(color1, color2) {
  const getRGB = (color) => {
    // 简化的颜色解析
    if (color.startsWith('#')) {
      const hex = color.slice(1);
      return [
        parseInt(hex.slice(0, 2), 16),
        parseInt(hex.slice(2, 4), 16),
        parseInt(hex.slice(4, 6), 16)
      ];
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
}

/**
 * 主验证函数
 */
function validatePhotographyThemeColors() {
  console.log('🎨 摄影主题色彩一致性验证开始...\n');
  
  const startTime = Date.now();
  
  // 执行所有验证
  const cssVariablesResult = validateCSSVariables();
  const componentColorsResult = validateComponentColors();
  const contrastResult = validateColorContrast();
  
  const endTime = Date.now();
  const duration = endTime - startTime;
  
  // 汇总结果
  const allPassed = cssVariablesResult.passed && 
                   componentColorsResult.passed && 
                   contrastResult.passed;
  
  console.log('\n📋 摄影主题色彩验证总结:');
  console.log(`⏱️  验证耗时: ${duration}ms`);
  console.log(`📊 CSS变量: ${cssVariablesResult.summary}`);
  console.log(`🧩 组件色彩: ${componentColorsResult.summary}`);
  console.log(`🔍 对比度: ${contrastResult.summary}`);
  
  if (allPassed) {
    console.log('\n🎉 所有验证通过！摄影主题色彩系统符合要求。');
  } else {
    console.log('\n⚠️  部分验证未通过，请检查上述问题。');
  }
  
  return {
    passed: allPassed,
    duration,
    results: {
      cssVariables: cssVariablesResult,
      componentColors: componentColorsResult,
      contrast: contrastResult
    }
  };
}

// 导出验证函数供其他模块使用
if (typeof module !== 'undefined' && module.exports) {
  module.exports = {
    validatePhotographyThemeColors,
    validateCSSVariables,
    validateComponentColors,
    validateColorContrast,
    PHOTOGRAPHY_THEME_COLORS
  };
}

// 如果在浏览器环境中直接运行
if (typeof window !== 'undefined') {
  // 等待DOM加载完成后执行验证
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', validatePhotographyThemeColors);
  } else {
    validatePhotographyThemeColors();
  }
}