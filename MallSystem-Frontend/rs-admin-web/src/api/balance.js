import request from '@/utils/request'

/**
 * 管理端 - 用户余额管理 API
 */

// 调整指定用户余额（amount 正数增加、负数减少，单位分）
export const adjustBalance = (data) => {
  return request({
    url: '/admin/balance/adjust',
    method: 'POST',
    data
  })
}
