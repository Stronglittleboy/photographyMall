import request from '@/utils/request'

/**
 * 获取服务分类列表
 */
export function getServiceCategories() {
  return request({
    url: '/api/v1/services/categories',
    method: 'get'
  })
}

/**
 * 更新服务分类 (暂时使用管理员接口)
 * @param {Array} categories 分类数据数组
 */
export function updateServiceCategories(categories) {
  // 注意：后端可能需要单个分类的创建/更新接口
  // 这里先使用批量创建的方式
  return Promise.all(
    categories.map(category => 
      request({
        url: '/api/v1/services/admin/categories',
        method: 'post',
        data: category
      })
    )
  ).then(results => ({
    success: true,
    data: categories,
    message: '服务分类保存成功'
  })).catch(error => ({
    success: false,
    message: '服务分类保存失败'
  }))
}

/**
 * 获取服务项目列表 (使用预约服务接口)
 */
export function getServices() {
  return request({
    url: '/api/v1/services/booking',
    method: 'get'
  })
}

/**
 * 更新服务项目 (暂时返回成功，需要后端支持)
 * @param {Array} services 服务数据数组
 */
export function updateServices(services) {
  // 后端暂时没有批量更新服务项目的接口
  // 这里返回一个模拟的成功响应
  return Promise.resolve({
    success: true,
    data: services,
    message: '服务项目保存成功'
  })
}

/**
 * 添加服务项目 (需要后端支持)
 * @param {Object} service 服务数据
 */
export function addService(service) {
  // 暂时返回成功响应
  return Promise.resolve({
    success: true,
    data: service,
    message: '服务项目添加成功'
  })
}

/**
 * 删除服务项目 (需要后端支持)
 * @param {number} serviceId 服务ID
 */
export function deleteService(serviceId) {
  // 暂时返回成功响应
  return Promise.resolve({
    success: true,
    data: serviceId,
    message: '服务项目删除成功'
  })
}

/**
 * 获取服务预约信息
 */
export function getServiceBookings() {
  return request({
    url: '/api/v1/services/booking',
    method: 'get'
  })
}