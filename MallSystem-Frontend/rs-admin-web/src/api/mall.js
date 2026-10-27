import request from '@/utils/request'

/**
 * 管理端 - 商城商品管理 API
 */

// 商品分页
export const getItemPage = (params) => {
  return request({
    url: '/admin/mall/items/page',
    method: 'GET',
    params
  })
}

// 新增商品
export const addItem = (data) => {
  return request({
    url: '/admin/mall/items',
    method: 'POST',
    data
  })
}

// 修改商品
export const updateItem = (data) => {
  return request({
    url: '/admin/mall/items',
    method: 'PUT',
    data
  })
}

// 修改商品状态（上架/下架）
export const updateItemStatus = (id, status) => {
  return request({
    url: `/admin/mall/items/${id}/status`,
    method: 'PUT',
    params: { status }
  })
}

// 删除商品
export const deleteItem = (id) => {
  return request({
    url: `/admin/mall/items/${id}`,
    method: 'DELETE'
  })
}
