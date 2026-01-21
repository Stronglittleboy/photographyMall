import request from '@/utils/request'

/**
 * 地理编码API
 */

/**
 * 地址转坐标
 * @param {string} address 地址
 * @returns {Promise} 地理编码结果
 */
export function addressToLocation(address) {
  return request({
    url: '/api/v1/geocoding/address-to-location',
    method: 'get',
    params: { address }
  })
}

/**
 * 坐标转地址
 * @param {number} longitude 经度
 * @param {number} latitude 纬度
 * @returns {Promise} 逆地理编码结果
 */
export function locationToAddress(longitude, latitude) {
  return request({
    url: '/api/v1/geocoding/location-to-address',
    method: 'get',
    params: { longitude, latitude }
  })
}