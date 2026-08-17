// src/api/activity.js - 补充完整
import request from '@/utils/request'

// 活动管理API
const ACTIVITY_API = '/activity-service/api/activity'

// 创建活动
export function createActivity(data) {
  return request({
    url: `${ACTIVITY_API}/create`,
    method: 'post',
    data
  })
}

// 更新活动
export function updateActivity(data) {
  return request({
    url: `${ACTIVITY_API}/update`,
    method: 'put',
    data
  })
}

// 获取活动详情
export function getActivity(id) {
  return request({
    url: `${ACTIVITY_API}/${id}`,
    method: 'get'
  })
}

// 分页查询活动列表
export function listActivities(page, params) {
  return request({
    url: `${ACTIVITY_API}/list`,
    method: 'post',
    data: {
      current: page.current,
      size: page.size,
      ...params
    }
  })
}

// 更新活动状态
export function updateActivityStatus(id, status) {
  return request({
    url: `${ACTIVITY_API}/status`,
    method: 'put',
    params: { id, status }
  })
}

// 扣减活动库存
export function deductActivityStock(activityId, count) {
  return request({
    url: `${ACTIVITY_API}/deductStock`,
    method: 'post',
    params: { activityId, count }
  })
}

// 恢复活动库存
export function restoreActivityStock(activityId, count) {
  return request({
    url: `${ACTIVITY_API}/restoreStock`,
    method: 'post',
    params: { activityId, count }
  })
}