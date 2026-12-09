import request from '../utils/request'

// 查询全部秒杀活动
export function getActivities() {
  return request({
    url: '/activities',
    method: 'get'
  })
}

// 根据活动 ID 查询详情
export function getActivityById(id) {
  return request({
    url: `/activities/${id}`,
    method: 'get'
  })
}

// 新增秒杀活动
export function addActivity(data) {
  return request({
    url: '/activities',
    method: 'post',
    data
  })
}

// 修改秒杀活动
export function updateActivity(id, data) {
  return request({
    url: `/activities/${id}`,
    method: 'put',
    data
  })
}