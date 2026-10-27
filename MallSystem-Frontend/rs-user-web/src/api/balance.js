import request from '@/utils/request.js'

/**
 * 余额管理相关 API（单位：分，前端展示时除以 100 转为元）
 */

// 获取余额信息
export const getBalanceInfo = () => {
  return request({
    url: '/customer/balance/info',
    method: 'GET'
  })
}

// 获取余额明细
export const getBalanceHistory = (params) => {
  return request({
    url: '/customer/balance/history',
    method: 'GET',
    params
  })
}
