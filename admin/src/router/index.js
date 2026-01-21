import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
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
        path: 'test-refresh',
        name: 'TestRefresh',
        component: () => import('@/views/TestRefresh.vue'),
        meta: { title: '刷新测试', icon: 'Refresh' }
      },
      {
        path: 'style-guide',
        name: 'StyleGuide',
        component: () => import('@/views/StyleGuide.vue'),
        meta: { title: '样式指南', icon: 'Brush' }
      }
    ]
  },
  // 小程序页面内容管理模块
  {
    path: '/content-management',
    component: Layout,
    redirect: '/content-management/shop-info',
    meta: { title: '小程序页面内容管理', icon: 'MobilePhone' },
    children: [
      {
        path: 'shop-info',
        name: 'ContentShopInfo',
        component: () => import('@/views/content-management/ShopInfo.vue'),
        meta: { title: '店铺信息', icon: 'Shop' }
      },
      {
        path: 'service-categories',
        name: 'ContentServiceCategories',
        component: () => import('@/views/content-management/ServiceCategories.vue'),
        meta: { title: '服务分类', icon: 'Menu' }
      },
      {
        path: 'services',
        name: 'ContentServices',
        component: () => import('@/views/content-management/Services.vue'),
        meta: { title: '服务项目', icon: 'Goods' }
      },
      {
        path: 'discounts',
        name: 'ContentDiscounts',
        component: () => import('@/views/content-management/Discounts.vue'),
        meta: { title: '优惠活动', icon: 'PriceTag' }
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
  const authStore = useAuthStore()
  
  // 初始化认证状态
  if (!authStore.isLoggedIn) {
    authStore.initAuth()
  }
  
  // 如果访问登录页
  if (to.path === '/login') {
    if (authStore.isAuthenticated) {
      // 已登录，重定向到首页
      next('/')
    } else {
      // 未登录，允许访问登录页
      next()
    }
    return
  }
  
  // 访问其他页面，检查是否已登录
  if (authStore.isAuthenticated) {
    // 已登录，允许访问
    next()
  } else {
    // 未登录，清除可能存在的无效Token并重定向到登录页
    authStore.clearAuth()
    next('/login')
  }
})

export default router