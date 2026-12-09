import request from '../utils/request'

// 查询所有活动商品关联
export function getActivityProducts() {
  return request({
    url: '/activity-products',
    method: 'get'
  })
}

// 根据 ID 查询活动商品关联
export function getActivityProductById(id) {
  return request({
    url: `/activity-products/${id}`,
    method: 'get'
  })
}

// 新增活动商品关联
export function addActivityProduct(data) {
  return request({
    url: '/activity-products',
    method: 'post',
    data
  })
}

// 修改活动商品秒杀价格
export function updateActivityProductPrice(id, seckillPrice) {
  return request({
    url: `/activity-products/${id}`,
    method: 'put',
    data: {
      seckillPrice
    }
  })
}