// src/utils/auth.js - 补充完整
const TOKEN_KEY = 'xinghan_token'
const USER_KEY = 'xinghan_user'
const TENANT_KEY = 'xinghan_tenant'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(TENANT_KEY)
}

export function getUser() {
  const userStr = localStorage.getItem(USER_KEY)
  return userStr ? JSON.parse(userStr) : null
}

export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function getTenantId() {
  return localStorage.getItem(TENANT_KEY)
}

export function setTenantId(tenantId) {
  localStorage.setItem(TENANT_KEY, tenantId)
}