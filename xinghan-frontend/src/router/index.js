import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页概览' }
      },
      {
        path: 'activities',
        name: 'ActivityList',
        component: () => import('@/views/activity/ActivityList.vue'),
        meta: { title: '活动管理' }
      },
      {
        path: 'activities/create',
        name: 'ActivityCreate',
        component: () => import('@/views/activity/ActivityCreate.vue'),
        meta: { title: '创建活动' }
      },
      {
        path: 'activities/:id',
        name: 'ActivityDetail',
        component: () => import('@/views/activity/ActivityDetail.vue'),
        meta: { title: '活动详情' }
      },
      {
        path: 'coupons',
        name: 'CouponList',
        component: () => import('@/views/coupon/CouponList.vue'),
        meta: { title: '优惠券管理' }
      },
      {
        path: 'coupons/create',
        name: 'CouponCreate',
        component: () => import('@/views/coupon/CouponCreate.vue'),
        meta: { title: '创建优惠券' }
      },
      {
        path: 'user-coupons',
        name: 'UserCouponList',
        component: () => import('@/views/coupon/UserCouponList.vue'),
        meta: { title: '用户优惠券' }
      },
      {
        path: 'users',
        name: 'UserList',
        component: () => import('@/views/user/UserList.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/UserProfile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/')
  } else if (userStore.isLoggedIn && !userStore.userId && !userStore._userInfoLoaded) {
    try {
      await userStore.getUserInfo()
    } catch (e) {
      console.warn('获取用户信息失败:', e.message)
    }
    userStore._userInfoLoaded = true
    if (!userStore.isLoggedIn) {
      next('/login')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router