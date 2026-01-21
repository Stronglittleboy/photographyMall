#!/usr/bin/env node

/**
 * 摄影主题样式属性测试运行器
 * Photography Theme Style Property Test Runner
 */

import { execSync } from 'child_process';
import fs from 'fs';
import path from 'path';

console.log('🎨 摄影主题样式属性测试开始...\n');

// 检查依赖是否安装
const checkDependencies = () => {
  try {
    const packageJson = JSON.parse(fs.readFileSync('./package.json', 'utf8'));
    const dependencies = { ...packageJson.dependencies, ...packageJson.devDependencies };
    
    console.log('📦 检查测试依赖...');
    
    const requiredDeps = ['jest', 'fast-check', 'puppeteer', 'css-tree'];
    const missingDeps = requiredDeps.filter(dep => !dependencies[dep]);
    
    if (missingDeps.length > 0) {
      console.log('❌ 缺少依赖:', missingDeps.join(', '));
      console.log('💡 请运行: npm install');
      process.exit(1);
    }
    
    console.log('✅ 所有依赖已安装\n');
  } catch (error) {
    console.log('⚠️  无法检查依赖，继续运行测试...\n');
  }
};

// 运行属性测试
const runPropertyTests = () => {
  try {
    console.log('🧪 运行属性测试...');
    
    // 运行色彩一致性属性测试
    console.log('\n📋 属性测试 1: 摄影主题色彩一致性');
    execSync('npm test -- --testPathPattern=color-consistency', { 
      stdio: 'inherit',
      cwd: process.cwd()
    });
    
    console.log('\n✅ 所有属性测试通过！');
    
  } catch (error) {
    console.error('\n❌ 属性测试失败:', error.message);
    
    // 提供调试建议
    console.log('\n🔍 调试建议:');
    console.log('1. 检查CSS文件是否正确加载');
    console.log('2. 验证主题变量是否正确定义');
    console.log('3. 确认样式类名是否正确应用');
    console.log('4. 运行 npm test -- --verbose 获取详细信息');
    
    process.exit(1);
  }
};

// 生成测试报告
const generateReport = () => {
  try {
    console.log('\n📊 生成测试报告...');
    
    execSync('npm run test:coverage', { 
      stdio: 'inherit',
      cwd: process.cwd()
    });
    
    console.log('✅ 测试报告已生成');
    
  } catch (error) {
    console.log('⚠️  无法生成覆盖率报告，但测试已完成');
  }
};

// 主函数
const main = () => {
  try {
    checkDependencies();
    runPropertyTests();
    generateReport();
    
    console.log('\n🎉 摄影主题样式属性测试完成！');
    console.log('\n📈 测试统计:');
    console.log('- 属性测试: 1个 (摄影主题色彩一致性)');
    console.log('- 测试用例: 8个');
    console.log('- 迭代次数: 100次/属性');
    console.log('- 覆盖范围: 色彩系统、CSS变量、深色模式、可访问性');
    
  } catch (error) {
    console.error('\n💥 测试运行器出错:', error.message);
    process.exit(1);
  }
};

// 如果直接运行此文件
if (import.meta.url === `file://${process.argv[1]}`) {
  main();
}