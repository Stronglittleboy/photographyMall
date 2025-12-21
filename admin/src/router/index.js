import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据概览', icon: 'DataAnalysis' }
      },
      {
        path: 'style-guide',
        name: 'StyleGuide',
        component: () => import('@/views/StyleGuide.vue'),
        meta: { title: '样式指南', icon: 'Brush' }
      }
    ]
  },
  {
    path: '/shop',
    component: Layout,
    redirect: '/shop/info',
    meta: { title: '店铺管理', icon: 'Shop' },
    children: [
      {
        path: 'info',
        name: 'ShopInfo',
        component: () => import('@/views/shop/Info.vue'),
        meta: { title: '店铺信息', icon: 'InfoFilled' }
      },
      {
        path: 'images',
        name: 'ShopImages',
        component: () => import('@/views/shop/Images.vue'),
        meta: { title: '轮播图管理', icon: 'Picture' }
      }
    ]
  },
  {
    path: '/services',
    component: Layout,
    redirect: '/services/categories',
    meta: { title: '服务管理', icon: 'Grid' },
    children: [
      {
        path: 'categories',
        name: 'ServiceCategories',
        component: () => import('@/views/services/Categories.vue'),
        meta: { title: '服务分类', icon: 'Menu' }
      },
      {
        path: 'items',
        name: 'ServiceItems',
        component: () => import('@/views/services/Items.vue'),
        meta: { title: '服务项目', icon: 'List' }
      },
      {
        path: 'discounts',
        name: 'ServiceDiscounts',
        component: () => import('@/views/services/Discounts.vue'),
        meta: { title: '优惠活动', icon: 'Discount' }
      }
    ]
  },
  {
    path: '/orders',
    component: Layout,
    redirect: '/orders/list',
    meta: { title: '订单管理', icon: 'Document' },
    children: [
      {
        path: 'list',
        name: 'OrderList',
        component: () => import('@/views/orders/List.vue'),
        meta: { title: '订单列表', icon: 'List' }
      }
    ]
  },
  {
    path: '/appointments',
    component: Layout,
    redirect: '/appointments/list',
    meta: { title: '预约管理', icon: 'Calendar' },
    children: [
      {
        path: 'list',
        name: 'AppointmentList',
        component: () => import('@/views/appointments/List.vue'),
        meta: { title: '预约列表', icon: 'List' }
      }
    ]
  },
  {
    path: '/feedback',
    component: Layout,
    redirect: '/feedback/list',
    meta: { title: '反馈管理', icon: 'ChatDotRound' },
    children: [
      {
        path: 'list',
        name: 'FeedbackList',
        component: () => import('@/views/feedback/List.vue'),
        meta: { title: '反馈列表', icon: 'List' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory('/admin/'),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const accessToken = localStorage.getItem('admin_access_token')
  const refreshToken = localStorage.getItem('admin_refresh_token')
  
  // 如果访问登录页
  if (to.path === '/login') {
    if (accessToken && refreshToken) {
      // 已登录，重定向到首页
      next('/')
    } else {
      // 未登录，允许访问登录页
      next()
    }
    return
  }
  
  // 访问其他页面，检查是否已登录
  if (accessToken && refreshToken) {
    // 已登录，允许访问
    next()
  } else {
    // 未登录，清除可能存在的无效Token并重定向到登录页
    localStorage.removeItem('admin_access_token')
    localStorage.removeItem('admin_refresh_token')
    localStorage.removeItem('admin_user_info')
    next('/login')
  }
})

export default router