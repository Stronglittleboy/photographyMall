import request from '@/utils/request'

/**
 * 获取店铺信息
 */
export function getShopInfo() {
  return request({
    url: '/api/v1/shop/info',
    method: 'get'
  })
}

/**
 * 更新店铺信息
 * @param {Object} data 店铺信息数据
 */
export function updateShopInfo(data) {
  return request({
    url: '/api/v1/shop/info',
    method: 'put',
    data
  })
}

/**
 * 上传文件
 * @param {FormData} formData 文件数据
 */
export function uploadFile(formData) {
  return request({
    url: '/api/v1/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 添加轮播图片
 * @param {string} imageUrl 图片URL
 */
export function addCarouselImage(imageUrl) {
  return request({
    url: '/api/v1/shop/carousel/add',
    method: 'post',
    data: { imageUrl }
  })
}

/**
 * 删除轮播图片
 * @param {string} imageUrl 图片URL
 */
export function deleteCarouselImage(imageUrl) {
  return request({
    url: '/api/v1/shop/carousel/delete',
    method: 'delete',
    params: { imageUrl }
  })
}

/**
 * 更新轮播图顺序
 * @param {Array} images 图片URL数组
 */
export function updateCarouselOrder(images) {
  return request({
    url: '/api/v1/shop/carousel/order',
    method: 'put',
    data: { images }
  })
}

/**
 * 更新店铺地理位置
 * @param {Object} location 位置信息 {latitude, longitude, address}
 */
export function updateShopLocation(location) {
  return request({
    url: '/api/v1/shop/location',
    method: 'put',
    data: location
  })
}

/**
 * 更新店铺公告和营业时间
 * @param {Object} data 公告和营业时间数据
 */
export function updateNoticeAndHours(data) {
  return request({
    url: '/api/v1/shop/notice-hours',
    method: 'put',
    data
  })
}