/**
 * SCSS 配置文件
 * SCSS Configuration File
 * 
 * 配置SCSS编译选项和路径
 */

const path = require('path');

module.exports = {
  // SCSS 编译选项
  sassOptions: {
    // 包含路径，用于 @import
    includePaths: [
      path.join(__dirname, 'base'),
      path.join(__dirname, 'components'),
      path.join(__dirname, 'utilities'),
      path.join(__dirname, 'pages'),
      path.join(__dirname, 'theme'),
      path.join(__dirname, '../node_modules')
    ],
    
    // 输出样式格式
    outputStyle: process.env.NODE_ENV === 'production' ? 'compressed' : 'expanded',
    
    // 生成源映射
    sourceMap: process.env.NODE_ENV !== 'production',
    
    // 源映射内容
    sourceMapContents: true,
    
    // 精确度
    precision: 6,
    
    // 缩进类型
    indentType: 'space',
    
    // 缩进宽度
    indentWidth: 2,
    
    // 行结束符
    linefeed: 'lf'
  },
  
  // 文件路径配置
  paths: {
    // 源文件目录
    src: path.join(__dirname),
    
    // 输出目录
    dest: path.join(__dirname, '../dist/css'),
    
    // 主入口文件
    main: path.join(__dirname, 'main.scss'),
    
    // 监听文件模式
    watch: [
      path.join(__dirname, '**/*.scss'),
      path.join(__dirname, '**/*.sass')
    ]
  },
  
  // PostCSS 配置
  postcss: {
    plugins: [
      // 自动添加浏览器前缀
      require('autoprefixer')({
        overrideBrowserslist: [
          '> 1%',
          'last 2 versions',
          'not dead',
          'iOS >= 9',
          'Android >= 4.4'
        ]
      }),
      
      // CSS 优化和压缩
      ...(process.env.NODE_ENV === 'production' ? [
        require('cssnano')({
          preset: ['default', {
            // 保留重要注释
            discardComments: {
              removeAll: false
            },
            // 优化字体权重
            minifyFontValues: true,
            // 优化渐变
            minifyGradients: true,
            // 合并规则
            mergeRules: true,
            // 优化选择器
            minifySelectors: true
          }]
        })
      ] : [])
    ]
  },
  
  // 开发服务器配置
  devServer: {
    // 热重载
    hot: true,
    
    // 监听文件变化
    watchFiles: [
      path.join(__dirname, '**/*.scss'),
      path.join(__dirname, '**/*.sass')
    ],
    
    // 静态文件目录
    static: {
      directory: path.join(__dirname, '../dist')
    }
  },
  
  // 构建优化
  optimization: {
    // 提取公共CSS
    splitChunks: {
      cacheGroups: {
        styles: {
          name: 'styles',
          type: 'css/mini-extract',
          chunks: 'all',
          enforce: true
        }
      }
    }
  },
  
  // 别名配置
  alias: {
    '@base': path.join(__dirname, 'base'),
    '@components': path.join(__dirname, 'components'),
    '@utilities': path.join(__dirname, 'utilities'),
    '@pages': path.join(__dirname, 'pages'),
    '@theme': path.join(__dirname, 'theme')
  },
  
  // 全局变量注入
  globalVars: {
    // 注入到所有SCSS文件的变量
    data: `
      @import "base/functions";
      @import "base/variables";
      @import "base/mixins";
    `
  },
  
  // 文件命名规范
  naming: {
    // CSS类命名规范 (BEM)
    bem: {
      block: '[a-z][a-z0-9-]*',
      element: '__[a-z][a-z0-9-]*',
      modifier: '--[a-z][a-z0-9-]*'
    },
    
    // 文件命名规范
    files: {
      // 组件文件以下划线开头
      component: '_*.scss',
      // 页面文件不以下划线开头
      page: '*.scss',
      // 工具类文件以下划线开头
      utility: '_*.scss'
    }
  },
  
  // 代码质量检查
  linting: {
    // Stylelint 配置
    stylelint: {
      extends: [
        'stylelint-config-standard-scss',
        'stylelint-config-prettier-scss'
      ],
      rules: {
        // SCSS 特定规则
        'scss/at-import-partial-extension': 'never',
        'scss/at-import-no-partial-leading-underscore': true,
        'scss/at-function-pattern': '^[a-z][a-z0-9-]*$',
        'scss/at-mixin-pattern': '^[a-z][a-z0-9-]*$',
        'scss/dollar-variable-pattern': '^[a-z][a-z0-9-]*$',
        'scss/percent-placeholder-pattern': '^[a-z][a-z0-9-]*$',
        
        // 通用规则
        'selector-class-pattern': '^[a-z][a-z0-9-]*(__[a-z][a-z0-9-]*)?(--[a-z][a-z0-9-]*)?$',
        'custom-property-pattern': '^[a-z][a-z0-9-]*$',
        'keyframes-name-pattern': '^[a-z][a-z0-9-]*$',
        
        // 禁用某些规则
        'no-descending-specificity': null,
        'declaration-empty-line-before': null
      }
    }
  }
};