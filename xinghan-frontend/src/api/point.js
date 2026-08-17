// src/api/point.js - 补充完整
import request from '@/utils/request'

// 积分管理API
const POINT_API = '/point-service/api/point'

// 增加积分
export function addPoints(userId, points, businessType, businessId) {
  return request({
    url: `${POINT_API}/add`,
    method: 'post',
    params: { userId, points, businessType, businessId }
  })
}

// 扣减积分
export function deductPoints(userId, points, businessType, businessId) {
  return request({
    url: `${POINT_API}/deduct`,
    method: 'post',
    params: { userId, points, businessType, businessId }
  })
}

// 查询积分流水
export function getPointRecords(userId, pointType, page) {
  return request({
    url: `${POINT_API}/records/${userId}`,
    method: 'get',
    params: { 
      pointType, 
      current: page.current, 
      size: page.size 
    }
  })
}

// 获取积分统计
export function getPointStatistics(userId) {
  return request({
    url: `${POINT_API}/statistics/${userId}`,
    method: 'get'
  })
}