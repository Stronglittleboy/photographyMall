import request from './request'

// 获取店铺信息
export const getShopInfo = () => {
  return request.get('/shop/info')
}

// 更新店铺信息
export const updateShopInfo = (data) => {
  return request.put('/shop/info', data)
}

// 获取轮播图列表
export const getShopImages = () => {
  return request.get('/shop/images')
}

// 上传轮播图
export const uploadShopImage = (data) => {
  return request.post('/shop/images', data, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除轮播图
export const deleteShopImage = (id) => {
  return request.delete(`/shop/images/${id}`)
}