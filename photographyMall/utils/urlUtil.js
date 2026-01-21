/**
 * 小程序URL工具类
 * 处理图片URL和其他资源URL
 * 
 * @author Kiro
 * @since 2026-01-06
 */

// 配置不同环境的API基础URL
const API_CONFIG = {
  // 开发环境
  development: 'http://localhost:8080',
  // 生产环境
  production: 'https://wangliang.dns.army:16671'
}

/**
 * 获取当前环境的API基础URL
 */
function getApiBaseUrl() {
  // 小红书小程序环境判断
  const accountInfo = xhs.getAccountInfoSync()
  const envVersion = accountInfo.miniProgram.envVersion
  
  // envVersion: 'develop' | 'trial' | 'release'
  if (envVersion === 'release') {
    return API_CONFIG.production
  } else {
    return API_CONFIG.development
  }
}

/**
 * 处理图片URL
 * 如果后端返回的是完整URL，直接使用
 * 如果是相对路径，则拼接完整URL
 * 
 * @param {string} imageUrl 图片URL
 * @returns {string} 完整的图片URL
 */
function processImageUrl(imageUrl) {
  if (!imageUrl) {
    console.warn('图片URL为空')
    return ''
  }
  
  // 如果已经是完整URL，直接返回
  if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
    return imageUrl
  }
  
  // 如果是相对路径，拼接完整URL（兼容旧数据）
  const baseUrl = getApiBaseUrl()
  const fullUrl = baseUrl + (imageUrl.startsWith('/') ? imageUrl : '/' + imageUrl)
  
  console.log('处理图片URL:', imageUrl, '->', fullUrl)
  return fullUrl
}

/**
 * 批量处理图片URL列表
 * 
 * @param {Array<string>} imageUrls 图片URL列表
 * @returns {Array<string>} 处理后的完整URL列表
 */
function processImageUrls(imageUrls) {
  if (!Array.isArray(imageUrls)) {
    console.warn('图片URL列表格式错误')
    return []
  }
  
  return imageUrls.map(url => processImageUrl(url))
}

/**
 * 构建API请求URL
 * 
 * @param {string} path API路径
 * @returns {string} 完整的API URL
 */
function buildApiUrl(path) {
  const baseUrl = getApiBaseUrl()
  return baseUrl + (path.startsWith('/') ? path : '/' + path)
}

/**
 * 获取占位符图片URL
 * 
 * @returns {string} 占位符图片URL
 */
function getPlaceholderImageUrl() {
  return buildApiUrl('/api/v1/files/placeholder/view')
}

module.exports = {
  getApiBaseUrl,
  processImageUrl,
  processImageUrls,
  buildApiUrl,
  getPlaceholderImageUrl
}