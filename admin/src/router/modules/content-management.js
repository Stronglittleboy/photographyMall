import Layout from '@/layout'

const contentManagementRouter = {
  path: '/content-management',
  component: Layout,
  redirect: '/content-management/shop-info',
  name: 'ContentManagement',
  meta: {
    title: '小程序页面内容管理',
    icon: 'el-icon-mobile-phone',
    roles: ['admin']
  },
  children: [
    {
      path: 'shop-info',
      component: () => import('@/views/content-management/ShopInfo'),
      name: 'ShopInfo',
      meta: {
        title: '店铺信息',
        icon: 'el-icon-shop',
        noCache: true
      }
    },
    {
      path: 'service-categories',
      component: () => import('@/views/content-management/ServiceCategories'),
      name: 'ServiceCategories',
      meta: {
        title: '服务分类',
        icon: 'el-icon-menu',
        noCache: true
      }
    },
    {
      path: 'service-items',
      component: () => import('@/views/content-management/ServiceItems'),
      name: 'ServiceItems',
      meta: {
        title: '服务项目',
        icon: 'el-icon-goods',
        noCache: true
      }
    },
    {
      path: 'discounts',
      component: () => import('@/views/content-management/Discounts'),
      name: 'Discounts',
      meta: {
        title: '优惠活动',
        icon: 'el-icon-price-tag',
        noCache: true
      }
    }
  ]
}

export default contentManagementRouter