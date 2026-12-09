import request from '../utils/request'

// 发起同步秒杀
export function createSeckillOrder(activityProductId) {
  return request({
    url: '/orders/seckill',
    method: 'post',
    params: { activityProductId }
  })
}

// 发起异步秒杀
export function submitAsyncSeckillOrder(activityProductId) {
  return request({
    url: '/orders/seckill/async',
    method: 'post',
    params: { activityProductId }
  })
}

// 根据订单 ID 查询订单
export function getOrderById(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

// 根据订单编号查询订单
export function getOrderByNo(orderNo) {
  return request({
    url: `/orders/no/${orderNo}`,
    method: 'get'
  })
}

// 查询 MQ 消息处理状态
export function getMessageStatus(messageId) {
  return request({
    url: `/orders/message/${messageId}`,
    method: 'get'
  })
}

// 查询当前登录用户的全部订单
export function getMyOrders() {
  return request({
    url: '/orders/my',
    method: 'get'
  })
}

// 取消订单
export function cancelOrder(id) {
    return request({
        url: `/orders/${id}/cancel`,
        method: 'post'
    })
}