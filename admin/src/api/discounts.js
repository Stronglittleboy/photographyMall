import request from '@/utils/request'

/**
 * 获取优惠活动列表
 */
export function getDiscounts() {
  return request({
    url: '/api/v1/services/discounts',
    method: 'get'
  })
}

/**
 * 更新优惠活动 (暂时使用单个创建接口)
 * @param {Array} discounts 优惠活动数据数组
 */
export function updateDiscounts(discounts) {
  // 注意：后端可能需要单个优惠活动的创建/更新接口
  // 这里先使用批量创建的方式
  return Promise.all(
    discounts.map(discount => 
      request({
        url: '/api/v1/services/admin/discounts',
        method: 'post',
        data: discount
      })
    )
  ).then(results => ({
    success: true,
    data: discounts,
    message: '优惠活动保存成功'
  })).catch(error => ({
    success: false,
    message: '优惠活动保存失败'
  }))
}

/**
 * 添加优惠活动
 * @param {Object} discount 优惠活动数据
 */
export function addDiscount(discount) {
  return request({
    url: '/api/v1/services/admin/discounts',
    method: 'post',
    data: discount
  })
}

/**
 * 删除优惠活动
 * @param {number} discountId 优惠活动ID
 */
export function deleteDiscount(discountId) {
  return request({
    url: `/api/v1/services/admin/discounts/${discountId}`,
    method: 'delete'
  })
}

/**
 * 启用/禁用优惠活动
 * @param {number} discountId 优惠活动ID
 * @param {boolean} enabled 是否启用
 */
export function toggleDiscountStatus(discountId, enabled) {
  return request({
    url: `/api/v1/services/admin/discounts/${discountId}/status`,
    method: 'put',
    params: { isActive: enabled }
  })
}