// 引入URL工具类
const urlUtil = require('../../utils/urlUtil')

Page({
  data: {
    // 店铺信息
    shopInfo: {},
    
    // 轮播图相关
    bannerImages: [],
    currentBanner: 0,
    bannerLoading: true,
    bannerError: false,
    
    // Tab相关
    tabs: [
      { name: '优惠折扣' },
      { name: '商品分类' },
      { name: '预约服务' },
      { name: '商家信息' }
    ],
    currentTab: 0,
    
    // 内容数据
    discounts: [],
    categories: [],
    bookingServices: [],
    merchantInfo: {},
    
    // 页面状态
    loading: true
  },

  onLoad() {
    console.log('页面加载开始')
    this.loadShopInfo()
    this.loadTabContent()
  },

  /**
   * 加载店铺信息
   */
  async loadShopInfo() {
    try {
      this.setData({
        bannerLoading: true,
        bannerError: false
      })

      // 构建API请求URL
      const apiUrl = urlUtil.buildApiUrl('/api/v1/shop/info')
      console.log('请求店铺信息URL:', apiUrl)
      
      const res = await this.requestApi(apiUrl)
      
      if (res.success && res.data) {
        const shopData = res.data
        
        // 后端已经返回完整URL，直接使用
        console.log('店铺信息加载成功:', shopData)
        console.log('轮播图片URL:', shopData.images)
        console.log('bannerImages数组长度:', shopData.images ? shopData.images.length : 0)
        
        this.setData({
          shopInfo: shopData,
          bannerImages: shopData.images || [],
          bannerLoading: false,
          bannerError: false,
          loading: false
        }, () => {
          console.log('setData完成后的状态:')
          console.log('  bannerImages:', this.data.bannerImages)
          console.log('  bannerLoading:', this.data.bannerLoading)
          console.log('  bannerError:', this.data.bannerError)
        })
        
        // 如果没有轮播图，显示错误状态
        if (!shopData.images || shopData.images.length === 0) {
          this.setData({
            bannerError: true,
            bannerLoading: false
          })
        }
        
      } else {
        throw new Error(res.message || '获取店铺信息失败')
      }
      
    } catch (error) {
      console.error('加载店铺信息失败:', error)
      
      this.setData({
        bannerError: true,
        bannerLoading: false,
        loading: false,
        shopInfo: {
          name: '蔓莎公主摄影工作室',
          address: '加载失败，请重试',
          tags: ['摄影', '写真', '婚纱'],
          parking: '免费停车',
          guide: '请联系客服获取详细地址',
          notice: '系统维护中，部分功能可能受影响'
        }
      })
      
      xhs.showToast({
        title: '加载失败，请重试',
        icon: 'none'
      })
    }
  },

  /**
   * 加载Tab内容数据
   */
  async loadTabContent() {
    try {
      // 这里可以并行加载各个Tab的数据
      // 暂时使用模拟数据
      this.setData({
        discounts: [
          {
            id: 1,
            title: '新客专享套餐',
            image: urlUtil.getPlaceholderImageUrl(),
            validTime: '周一至周五 9:00-18:00',
            originalPrice: 1299,
            discountPrice: 899,
            discountRate: '7折优惠'
          }
        ],
        categories: [
          {
            id: 1,
            name: '个人写真',
            image: urlUtil.getPlaceholderImageUrl(),
            description: '专业个人写真拍摄',
            price: '￥599起'
          }
        ],
        bookingServices: [
          {
            id: 1,
            title: '个人写真预约',
            image: urlUtil.getPlaceholderImageUrl(),
            description: '专业摄影师一对一服务',
            durationText: '拍摄时长2-3小时',
            validTime: '周一至周日 9:00-21:00',
            priceText: '￥599起',
            highlights: ['专业摄影师', '精修20张']
          }
        ],
        merchantInfo: {
          about: '蔓莎公主摄影工作室专注于高端摄影服务，拥有专业的摄影团队和先进的设备。',
          news: [
            {
              id: 1,
              title: '新年特惠活动开始啦！',
              image: urlUtil.getPlaceholderImageUrl(),
              time: '2024-01-01'
            }
          ]
        }
      })
    } catch (error) {
      console.error('加载Tab内容失败:', error)
    }
  },

  /**
   * 封装API请求
   */
  requestApi(url) {
    return new Promise((resolve, reject) => {
      xhs.request({
        url: url,
        method: 'GET',
        header: {
          'Content-Type': 'application/json'
        },
        timeout: 10000, // 10秒超时
        success: (res) => {
          console.log('API响应:', res)
          if (res.statusCode === 200) {
            resolve(res.data)
          } else {
            reject(new Error(`HTTP ${res.statusCode}: ${res.data?.message || '请求失败'}`))
          }
        },
        fail: (error) => {
          console.error('API请求失败:', error)
          reject(error)
        }
      })
    })
  },

  /**
   * 轮播图切换事件
   */
  onBannerChange(e) {
    const { current } = e.detail
    this.setData({
      currentBanner: current
    })
  },

  /**
   * 轮播图片加载成功
   */
  onBannerImageLoad(e) {
    const { index } = e.currentTarget.dataset
    console.log(`轮播图片 ${index} 加载成功`)
  },

  /**
   * 轮播图片加载失败
   */
  onBannerImageError(e) {
    const { index } = e.currentTarget.dataset
    console.error(`轮播图片 ${index} 加载失败:`, e.detail)
    
    // 可以在这里替换为占位符图片
    const bannerImages = [...this.data.bannerImages]
    bannerImages[index] = urlUtil.getPlaceholderImageUrl()
    
    this.setData({
      bannerImages
    })
  },

  /**
   * 轮播图片点击事件
   */
  onBannerImageTap(e) {
    const { index } = e.currentTarget.dataset
    const images = this.data.bannerImages
    
    if (images && images.length > 0) {
      xhs.previewImage({
        current: images[index],
        urls: images
      })
    }
  },

  /**
   * 指示器点击事件
   */
  onDotTap(e) {
    const { index } = e.currentTarget.dataset
    this.setData({
      currentBanner: index
    })
  },

  /**
   * 重试加载轮播图
   */
  onRetryLoadBanner() {
    this.loadShopInfo()
  },

  /**
   * Tab切换事件
   */
  onTabChange(e) {
    const { index } = e.currentTarget.dataset
    this.setData({
      currentTab: index
    })
  },

  /**
   * 购买优惠券
   */
  onBuyDiscount(e) {
    const { id } = e.currentTarget.dataset
    xhs.showToast({
      title: '功能开发中',
      icon: 'none'
    })
  },

  /**
   * 选择服务分类
   */
  onSelectCategory(e) {
    const { id, name } = e.currentTarget.dataset
    xhs.showToast({
      title: `选择了${name}`,
      icon: 'none'
    })
  },

  /**
   * 查看服务详情
   */
  onViewServiceDetail(e) {
    const { id, name } = e.currentTarget.dataset
    xhs.showToast({
      title: `查看${name}详情`,
      icon: 'none'
    })
  },

  /**
   * 预约服务
   */
  onBookService(e) {
    const { id } = e.currentTarget.dataset
    xhs.showToast({
      title: '跳转预约页面',
      icon: 'none'
    })
  },

  /**
   * 导航到地图
   */
  onNavigateMap() {
    xhs.showToast({
      title: '打开地图导航',
      icon: 'none'
    })
  },

  /**
   * 刷新数据
   */
  onRefresh() {
    this.setData({
      loading: true,
      bannerLoading: true
    })
    this.loadShopInfo()
    this.loadTabContent()
  },

  /**
   * 页面显示时
   */
  onShow() {
    console.log('页面显示')
  },

  /**
   * 页面隐藏时
   */
  onHide() {
    console.log('页面隐藏')
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.onRefresh()
    setTimeout(() => {
      xhs.stopPullDownRefresh()
    }, 1000)
  }
})