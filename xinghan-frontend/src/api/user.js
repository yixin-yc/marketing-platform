// src/api/user.js - 补充完整
import request from '@/utils/request'

// 用户管理API
const USER_API = '/user-service/api/user'

// 用户登录
export function login(data) {
  return request({
    url: `${USER_API}/login`,
    method: 'post',
    data
  })
}

// 用户注册
export function register(data) {
  return request({
    url: `${USER_API}/register`,
    method: 'post',
    data
  })
}

// 获取用户信息
export function getUserInfo(userId) {
  return request({
    url: `${USER_API}/info`,
    method: 'get',
    params: { userId }
  })
}

// 更新用户信息
export function updateUser(data) {
  return request({
    url: `${USER_API}/update`,
    method: 'put',
    data
  })
}

// 增加积分
export function addPoints(userId, points, businessType) {
  return request({
    url: `${USER_API}/points/add`,
    method: 'post',
    params: { userId, points }
  })
}

// 扣减积分
export function deductPoints(userId, points) {
  return request({
    url: `${USER_API}/points/deduct`,
    method: 'post',
    params: { userId, points }
  })
}

// 分页查询用户列表
export function listUsers(page, params) {
  return request({
    url: `${USER_API}/list`,
    method: 'post',
    data: {
      current: page.current,
      size: page.size,
      ...params
    }
  })
}

// 禁用/启用用户
export function updateUserStatus(userId, status) {
  return request({
    url: `${USER_API}/status`,
    method: 'put',
    params: { userId, status }
  })
}