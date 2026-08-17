// src/api/coupon.js - 补充完整
import request from '@/utils/request'

// 优惠券管理API
const COUPON_API = '/coupon-service/api/coupon'

// 生成优惠券
export function generateCoupon(data) {
  return request({
    url: `${COUPON_API}/generate`,
    method: 'post',
    data
  })
}

// 领取优惠券
export function receiveCoupon(couponId, userId) {
  return request({
    url: `${COUPON_API}/receive`,
    method: 'post',
    params: { couponId, userId }
  })
}

// 核销优惠券
export function useCoupon(userCouponId, orderId) {
  return request({
    url: `${COUPON_API}/use`,
    method: 'post',
    params: { userCouponId, orderId }
  })
}

// 查询用户优惠券列表
export function getUserCoupons(userId, status, page) {
  return request({
    url: `${COUPON_API}/user/${userId}`,
    method: 'get',
    params: { 
      status, 
      current: page.current, 
      size: page.size 
    }
  })
}

// 获取所有优惠券列表（管理端）
export function listCoupons(page, params) {
  return request({
    url: `${COUPON_API}/list`,
    method: 'post',
    data: {
      current: page.current,
      size: page.size,
      ...params
    }
  })
}

// 获取优惠券详情
export function getCoupon(id) {
  return request({
    url: `${COUPON_API}/${id}`,
    method: 'get'
  })
}

// 更新优惠券状态
export function updateCouponStatus(id, status) {
  return request({
    url: `${COUPON_API}/status`,
    method: 'put',
    params: { id, status }
  })
}