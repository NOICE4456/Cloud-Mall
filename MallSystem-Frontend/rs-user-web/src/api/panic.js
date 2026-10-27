import request from '@/utils/request.js'

/**
 * 抢购 / 购物商城相关 API
 */

// 抢购商品列表（is_panic=1）
export const getPanicList = (params) => {
  return request({
    url: '/customer/mall/items/panic',
    method: 'GET',
    params
  })
}

// 商品列表（购物商城）
export const getProductList = (params) => {
  return request({
    url: '/customer/mall/items',
    method: 'GET',
    params
  })
}

// 商品分类
export const getCategoryList = () => {
  return request({
    url: '/customer/mall/items/categories',
    method: 'GET'
  })
}

// 搜索商品
export const searchProducts = (params) => {
  return request({
    url: '/customer/mall/items/search',
    method: 'GET',
    params
  })
}

// 商品详情
export const getProductDetail = (itemId) => {
  return request({
    url: `/customer/mall/items/${itemId}`,
    method: 'GET'
  })
}

// 购买商品（余额模拟支付）
export const purchase = (data) => {
  return request({
    url: '/customer/mall/exchange',
    method: 'POST',
    data
  })
}

// 商城订单列表
export const getMallOrders = (params) => {
  return request({
    url: '/customer/mall/orders',
    method: 'GET',
    params
  })
}
