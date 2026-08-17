// src/store/index.js - 补充完整
import { defineStore } from 'pinia'
import { login, getUserInfo as fetchUserInfoApi } from '@/api/user'
import { setToken, removeToken, getToken, setUser, getUser } from '@/utils/auth'

function isValidJwt(token) {
  if (!token || typeof token !== 'string') return false
  const parts = token.split('.')
  return parts.length === 3 && parts[0].length > 0 && parts[1].length > 0 && parts[2].length > 0
}

function base64UrlDecode(str) {
  str = str.replace(/-/g, '+').replace(/_/g, '/')
  const padding = (4 - (str.length % 4)) % 4
  str += '='.repeat(padding)
  const latin1 = atob(str)
  const bytes = new Uint8Array(latin1.length)
  for (let i = 0; i < latin1.length; i++) {
    bytes[i] = latin1.charCodeAt(i)
  }
  return new TextDecoder('utf-8').decode(bytes)
}

function parseJwtUserId(token) {
  try {
    if (!isValidJwt(token)) {
      console.error('[JWT] token格式非法，长度:', token?.length, '前30字符:', token?.substring(0, 30))
      return null
    }
    const payload = token.split('.')[1]
    const decoded = JSON.parse(base64UrlDecode(payload))
    console.log('[JWT] 解析payload:', decoded)
    return decoded.userId || null
  } catch (e) {
    console.error('[JWT] 解析token失败:', e)
    return null
  }
}

function parseJwtPayload(token) {
  try {
    const payload = token.split('.')[1]
    return JSON.parse(base64UrlDecode(payload))
  } catch (e) {
    console.error('解析token payload失败:', e)
    return {}
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    userInfo: getUser(),
    tenantId: null,
    _userInfoLoaded: false
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.username || '',
    userId: (state) => state.userInfo?.id || null,
    userLevel: (state) => state.userInfo?.userLevel || 1,
    totalPoints: (state) => state.userInfo?.totalPoints || 0
  },
  
  actions: {
    async login(loginData) {
      try {
        const res = await login(loginData)
        if (res.code === 200) {
          this.token = res.data
          setToken(res.data)
          
          // 从token中解析userId，尝试获取用户信息（不阻塞登录流程）
          const userIdFromToken = parseJwtUserId(res.data)
          if (userIdFromToken) {
            try {
              console.log('[Store] 登录成功，准备获取用户详情，userId:', userIdFromToken, 'token前20字符:', res.data.substring(0, 20))
              const userRes = await fetchUserInfoApi(userIdFromToken)
              console.log('[Store] 获取用户详情API响应:', userRes)
              if (userRes && userRes.code === 200) {
                this.userInfo = userRes.data
                setUser(userRes.data)
                this.tenantId = userRes.data.tenantId
              } else {
                console.warn('登录时获取用户详情失败，使用token基础信息，响应:', userRes)
                const decoded = parseJwtPayload(res.data)
                const basicInfo = { id: userIdFromToken, username: decoded?.username || '' }
                this.userInfo = basicInfo
                setUser(basicInfo)
              }
            } catch (e) {
              console.warn('登录时获取用户信息失败，使用token基础信息:', e.message, e)
              const decoded = parseJwtPayload(res.data)
              const basicInfo = { id: userIdFromToken, username: decoded?.username || '' }
              this.userInfo = basicInfo
              setUser(basicInfo)
            }
          } else {
            // token解析不出userId，设置最小基础信息确保路由守卫不会卡住
            console.warn('登录时token无法解析userId，设置空userInfo')
            this.userInfo = { id: null, username: '' }
          }
          
          // 标记用户信息已加载
          this._userInfoLoaded = true
          return { success: true }
        }
        return { success: false, message: res.message }
      } catch (error) {
        console.error('登录失败:', error)
        return { success: false, message: error.message || '登录失败' }
      }
    },
    
    async getUserInfo() {
      try {
        // 先校验token格式
        if (this.token && !isValidJwt(this.token)) {
          console.warn('[Store] token格式非法，清除登录状态。token前50字符:', this.token.substring(0, 50))
          this.logout()
          return { code: 401, message: '登录信息已失效，请重新登录' }
        }
        
        // 始终优先从token解析userId，确保准确性
        let userId = null
        if (this.token) {
          userId = parseJwtUserId(this.token)
        }
        // 兜底：从state中的userInfo获取
        if (!userId) {
          userId = this.userId
        }
        
        console.log('[Store] getUserInfo - token存在:', !!this.token, '解析userId:', userId)
        
        if (!userId) {
          // 最后尝试从localStorage获取
          const user = getUser()
          console.log('[Store] localStorage中的user:', user)
          if (user && user.id) {
            this.userInfo = user
            this.tenantId = user.tenantId
            return { code: 200, data: user }
          }
          // 有token但无法获取userId，说明token损坏或localStorage数据不完整
          // 清除脏数据，需要重新登录
          console.warn('[Store] 有token但无法获取userId，清除登录状态，需要重新登录')
          this.logout()
          return { code: 401, message: '登录信息已失效，请重新登录' }
        }
        
        const res = await fetchUserInfoApi(userId)
        console.log('[Store] getUserInfo API响应:', res)
        if (res.code === 200) {
          this.userInfo = res.data
          setUser(res.data)
          this.tenantId = res.data.tenantId
          this._userInfoLoaded = true
          console.log('[Store] userInfo已更新:', res.data)
        } else {
          console.warn('[Store] getUserInfo API返回非200:', res)
          const decoded = parseJwtPayload(this.token)
          const basicInfo = { id: userId, username: decoded?.username || '' }
          this.userInfo = basicInfo
          setUser(basicInfo)
        }
        return res
      } catch (error) {
        console.error('[Store] 获取用户信息异常:', error)
        return { code: 500, message: '获取用户信息失败' }
      }
    },
    
    async checkLogin() {
    if (this.token) {
      await this.getUserInfo()
    }
  },
    
    logout() {
      this.token = null
      this.userInfo = null
      this.tenantId = null
      this._userInfoLoaded = false
      removeToken()
    }
  }
})
