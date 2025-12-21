// index.js
const { api, handleApiError } = require('../../utils/api.js');
const mockData = require('../../utils/mock.js');

Page({
  data: {
    // 轮播图
    bannerImages: [],
    currentBanner: 0,
    bannerLoading: true,
    bannerError: false,
    
    // 店铺信息
    shopInfo: {},
    
    // Tab导航
    currentTab: 0,
    tabs: [
      { name: '优惠折扣', key: 'discount' },
      { name: '商品分类', key: 'category' },
      { name: '预约服务', key: 'booking' },
      { name: '商家信息', key: 'merchant' }
    ],
    
    // Tab内容数据
    discounts: [],
    categories: [],
    bookingServices: [],
    merchantInfo: {},
    
    // 加载状态
    loading: true,
    
    // 图片加载状态
    imageLoadStates: {}
  },

  onLoad() {
    this.loadData();
    this.startBannerAutoPlay();
  },

  onUnload() {
    if (this.bannerTimer) {
      clearInterval(this.bannerTimer);
    }
  },

  // 加载数据
  async loadData() {
    try {
      xhs.showLoading({ title: '加载中...' });
      
      // 并行加载所有数据
      const [shopInfo, discounts, categories, bookingServices] = await Promise.all([
        this.loadShopInfo(),
        this.loadDiscounts(),
        this.loadCategories(),
        this.loadBookingServices()
      ]);

      this.setData({
        bannerImages: shopInfo.images || defaultImages,
        shopInfo: shopInfo,
        discounts: discounts,
        categories: categories,
        bookingServices: bookingServices,
        merchantInfo: mockData.merchantInfo, // 商家信息暂时使用mock数据
        loading: false
      });

    } catch (error) {
      console.error('加载数据失败:', error);
      // 如果API调用失败，使用mock数据作为降级方案
      this.loadMockData();
    } finally {
      xhs.hideLoading();
    }
  },

  // 加载店铺信息
  async loadShopInfo() {
    try {
      this.setData({ bannerLoading: true, bannerError: false });
      
      const shopInfo = await api.shop.getInfo();
      console.log('店铺信息:', shopInfo);
      
      // 处理坐标信息
      if (shopInfo.latitude && shopInfo.longitude) {
        shopInfo.coordinates = {
          latitude: parseFloat(shopInfo.latitude),
          longitude: parseFloat(shopInfo.longitude)
        };
      }
      
      // 处理轮播图片
      let bannerImages = [];
      if (shopInfo.images && shopInfo.images.length > 0) {
        // 过滤有效的图片URL
        bannerImages = shopInfo.images.filter(img => img && img.trim() !== '');
      }
      
      // 如果没有轮播图，使用默认图片
      if (bannerImages.length === 0) {
        bannerImages = [
          '/img/微信图片_20251218140937_180_1433.jpg',
          '/img/微信图片_20251218140938_181_1433.jpg',
          '/img/微信图片_20251218140939_182_1433.jpg'
        ];
      }
      
      this.setData({ 
        bannerImages: bannerImages,
        bannerLoading: false,
        bannerError: false
      });
      
      return shopInfo;
    } catch (error) {
      console.warn('加载店铺信息失败，使用mock数据', error);
      
      // 设置默认轮播图
      const defaultImages = [
        '/img/微信图片_20251218140937_180_1433.jpg',
        '/img/微信图片_20251218140938_181_1433.jpg',
        '/img/微信图片_20251218140939_182_1433.jpg'
      ];
      
      this.setData({ 
        bannerImages: defaultImages,
        bannerLoading: false,
        bannerError: true
      });
      
      return mockData.shopInfo;
    }
  },

  // 加载优惠折扣
  async loadDiscounts() {
    try {
      return await api.services.getDiscounts();
    } catch (error) {
      console.warn('加载优惠信息失败，使用mock数据');
      return mockData.discounts;
    }
  },

  // 加载商品分类
  async loadCategories() {
    try {
      const categories = await api.services.getCategories();
      console.log('服务分类数据:', categories);
      
      // 转换为前端需要的格式
      return categories.map(category => ({
        id: category.id,
        name: category.name,
        description: category.description || '',
        price: '价格面议', // 分类不显示具体价格
        image: category.iconUrl || '/img/微信图片_20251218140955_194_1433.jpg' // 默认图片
      }));
    } catch (error) {
      console.warn('加载商品分类失败，使用mock数据');
      return mockData.categories;
    }
  },

  // 加载预约服务
  async loadBookingServices() {
    try {
      const services = await api.services.getBookingServices();
      console.log('预约服务数据:', services);
      
      // 转换为前端需要的格式，添加更多展示信息
      return services.map(service => ({
        id: service.id,
        title: service.name,
        description: service.description || '',
        price: service.price,
        originalPrice: service.originalPrice,
        duration: service.duration,
        durationText: service.durationText || (service.duration ? `${service.duration}分钟` : ''),
        validTime: service.validTime || '全时段可用',
        image: service.imageUrl || '/img/微信图片_20251218140955_194_1433.jpg',
        priceText: service.priceText || `¥${service.price}`,
        discountRate: service.discountRate || 0,
        // 添加服务亮点
        highlights: this.generateServiceHighlights(service)
      }));
    } catch (error) {
      console.warn('加载预约服务失败，使用mock数据');
      return mockData.bookingServices;
    }
  },

  // 生成服务亮点
  generateServiceHighlights(service) {
    const highlights = [];
    
    if (service.duration && service.duration <= 60) {
      highlights.push('快速服务');
    }
    if (service.discountRate && service.discountRate > 50) {
      highlights.push('超值优惠');
    }
    if (service.price && service.price <= 100) {
      highlights.push('亲民价格');
    }
    if (service.name && service.name.includes('证件')) {
      highlights.push('专业证件');
    }
    if (service.name && service.name.includes('婚纱')) {
      highlights.push('婚纱专拍');
    }
    
    return highlights;
  },

  // 加载模拟数据（降级方案）
  loadMockData() {
    this.setData({
      bannerImages: mockData.shopInfo.images,
      shopInfo: mockData.shopInfo,
      discounts: mockData.discounts,
      categories: mockData.categories,
      bookingServices: mockData.bookingServices,
      merchantInfo: mockData.merchantInfo,
      loading: false
    });
  },

  // 轮播图自动播放
  startBannerAutoPlay() {
    this.bannerTimer = setInterval(() => {
      const { currentBanner, bannerImages } = this.data;
      const nextBanner = (currentBanner + 1) % bannerImages.length;
      this.setData({
        currentBanner: nextBanner
      });
    }, 3000);
  },

  // 轮播图切换
  onBannerChange(e) {
    this.setData({
      currentBanner: e.detail.current
    });
  },

  // Tab切换
  onTabChange(e) {
    const index = e.currentTarget.dataset.index;
    this.setData({
      currentTab: index
    });
  },

  // 点击地图导航
  onNavigateMap() {
    const { coordinates } = this.data.shopInfo;
    xhs.openLocation({
      latitude: coordinates.latitude,
      longitude: coordinates.longitude,
      name: this.data.shopInfo.name,
      address: this.data.shopInfo.address
    });
  },

  // 点击抢购按钮
  onBuyDiscount(e) {
    const discountId = e.currentTarget.dataset.id;
    xhs.showModal({
      title: '优惠信息',
      content: '优惠信息已更新，请到店咨询',
      showCancel: false,
      confirmText: '知道了'
    });
  },

  // 点击预约按钮
  onBookService(e) {
    const serviceId = e.currentTarget.dataset.id;
    xhs.showModal({
      title: '预约信息',
      content: '优惠信息已更新，请到店咨询',
      showCancel: false,
      confirmText: '知道了'
    });
  },

  // 点击商品分类
  onSelectCategory(e) {
    const categoryId = e.currentTarget.dataset.id;
    const categoryName = e.currentTarget.dataset.name;
    
    xhs.showModal({
      title: `${categoryName}服务`,
      content: '即将为您展示该分类下的所有服务项目，敬请期待！',
      showCancel: false,
      confirmText: '知道了'
    });
  },

  // 点击服务详情
  onViewServiceDetail(e) {
    const serviceId = e.currentTarget.dataset.id;
    const serviceName = e.currentTarget.dataset.name;
    
    // 获取服务详情
    this.loadServiceDetail(serviceId, serviceName);
  },

  // 加载服务详情
  async loadServiceDetail(serviceId, serviceName) {
    try {
      xhs.showLoading({ title: '加载中...' });
      
      const serviceDetail = await api.services.getServiceDetail(serviceId);
      
      if (serviceDetail) {
        this.showServiceDetailModal(serviceDetail);
      } else {
        // 如果没有详细信息，显示基本信息
        const service = this.data.bookingServices.find(s => s.id == serviceId);
        if (service) {
          this.showServiceDetailModal(service);
        }
      }
    } catch (error) {
      console.error('加载服务详情失败:', error);
      xhs.showToast({
        title: '加载失败，请稍后重试',
        icon: 'none'
      });
    } finally {
      xhs.hideLoading();
    }
  },

  // 显示服务详情弹窗
  showServiceDetailModal(service) {
    const content = `
服务名称：${service.title || service.name}
服务价格：${service.priceText || `¥${service.price}`}
服务时长：${service.durationText || '请咨询'}
适用时间：${service.validTime || '全时段可用'}
服务描述：${service.description || '专业摄影服务'}
    `.trim();

    xhs.showModal({
      title: '服务详情',
      content: content,
      confirmText: '立即预约',
      cancelText: '返回',
      success: (res) => {
        if (res.confirm) {
          this.onBookService({ currentTarget: { dataset: { id: service.id } } });
        }
      }
    });
  },

  // 轮播图片加载成功
  onBannerImageLoad(e) {
    const index = e.currentTarget.dataset.index;
    console.log(`轮播图片 ${index} 加载成功`);
  },

  // 轮播图片加载失败
  onBannerImageError(e) {
    const index = e.currentTarget.dataset.index;
    console.error(`轮播图片 ${index} 加载失败`, e.detail);
    
    // 显示错误提示
    xhs.showToast({
      title: '图片加载失败',
      icon: 'none',
      duration: 1500
    });
  },

  // 重新加载轮播图
  onRetryLoadBanner() {
    this.setData({ bannerLoading: true, bannerError: false });
    this.loadShopInfo().then(shopInfo => {
      this.setData({ shopInfo: shopInfo });
    });
  }
});