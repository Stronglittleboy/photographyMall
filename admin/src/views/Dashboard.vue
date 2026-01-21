<template>
  <div class="dashboard">
    <!-- 顶部工具栏 -->
    <div class="dashboard-header">
      <h1>摄影工作室管理后台</h1>
      <div class="dashboard-tools">
        <ThemeToggle />
      </div>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in stats" :key="item.title">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: item.color }">
              <el-icon :size="30"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-title">{{ item.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 摄影主题按钮测试区域 -->
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>摄影主题按钮样式测试</span>
          </template>
          <div class="button-test-area">
            <div class="button-group">
              <PhotographyButton type="primary" icon-left="el-icon-camera">拍摄照片</PhotographyButton>
              <PhotographyButton type="secondary" icon-left="el-icon-picture">查看相册</PhotographyButton>
              <PhotographyButton type="success" icon-left="el-icon-check">确认预约</PhotographyButton>
              <PhotographyButton type="danger" icon-left="el-icon-delete">删除订单</PhotographyButton>
            </div>
            <div class="button-group">
              <PhotographyButton type="primary" size="small">小号按钮</PhotographyButton>
              <PhotographyButton type="primary" size="medium">中号按钮</PhotographyButton>
              <PhotographyButton type="primary" size="large">大号按钮</PhotographyButton>
            </div>
            <div class="button-group">
              <PhotographyButton type="primary" theme="camera">相机装饰</PhotographyButton>
              <PhotographyButton type="secondary" theme="aperture">光圈效果</PhotographyButton>
              <PhotographyButton type="primary" theme="pulse">脉冲动画</PhotographyButton>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 摄影主题轮播展示 -->
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>摄影作品轮播展示</span>
          </template>
          <div style="height: 400px;">
            <PhotographyCarousel
              :items="dashboardCarouselItems"
              type="card"
              :autoplay="true"
              :interval="4000"
              :show-progress="true"
              @action-click="handleCarouselAction"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 摄影主题卡片测试区域 -->
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>摄影主题卡片样式测试</span>
          </template>
          <div class="photography-card-grid photography-card-grid--col-3">
            <PhotographyCard
              image="https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=400"
              title="经典婚纱摄影"
              description="专业的婚纱摄影服务，记录您人生中最美好的时刻。"
              :price="4988"
              tag="热门"
              :tags="['婚纱摄影', '专业团队']"
              clickable
              @click="handleCardClick('wedding')"
            >
              <template #footer>
                <PhotographyButton type="primary" size="small">立即预约</PhotographyButton>
              </template>
            </PhotographyCard>
            
            <PhotographyCard
              type="service"
              image="https://images.unsplash.com/photo-1554048612-b6a482b224b8?w=400"
              title="个性写真摄影"
              description="展现您独特魅力的个性写真。"
              :price="1288"
              service-icon="el-icon-user"
              :features="['多种风格', '专业化妆', '精美相册']"
            />
            
            <PhotographyCard
              type="compact"
              image="https://images.unsplash.com/photo-1542038784456-1ea8e935640e?w=400"
              title="证件照拍摄"
              description="专业证件照拍摄服务。"
              :price="88"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 摄影网格布局展示 - 暂时注释 -->
    <!--
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>摄影作品网格布局</span>
          </template>
          <PhotographyGrid
            :items="gridItems"
            type="grid"
            :columns="{ xs: 1, sm: 2, md: 3, lg: 4 }"
            animation="fade-up"
            hover-effect="lift"
            @item-click="handleGridItemClick"
            @preview="handleGridPreview"
          />
        </el-card>
      </el-col>
    </el-row>
    -->

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近订单</span>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="订单号" width="150" />
            <el-table-column prop="serviceName" label="服务名称" />
            <el-table-column prop="amount" label="金额" width="100">
              <template #default="{ row }">
                ¥{{ row.amount }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近预约</span>
          </template>
          <el-table :data="recentAppointments" style="width: 100%">
            <el-table-column prop="appointmentNo" label="预约号" width="150" />
            <el-table-column prop="serviceName" label="服务名称" />
            <el-table-column prop="appointmentTime" label="预约时间" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import PhotographyButton from '@/components/PhotographyButton.vue'
import PhotographyCard from '@/components/PhotographyCard.vue'
import PhotographyCarousel from '@/components/PhotographyCarousel.vue'
// import PhotographyGrid from '@/components/PhotographyGrid.vue'
import ThemeToggle from '@/components/ThemeToggle.vue'

const stats = ref([
  { title: '今日订单', value: '12', icon: 'Document', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: '今日预约', value: '8', icon: 'Calendar', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { title: '待处理反馈', value: '5', icon: 'ChatDotRound', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { title: '本月收入', value: '¥28,600', icon: 'Money', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])

const recentOrders = ref([
  { orderNo: 'ORD20251218001', serviceName: '经典婚纱摄影', amount: 4988, status: '已支付' },
  { orderNo: 'ORD20251218002', serviceName: '个性写真', amount: 988, status: '待支付' },
  { orderNo: 'ORD20251217003', serviceName: '证件照', amount: 40, status: '已完成' }
])

const recentAppointments = ref([
  { appointmentNo: 'APT20251218001', serviceName: '主题婚纱摄影', appointmentTime: '2025-12-20 14:00', status: '已确认' },
  { appointmentNo: 'APT20251218002', serviceName: '写真摄影', appointmentTime: '2025-12-21 10:00', status: '待确认' },
  { appointmentNo: 'APT20251217003', serviceName: '形象照', appointmentTime: '2025-12-19 15:00', status: '已完成' }
])

const getStatusType = (status) => {
  const typeMap = {
    '已支付': 'success',
    '待支付': 'warning',
    '已完成': 'info',
    '已确认': 'success',
    '待确认': 'warning'
  }
  return typeMap[status] || 'info'
}

// 卡片点击处理
const handleCardClick = (type) => {
  console.log('Card clicked:', type)
}

// 轮播数据
const dashboardCarouselItems = ref([
  {
    image: 'https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=800',
    title: '最新作品展示',
    subtitle: '经典婚纱摄影',
    description: '查看我们最新的婚纱摄影作品集',
    actions: [
      { text: '查看详情', type: 'primary' }
    ]
  },
  {
    image: 'https://images.unsplash.com/photo-1554048612-b6a482b224b8?w=800',
    title: '热门服务推荐',
    subtitle: '个性写真摄影',
    description: '个性化定制，展现独特魅力',
    actions: [
      { text: '立即预约', type: 'primary' }
    ]
  },
  {
    image: 'https://images.unsplash.com/photo-1542038784456-1ea8e935640e?w=800',
    title: '特惠活动',
    subtitle: '证件照拍摄',
    description: '专业证件照，限时优惠中',
    actions: [
      { text: '了解优惠', type: 'success' }
    ]
  }
])

// 轮播操作处理
const handleCarouselAction = (data) => {
  console.log('Carousel action:', data)
}

// 网格数据
const gridItems = ref([
  {
    id: 1,
    image: 'https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=400',
    title: '浪漫婚纱摄影',
    description: '记录爱情最美好的瞬间',
    price: 4988,
    tags: ['婚纱摄影', '浪漫风格'],
    meta: [
      { icon: 'el-icon-camera', text: '专业摄影师' },
      { icon: 'el-icon-time', text: '4-6小时' }
    ],
    actions: [
      { text: '预约', type: 'primary', icon: 'el-icon-check' },
      { text: '详情', type: 'text', icon: 'el-icon-view' }
    ],
    featured: true
  },
  {
    id: 2,
    image: 'https://images.unsplash.com/photo-1554048612-b6a482b224b8?w=400',
    title: '个性写真',
    description: '展现独特魅力的个人写真',
    price: 1288,
    tags: ['写真摄影', '个性定制'],
    actions: [
      { text: '预约', type: 'primary' }
    ]
  },
  {
    id: 3,
    image: 'https://images.unsplash.com/photo-1542038784456-1ea8e935640e?w=400',
    title: '证件照拍摄',
    description: '专业证件照服务',
    price: 88,
    tags: ['证件照', '快速出片'],
    new: true
  },
  {
    id: 4,
    image: 'https://images.unsplash.com/photo-1511285560929-80b456fea0bc?w=400',
    title: '户外风景摄影',
    description: '捕捉自然之美',
    price: 2888,
    tags: ['风景摄影', '户外拍摄']
  },
  {
    id: 5,
    image: 'https://images.unsplash.com/photo-1583939003579-730e3918a45a?w=400',
    title: '商业摄影',
    description: '专业商业摄影服务',
    price: 3888,
    tags: ['商业摄影', '企业服务']
  },
  {
    id: 6,
    image: 'https://images.unsplash.com/photo-1519741497674-611481863552?w=400',
    title: '艺术摄影',
    description: '创意艺术摄影作品',
    price: 2588,
    tags: ['艺术摄影', '创意风格']
  }
])

// 网格项目点击处理
const handleGridItemClick = (data) => {
  console.log('Grid item clicked:', data)
}

// 网格预览处理
const handleGridPreview = (data) => {
  console.log('Grid preview:', data)
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-title {
  font-size: 14px;
  color: #666;
}

.button-test-area {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.button-group {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-2xl);
  padding-bottom: var(--spacing-lg);
  border-bottom: 2px solid var(--border-color);
  
  h1 {
    font-family: var(--font-family-title);
    color: var(--primary-color);
    margin: 0;
    font-size: var(--font-size-3xl);
  }
  
  .dashboard-tools {
    display: flex;
    align-items: center;
    gap: var(--spacing-base);
  }
}
</style>