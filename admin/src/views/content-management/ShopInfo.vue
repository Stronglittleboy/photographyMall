<template>
  <div class="shop-info-container">
    <!-- 左侧管理面板 -->
    <div class="management-panel">
      <div class="panel-header">
        <h2>店铺信息管理</h2>
        <p class="panel-subtitle">修改后右侧小程序页面会实时更新</p>
      </div>

      <el-form
        ref="shopFormRef"
        :model="shopForm"
        :rules="shopRules"
        label-width="100px"
        class="shop-form"
      >
        <!-- 轮播图管理 -->
        <el-card class="form-section">
          <template #header>
            <span class="section-title">轮播图管理</span>
          </template>

          <el-form-item label="轮播图片">
            <div class="carousel-upload-area">
              <div class="carousel-images">
                <div
                  v-for="(image, index) in shopForm.images"
                  :key="index"
                  class="carousel-image-item"
                >
                  <img :src="image" alt="轮播图" class="carousel-preview" />
                  <div class="image-overlay">
                    <el-button
                      type="danger"
                      size="small"
                      circle
                      @click="removeCarouselImage(index)"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                  <div class="image-order">{{ index + 1 }}</div>
                </div>
                
                <!-- 添加图片按钮 -->
                <div
                  v-if="shopForm.images.length < 5"
                  class="carousel-upload-btn"
                  @click="triggerImageUpload"
                >
                  <el-icon size="40"><Plus /></el-icon>
                  <p>添加轮播图</p>
                  <small>建议尺寸: 750x400px</small>
                </div>
              </div>
              
              <input
                ref="imageUploadRef"
                type="file"
                accept="image/*"
                multiple
                style="display: none"
                @change="handleImageUpload"
              />
              
              <div class="carousel-tips">
                <p>• 最多支持5张轮播图</p>
                <p>• 建议图片尺寸: 750x400px</p>
                <p>• 支持格式: JPG、PNG、WEBP</p>
                <p>• 单张图片不超过2MB</p>
              </div>
            </div>
          </el-form-item>
        </el-card>

        <el-card class="form-section">
          <template #header>
            <span class="section-title">基本信息</span>
          </template>

          <el-form-item label="店铺名称" prop="name">
            <el-input
              v-model="shopForm.name"
              placeholder="请输入店铺名称"
              @input="updatePreview"
            />
          </el-form-item>

          <el-form-item label="店铺地址" prop="address">
            <div class="address-cascader-container">
              <!-- 省市区级联选择器 -->
              <el-cascader
                v-model="addressCascader"
                :options="addressOptions"
                :props="cascaderProps"
                placeholder="请选择省市区"
                @change="handleAddressCascaderChange"
                clearable
                filterable
                class="address-cascader"
              />
              
              <!-- 详细地址显示（点击打开地图选择） -->
              <div class="detail-address-display" @click="openLocationPicker">
                <span v-if="detailAddress" class="address-text">{{ detailAddress }}</span>
                <span v-else class="address-placeholder">点击选择详细地址</span>
                <el-icon class="address-icon"><Location /></el-icon>
              </div>
            </div>
            
            <!-- 完整地址显示 -->
            <div v-if="fullAddress" class="full-address-display">
              <small>完整地址: {{ fullAddress }}</small>
            </div>
            
            <!-- 坐标信息显示 -->
            <div v-if="shopForm.latitude && shopForm.longitude" class="location-coordinates">
              <small>坐标: {{ shopForm.longitude }}, {{ shopForm.latitude }}</small>
            </div>
          </el-form-item>

          <el-form-item label="联系电话" prop="phone">
            <el-input
              v-model="shopForm.phone"
              placeholder="请输入联系电话"
              @input="updatePreview"
            />
          </el-form-item>

          <el-form-item label="营业时间" prop="businessHours">
            <el-input
              v-model="shopForm.businessHours"
              placeholder="例如：09:00-21:00"
              @input="updatePreview"
            />
          </el-form-item>
        </el-card>

        <el-card class="form-section">
          <template #header>
            <span class="section-title">店铺公告</span>
          </template>

          <el-form-item label="公告内容" prop="notice">
            <el-input
              v-model="shopForm.notice"
              type="textarea"
              :rows="4"
              placeholder="请输入店铺公告内容"
              @input="updatePreview"
            />
          </el-form-item>
        </el-card>

        <el-card class="form-section">
          <template #header>
            <span class="section-title">店铺标签</span>
          </template>

          <el-form-item label="服务标签" prop="tags">
            <el-tag
              v-for="(tag, index) in shopForm.tags"
              :key="index"
              closable
              @close="removeTag(index)"
              class="tag-item"
            >
              {{ tag }}
            </el-tag>
            <el-input
              v-if="tagInputVisible"
              ref="tagInputRef"
              v-model="tagInputValue"
              size="small"
              @keyup.enter="addTag"
              @blur="addTag"
              class="tag-input"
            />
            <el-button
              v-else
              size="small"
              @click="showTagInput"
              class="add-tag-btn"
            >
              + 添加标签
            </el-button>
          </el-form-item>
        </el-card>

        <el-card class="form-section">
          <template #header>
            <span class="section-title">其他信息</span>
          </template>

          <el-form-item label="到店指引" prop="guide">
            <el-input
              v-model="shopForm.guide"
              type="textarea"
              :rows="3"
              placeholder="请输入到店指引信息"
              @input="updatePreview"
            />
          </el-form-item>

          <el-form-item label="停车信息" prop="parking">
            <el-input
              v-model="shopForm.parking"
              placeholder="请输入停车信息"
              @input="updatePreview"
            />
          </el-form-item>
        </el-card>

        <div class="form-actions">
          <el-button @click="resetForm">重置</el-button>
          <el-button type="primary" @click="saveShopInfo" :loading="saving">
            保存修改
          </el-button>
        </div>
      </el-form>
    </div>

    <!-- 右侧小程序预览面板 -->
    <div class="preview-panel">
      <div class="preview-header">
        <h3>小红书小程序预览</h3>
        <div class="preview-actions">
          <el-button size="small" @click="refreshPreview">
            <el-icon><Refresh /></el-icon>
            刷新预览
          </el-button>
        </div>
      </div>

      <!-- 小程序模拟器 -->
      <div class="miniprogram-simulator">
        <div class="phone-frame">
          <div class="phone-screen">
            <!-- 小程序状态栏 -->
            <div class="status-bar">
              <span class="time">9:41</span>
              <div class="status-icons">
                <span class="signal">●●●</span>
                <span class="wifi">📶</span>
                <span class="battery">🔋</span>
              </div>
            </div>

            <!-- 小红书导航栏 -->
            <div class="xhs-nav-bar">
              <div class="nav-left">
                <el-icon class="back-icon"><ArrowLeft /></el-icon>
              </div>
              <div class="nav-title">{{ previewData.name || '蔓莎公主摄影工作室' }}</div>
              <div class="nav-right">
                <el-icon><MoreFilled /></el-icon>
              </div>
            </div>

            <!-- 小程序内容区域 -->
            <div class="xhs-content">
              <!-- 轮播图区域 -->
              <div class="xhs-banner-section">
                <div v-if="previewData.images && previewData.images.length > 0" class="banner-carousel">
                  <img 
                    :src="previewData.images[currentBannerIndex]" 
                    alt="轮播图" 
                    class="banner-image"
                  />
                  <div class="banner-indicators">
                    <span
                      v-for="(image, index) in previewData.images"
                      :key="index"
                      :class="['indicator', { active: index === currentBannerIndex }]"
                    ></span>
                  </div>
                </div>
                <div v-else class="banner-placeholder">
                  <el-icon size="40"><Picture /></el-icon>
                  <p>轮播图展示区域</p>
                  <small>请在左侧添加轮播图</small>
                </div>
              </div>

              <!-- 店铺信息卡片 -->
              <div class="xhs-shop-card">
                <div class="shop-header">
                  <h2 class="shop-name">📍 {{ previewData.name || '蔓莎公主摄影工作室' }}</h2>
                </div>

                <div class="shop-tags-section">
                  <span class="tag-label">🏷️ 拍摄标签:</span>
                  <div class="xhs-tags-container">
                    <span
                      v-for="tag in previewData.tags"
                      :key="tag"
                      class="xhs-tag"
                    >
                      {{ tag }}
                    </span>
                  </div>
                </div>

                <div class="shop-details">
                  <div class="detail-item">
                    <span class="detail-label">📍 地址:</span>
                    <span class="detail-text">{{ previewData.address || '北京市朝阳区xxx路xxx号' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">🚗 停车:</span>
                    <span class="detail-text">{{ previewData.parking || '免费停车位' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">📍 到店指引:</span>
                    <span class="detail-text">{{ previewData.guide || '地铁1号线xxx站A出口' }}</span>
                    <button class="xhs-map-btn">🗺️</button>
                  </div>
                </div>
              </div>

              <!-- 店铺公告 -->
              <div v-if="previewData.notice" class="xhs-notice-card">
                <div class="notice-content">
                  <span class="notice-text">📢 {{ previewData.notice }}</span>
                </div>
              </div>

              <!-- Tab导航 -->
              <div class="xhs-tab-navigation">
                <div class="tab-container">
                  <div class="tab-item active">
                    <span class="tab-text">优惠折扣</span>
                    <div class="tab-line"></div>
                  </div>
                  <div class="tab-item">
                    <span class="tab-text">商品分类</span>
                  </div>
                  <div class="tab-item">
                    <span class="tab-text">预约服务</span>
                  </div>
                  <div class="tab-item">
                    <span class="tab-text">商家信息</span>
                  </div>
                </div>
              </div>

              <!-- Tab内容预览 -->
              <div class="xhs-tab-content">
                <div class="content-placeholder">
                  <el-icon size="30"><Grid /></el-icon>
                  <p>内容展示区域</p>
                  <small>根据选择的Tab显示不同内容</small>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 地图选择对话框 -->
    <el-dialog
      v-model="showMapDialog"
      title="选择店铺位置"
      width="80%"
      :before-close="handleMapDialogClose"
      class="location-picker-dialog"
    >
      <div class="map-container">
        <!-- 地址搜索框 -->
        <div class="map-search">
          <el-input
            v-model="searchKeyword"
            placeholder="输入地址搜索位置"
            @keyup.enter="searchLocation"
            clearable
          >
            <template #append>
              <el-button @click="searchLocation" :loading="searching">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
        
        <!-- 地图容器 -->
        <div id="location-map" class="location-map"></div>
        
        <!-- 选中位置信息 -->
        <div class="selected-location-info" v-if="selectedLocation.address">
          <div class="location-details">
            <h4>选中位置</h4>
            <p><strong>地址:</strong> {{ selectedLocation.address }}</p>
            <p><strong>坐标:</strong> {{ selectedLocation.longitude }}, {{ selectedLocation.latitude }}</p>
          </div>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleMapDialogClose">取消</el-button>
          <el-button 
            type="primary" 
            @click="confirmLocation" 
            :disabled="!selectedLocation.latitude"
          >
            确认选择
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh,
  ArrowLeft,
  MoreFilled,
  Picture,
  Location,
  Phone,
  Clock,
  Bell,
  Compass,
  HomeFilled,
  Grid,
  Calendar,
  User,
  Delete,
  Plus,
  Search
} from '@element-plus/icons-vue'
import { getShopInfo, updateShopInfo, uploadFile } from '@/api/shop'

// 表单引用
const shopFormRef = ref()
const tagInputRef = ref()
const imageUploadRef = ref()

// 表单数据
const shopForm = reactive({
  name: '',
  address: '',
  phone: '',
  businessHours: '',
  notice: '',
  guide: '',
  parking: '',
  tags: [],
  images: [],
  latitude: null,
  longitude: null
})

// 预览数据（实时更新）
const previewData = reactive({
  name: '',
  address: '',
  phone: '',
  businessHours: '',
  notice: '',
  guide: '',
  parking: '',
  tags: [],
  images: [],
  latitude: null,
  longitude: null
})

// 轮播图相关
const currentBannerIndex = ref(0)

// 地址级联选择器相关
const addressCascader = ref([])
const detailAddress = ref('')
const fullAddress = computed(() => {
  let address = ''
  if (addressCascader.value && addressCascader.value.length > 0) {
    // 获取省市区名称
    const selectedNames = getSelectedAddressNames(addressCascader.value)
    address = selectedNames.join('')
  }
  if (detailAddress.value) {
    address += detailAddress.value
  }
  return address
})

// 级联选择器配置
const cascaderProps = {
  value: 'code',
  label: 'name',
  children: 'children',
  expandTrigger: 'hover',
  checkStrictly: false
}

// 地址选项数据（省市区）
const addressOptions = ref([
  {
    code: '110000',
    name: '北京市',
    children: [
      {
        code: '110100',
        name: '北京市',
        children: [
          { code: '110101', name: '东城区' },
          { code: '110102', name: '西城区' },
          { code: '110105', name: '朝阳区' },
          { code: '110106', name: '丰台区' },
          { code: '110107', name: '石景山区' },
          { code: '110108', name: '海淀区' },
          { code: '110109', name: '门头沟区' },
          { code: '110111', name: '房山区' },
          { code: '110112', name: '通州区' },
          { code: '110113', name: '顺义区' },
          { code: '110114', name: '昌平区' },
          { code: '110115', name: '大兴区' },
          { code: '110116', name: '怀柔区' },
          { code: '110117', name: '平谷区' },
          { code: '110118', name: '密云区' },
          { code: '110119', name: '延庆区' }
        ]
      }
    ]
  },
  {
    code: '310000',
    name: '上海市',
    children: [
      {
        code: '310100',
        name: '上海市',
        children: [
          { code: '310101', name: '黄浦区' },
          { code: '310104', name: '徐汇区' },
          { code: '310105', name: '长宁区' },
          { code: '310106', name: '静安区' },
          { code: '310107', name: '普陀区' },
          { code: '310109', name: '虹口区' },
          { code: '310110', name: '杨浦区' },
          { code: '310112', name: '闵行区' },
          { code: '310113', name: '宝山区' },
          { code: '310114', name: '嘉定区' },
          { code: '310115', name: '浦东新区' },
          { code: '310116', name: '金山区' },
          { code: '310117', name: '松江区' },
          { code: '310118', name: '青浦区' },
          { code: '310120', name: '奉贤区' },
          { code: '310151', name: '崇明区' }
        ]
      }
    ]
  },
  {
    code: '440000',
    name: '广东省',
    children: [
      {
        code: '440100',
        name: '广州市',
        children: [
          { code: '440103', name: '荔湾区' },
          { code: '440104', name: '越秀区' },
          { code: '440105', name: '海珠区' },
          { code: '440106', name: '天河区' },
          { code: '440111', name: '白云区' },
          { code: '440112', name: '黄埔区' },
          { code: '440113', name: '番禺区' },
          { code: '440114', name: '花都区' },
          { code: '440115', name: '南沙区' },
          { code: '440117', name: '从化区' },
          { code: '440118', name: '增城区' }
        ]
      },
      {
        code: '440300',
        name: '深圳市',
        children: [
          { code: '440303', name: '罗湖区' },
          { code: '440304', name: '福田区' },
          { code: '440305', name: '南山区' },
          { code: '440306', name: '宝安区' },
          { code: '440307', name: '龙岗区' },
          { code: '440308', name: '盐田区' },
          { code: '440309', name: '龙华区' },
          { code: '440310', name: '坪山区' },
          { code: '440311', name: '光明区' }
        ]
      }
    ]
  },
  {
    code: '320000',
    name: '江苏省',
    children: [
      {
        code: '320100',
        name: '南京市',
        children: [
          { code: '320102', name: '玄武区' },
          { code: '320104', name: '秦淮区' },
          { code: '320105', name: '建邺区' },
          { code: '320106', name: '鼓楼区' },
          { code: '320111', name: '浦口区' },
          { code: '320113', name: '栖霞区' },
          { code: '320114', name: '雨花台区' },
          { code: '320115', name: '江宁区' },
          { code: '320116', name: '六合区' },
          { code: '320117', name: '溧水区' },
          { code: '320118', name: '高淳区' }
        ]
      },
      {
        code: '320500',
        name: '苏州市',
        children: [
          { code: '320505', name: '虎丘区' },
          { code: '320506', name: '吴中区' },
          { code: '320507', name: '相城区' },
          { code: '320508', name: '姑苏区' },
          { code: '320509', name: '吴江区' },
          { code: '320581', name: '常熟市' },
          { code: '320582', name: '张家港市' },
          { code: '320583', name: '昆山市' },
          { code: '320585', name: '太仓市' }
        ]
      }
    ]
  },
  {
    code: '330000',
    name: '浙江省',
    children: [
      {
        code: '330100',
        name: '杭州市',
        children: [
          { code: '330102', name: '上城区' },
          { code: '330105', name: '拱墅区' },
          { code: '330106', name: '西湖区' },
          { code: '330108', name: '滨江区' },
          { code: '330109', name: '萧山区' },
          { code: '330110', name: '余杭区' },
          { code: '330111', name: '富阳区' },
          { code: '330112', name: '临安区' },
          { code: '330113', name: '临平区' },
          { code: '330114', name: '钱塘区' },
          { code: '330122', name: '桐庐县' },
          { code: '330127', name: '淳安县' },
          { code: '330182', name: '建德市' }
        ]
      }
    ]
  }
])

// 地图相关
const showMapDialog = ref(false)
const searchKeyword = ref('')
const searching = ref(false)
const selectedLocation = reactive({
  address: '',
  latitude: null,
  longitude: null,
  geocodes: [] // 存储多个地理编码结果
})
let mapInstance = null
let marker = null

// 标签输入
const tagInputVisible = ref(false)
const tagInputValue = ref('')

// 加载状态
const saving = ref(false)

// 计算属性
const locationDisplay = computed(() => {
  if (shopForm.latitude && shopForm.longitude) {
    return `${shopForm.address || '已选择位置'} (${shopForm.latitude}, ${shopForm.longitude})`
  }
  return ''
})

// 表单验证规则
const shopRules = {
  name: [
    { required: true, message: '请输入店铺名称', trigger: 'blur' },
    { min: 2, max: 50, message: '店铺名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入店铺地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  businessHours: [
    { required: true, message: '请输入营业时间', trigger: 'blur' }
  ]
}

// 页面加载时获取店铺信息
onMounted(async () => {
  await loadShopInfo()
  startBannerRotation()
  loadMapScript()
})

onUnmounted(() => {
  stopBannerRotation()
})

// 轮播图自动播放
let bannerTimer = null

const startBannerRotation = () => {
  bannerTimer = setInterval(() => {
    if (previewData.images && previewData.images.length > 1) {
      currentBannerIndex.value = (currentBannerIndex.value + 1) % previewData.images.length
    }
  }, 3000)
}

const stopBannerRotation = () => {
  if (bannerTimer) {
    clearInterval(bannerTimer)
    bannerTimer = null
  }
}

// 加载店铺信息
const loadShopInfo = async () => {
  try {
    const response = await getShopInfo()
    if (response.success) {
      const data = response.data
      Object.assign(shopForm, {
        name: data.name || '',
        address: data.address || '',
        phone: data.phone || '',
        businessHours: data.businessHours || '',
        notice: data.notice || '',
        guide: data.guide || '',
        parking: data.parking || '',
        tags: data.tags || [],
        images: data.images || [],
        latitude: data.latitude || null,
        longitude: data.longitude || null
      })
      
      // 如果有地址信息，尝试解析到级联选择器
      if (data.address) {
        parseAddressToComponents(data.address)
      }
      
      updatePreview()
    }
  } catch (error) {
    console.error('加载店铺信息失败:', error)
    ElMessage.error('加载店铺信息失败')
  }
}

// 解析地址到组件（智能解析省市区和详细地址）
const parseAddressToComponents = (address) => {
  if (!address) return
  
  // 尝试匹配省市区
  let matched = false
  
  for (const province of addressOptions.value) {
    if (address.includes(province.name)) {
      for (const city of (province.children || [])) {
        if (address.includes(city.name)) {
          for (const district of (city.children || [])) {
            if (address.includes(district.name)) {
              // 找到匹配的省市区
              addressCascader.value = [province.code, city.code, district.code]
              
              // 提取详细地址（去掉省市区部分）
              let detail = address
              detail = detail.replace(province.name, '')
              detail = detail.replace(city.name, '')
              detail = detail.replace(district.name, '')
              detailAddress.value = detail.trim()
              
              matched = true
              break
            }
          }
          if (matched) break
        }
      }
      if (matched) break
    }
  }
  
  // 如果没有匹配到省市区，将整个地址放到详细地址中
  if (!matched) {
    detailAddress.value = address
  }
}

// 更新预览数据
const updatePreview = () => {
  Object.assign(previewData, shopForm)
}

// 轮播图管理
const triggerImageUpload = () => {
  imageUploadRef.value?.click()
}

const handleImageUpload = async (event) => {
  const files = Array.from(event.target.files)
  if (!files.length) return

  // 检查数量限制
  if (shopForm.images.length + files.length > 5) {
    ElMessage.warning('最多只能上传5张轮播图')
    return
  }

  // 检查文件大小和格式
  for (const file of files) {
    if (file.size > 2 * 1024 * 1024) {
      ElMessage.warning(`图片 ${file.name} 大小超过2MB，请重新选择`)
      return
    }
    
    if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
      ElMessage.warning(`图片 ${file.name} 格式不支持，请选择JPG、PNG或WEBP格式`)
      return
    }
  }

  // 上传图片
  try {
    for (const file of files) {
      const formData = new FormData()
      formData.append('file', file)
      formData.append('category', 'shop_carousel') // 轮播图分类
      formData.append('description', '店铺轮播图')
      
      try {
        const response = await uploadFile(formData)
        if (response.success) {
          // 构建图片访问URL
          const imageUrl = `/api/v1/files/${response.data.id}/view`
          shopForm.images.push(imageUrl)
          updatePreview()
        } else {
          throw new Error(response.message || '上传失败')
        }
      } catch (uploadError) {
        console.error('单个文件上传失败:', uploadError)
        // 如果API上传失败，使用本地预览作为降级方案
        const reader = new FileReader()
        reader.onload = (e) => {
          shopForm.images.push(e.target.result)
          updatePreview()
        }
        reader.readAsDataURL(file)
      }
    }
    
    ElMessage.success('图片上传成功')
  } catch (error) {
    console.error('图片上传失败:', error)
    ElMessage.error('图片上传失败')
  }

  // 清空input
  event.target.value = ''
}

const removeCarouselImage = (index) => {
  shopForm.images.splice(index, 1)
  updatePreview()
  ElMessage.success('图片删除成功')
}

// 获取选中地址的名称（去重处理）
const getSelectedAddressNames = (codes) => {
  const names = []
  let currentOptions = addressOptions.value
  
  for (let i = 0; i < codes.length; i++) {
    const code = codes[i]
    const option = currentOptions.find(item => item.code === code)
    if (option) {
      // 避免重复添加相同的名称（如上海市上海市的情况）
      if (names.length === 0 || names[names.length - 1] !== option.name) {
        names.push(option.name)
      }
      currentOptions = option.children || []
    }
  }
  
  return names
}

// 地理编码结果精度优先级定义
const GEOCODE_LEVEL_PRIORITY = {
  '门牌号': 1,    // 最高精度
  '门址': 2,      // 次高精度
  '道路': 3,      // 中等精度
  '兴趣点': 4,    // 较低精度
  '区县': 5,      // 低精度
  '城市': 6,      // 最低精度
  '未知': 99      // 未知精度
}

/**
 * 智能选择最佳地理编码结果
 * 优先级：门牌号 > 门址 > 道路 > 兴趣点 > 区县 > 城市
 * @param {Array} geocodes 地理编码结果数组
 * @returns {Object} 最佳结果
 */
const selectBestGeocode = (geocodes) => {
  if (!geocodes || geocodes.length === 0) {
    return null
  }
  
  if (geocodes.length === 1) {
    return geocodes[0]
  }
  
  // 按精度优先级排序
  const sortedGeocodes = geocodes.sort((a, b) => {
    const priorityA = GEOCODE_LEVEL_PRIORITY[a.level] || 99
    const priorityB = GEOCODE_LEVEL_PRIORITY[b.level] || 99
    
    // 优先级数字越小，精度越高
    if (priorityA !== priorityB) {
      return priorityA - priorityB
    }
    
    // 如果精度相同，选择置信度更高的
    return (b.confidence || 0) - (a.confidence || 0)
  })
  
  const bestResult = sortedGeocodes[0]
  console.log(`智能选择结果: ${bestResult.level} - ${bestResult.address}`)
  
  return bestResult
}

// 地理编码 - 使用高德地图 JS API 2.0
const geocodeAddress = async (fullAddress) => {
  return new Promise((resolve, reject) => {
    if (!window.AMap) {
      reject(new Error('地图API未加载'))
      return
    }

    console.log('开始地理编码:', fullAddress)

    const geocoder = new window.AMap.Geocoder({
      city: '全国'
    })
    
    geocoder.getLocation(fullAddress, (status, result) => {
      console.log('地理编码状态:', status)
      console.log('地理编码结果:', result)
      
      if (status === 'complete' && result.geocodes && result.geocodes.length > 0) {
        const geocodes = result.geocodes.map(item => ({
          address: item.formattedAddress || fullAddress,
          location: {
            lng: parseFloat(item.location.lng),
            lat: parseFloat(item.location.lat)
          },
          level: item.level || '未知',
          confidence: item.confidence || 0,
          province: item.province || '',
          city: item.city || '',
          district: item.district || '',
          street: item.street || '',
          number: item.number || '',
          adcode: item.adcode || ''
        }))
        
        // 智能选择最佳结果
        const bestResult = selectBestGeocode(geocodes)
        if (bestResult) {
          console.log(`自动选择最佳结果: ${bestResult.level} - ${bestResult.address}`)
          resolve([bestResult])
        } else {
          resolve(geocodes)
        }
      } else {
        console.error('地理编码失败:', status, result)
        reject(new Error(`地理编码失败: ${result?.info || '未知错误'}`))
      }
    })
  })
}

// 逆地理编码 - 使用高德地图 JS API 2.0
const reverseGeocode = async (lng, lat) => {
  return new Promise((resolve) => {
    if (!window.AMap) {
      resolve(`位置: ${lat.toFixed(6)}, ${lng.toFixed(6)}`)
      return
    }

    const geocoder = new window.AMap.Geocoder({
      city: '全国'
    })
    
    geocoder.getAddress([lng, lat], (status, result) => {
      if (status === 'complete' && result.regeocode) {
        resolve(result.regeocode.formattedAddress)
      } else {
        resolve(`位置: ${lat.toFixed(6)}, ${lng.toFixed(6)}`)
      }
    })
  })
}

// 根据区域代码获取默认坐标（优先使用区县坐标）
const getDefaultCoordsByCode = (codes) => {
  const provinceCode = codes[0]
  const cityCode = codes[1]
  const districtCode = codes[2]
  
  // 主要城市区县的默认坐标
  const cityCoords = {
    // 北京市各区
    '110101': { lng: 116.4184, lat: 39.9171 }, // 东城区
    '110102': { lng: 116.3662, lat: 39.9248 }, // 西城区
    '110105': { lng: 116.4436, lat: 39.9219 }, // 朝阳区
    '110106': { lng: 116.2868, lat: 39.8583 }, // 丰台区
    '110107': { lng: 116.1953, lat: 39.9056 }, // 石景山区
    '110108': { lng: 116.2988, lat: 39.9593 }, // 海淀区
    '110109': { lng: 116.1063, lat: 39.9370 }, // 门头沟区
    '110111': { lng: 116.1390, lat: 39.7489 }, // 房山区
    '110112': { lng: 116.6580, lat: 39.9023 }, // 通州区
    '110113': { lng: 116.6543, lat: 40.1313 }, // 顺义区
    '110114': { lng: 116.2317, lat: 40.2206 }, // 昌平区
    '110115': { lng: 116.3380, lat: 39.7289 }, // 大兴区
    '110116': { lng: 116.6317, lat: 40.3209 }, // 怀柔区
    '110117': { lng: 117.1230, lat: 40.1440 }, // 平谷区
    '110118': { lng: 116.8430, lat: 40.3770 }, // 密云区
    '110119': { lng: 115.9850, lat: 40.4650 }, // 延庆区
    
    // 上海市各区
    '310101': { lng: 121.4903, lat: 31.2319 }, // 黄浦区
    '310104': { lng: 121.4368, lat: 31.1882 }, // 徐汇区
    '310105': { lng: 121.4220, lat: 31.2170 }, // 长宁区
    '310106': { lng: 121.4484, lat: 31.2290 }, // 静安区
    '310107': { lng: 121.3950, lat: 31.2500 }, // 普陀区
    '310109': { lng: 121.5050, lat: 31.2650 }, // 虹口区
    '310110': { lng: 121.5220, lat: 31.2590 }, // 杨浦区
    '310112': { lng: 121.3810, lat: 31.1120 }, // 闵行区
    '310113': { lng: 121.4890, lat: 31.4040 }, // 宝山区
    '310114': { lng: 121.2650, lat: 31.3830 }, // 嘉定区
    '310115': { lng: 121.5447, lat: 31.2216 }, // 浦东新区
    '310116': { lng: 121.3420, lat: 30.7410 }, // 金山区
    '310117': { lng: 121.2270, lat: 31.0300 }, // 松江区
    '310118': { lng: 121.1240, lat: 31.1510 }, // 青浦区
    '310120': { lng: 121.4740, lat: 30.9180 }, // 奉贤区
    '310151': { lng: 121.3970, lat: 31.6230 }, // 崇明区
    
    // 广州市各区
    '440103': { lng: 113.2442, lat: 23.1248 }, // 荔湾区
    '440104': { lng: 113.2668, lat: 23.1290 }, // 越秀区
    '440105': { lng: 113.2530, lat: 23.1030 }, // 海珠区
    '440106': { lng: 113.3516, lat: 23.1378 }, // 天河区
    '440111': { lng: 113.2430, lat: 23.1620 }, // 白云区
    '440112': { lng: 113.4520, lat: 23.1060 }, // 黄埔区
    '440113': { lng: 113.3840, lat: 22.9380 }, // 番禺区
    '440114': { lng: 113.2190, lat: 23.4040 }, // 花都区
    '440115': { lng: 113.5390, lat: 22.7940 }, // 南沙区
    '440117': { lng: 113.5440, lat: 23.5590 }, // 从化区
    '440118': { lng: 113.8110, lat: 23.2900 }, // 增城区
    
    // 深圳市各区
    '440303': { lng: 114.1370, lat: 22.5560 }, // 罗湖区
    '440304': { lng: 114.0579, lat: 22.5431 }, // 福田区
    '440305': { lng: 113.9309, lat: 22.5329 }, // 南山区
    '440306': { lng: 113.8280, lat: 22.7560 }, // 宝安区
    '440307': { lng: 114.2540, lat: 22.7210 }, // 龙岗区
    '440308': { lng: 114.2370, lat: 22.5580 }, // 盐田区
    '440309': { lng: 114.0440, lat: 22.6930 }, // 龙华区
    '440310': { lng: 114.3520, lat: 22.7860 }, // 坪山区
    '440311': { lng: 113.9350, lat: 22.7730 }, // 光明区
    
    // 杭州市各区
    '330102': { lng: 120.1710, lat: 30.2590 }, // 上城区
    '330105': { lng: 120.1420, lat: 30.3190 }, // 拱墅区
    '330106': { lng: 120.1290, lat: 30.2590 }, // 西湖区
    '330108': { lng: 120.2100, lat: 30.2080 }, // 滨江区
    '330109': { lng: 120.2640, lat: 30.1850 }, // 萧山区
    '330110': { lng: 120.3000, lat: 30.4190 }, // 余杭区
    '330111': { lng: 119.9500, lat: 30.0500 }, // 富阳区
    '330112': { lng: 119.7250, lat: 30.2340 }, // 临安区
    '330113': { lng: 120.2990, lat: 30.4210 }, // 临平区
    '330114': { lng: 120.5430, lat: 30.3620 }, // 钱塘区
    
    // 南京市各区
    '320102': { lng: 118.7970, lat: 32.0420 }, // 玄武区
    '320104': { lng: 118.7830, lat: 32.0350 }, // 秦淮区
    '320105': { lng: 118.7320, lat: 32.0340 }, // 建邺区
    '320106': { lng: 118.7690, lat: 32.0670 }, // 鼓楼区
    '320111': { lng: 118.6270, lat: 32.0580 }, // 浦口区
    '320113': { lng: 118.9100, lat: 32.0940 }, // 栖霞区
    '320114': { lng: 118.7780, lat: 31.9920 }, // 雨花台区
    '320115': { lng: 118.8400, lat: 31.9500 }, // 江宁区
    '320116': { lng: 118.8220, lat: 32.3400 }, // 六合区
    '320117': { lng: 119.0280, lat: 31.6500 }, // 溧水区
    '320118': { lng: 118.8760, lat: 31.3270 }, // 高淳区
    
    // 苏州市各区
    '320505': { lng: 120.5530, lat: 31.2990 }, // 虎丘区
    '320506': { lng: 120.6320, lat: 31.2620 }, // 吴中区
    '320507': { lng: 120.6420, lat: 31.3710 }, // 相城区
    '320508': { lng: 120.6190, lat: 31.3180 }, // 姑苏区
    '320509': { lng: 120.6380, lat: 31.1590 }, // 吴江区
    
    // 市级坐标（作为备选）
    '110000': { lng: 116.4074, lat: 39.9042 }, // 北京市
    '110100': { lng: 116.4074, lat: 39.9042 }, // 北京市
    '310000': { lng: 121.4737, lat: 31.2304 }, // 上海市
    '310100': { lng: 121.4737, lat: 31.2304 }, // 上海市
    '440100': { lng: 113.2644, lat: 23.1291 }, // 广州市
    '440300': { lng: 114.0579, lat: 22.5431 }, // 深圳市
    '330100': { lng: 120.1551, lat: 30.2741 }, // 杭州市
    '320100': { lng: 118.7969, lat: 32.0603 }, // 南京市
    '320500': { lng: 120.6197, lat: 31.2989 }, // 苏州市
  }
  
  // 优先使用区县坐标，然后是市级，最后是省级
  return cityCoords[districtCode] || 
         cityCoords[cityCode] || 
         cityCoords[provinceCode] || 
         { lng: 116.4074, lat: 39.9042 } // 默认北京
}

// 处理地址级联选择器变化
const handleAddressCascaderChange = (value) => {
  console.log('地址级联选择变化:', value)
  // 当级联选择器变化时，清空详细地址和坐标
  detailAddress.value = ''
  shopForm.latitude = null
  shopForm.longitude = null
  
  // 更新完整地址
  if (value && value.length > 0) {
    const selectedNames = getSelectedAddressNames(value)
    const baseAddress = selectedNames.join('')
    shopForm.address = baseAddress
  } else {
    shopForm.address = ''
  }
  
  updatePreview()
}

// 打开位置选择器
// 地图功能 - 按照高德官方文档使用 AMapLoader 方式加载
const loadMapScript = () => {
  // 检查是否已经加载了高德地图
  if (window.AMap) {
    return Promise.resolve(window.AMap)
  }

  return new Promise((resolve, reject) => {
    // 1. 先设置安全密钥
    window._AMapSecurityConfig = {
      securityJsCode: '4591eab92e65eeb52e3193f320036892'
    }
    
    // 2. 检查是否已加载 loader
    if (window.AMapLoader) {
      loadAMapWithLoader(resolve, reject)
      return
    }
    
    // 3. 加载 AMapLoader
    const loaderScript = document.createElement('script')
    loaderScript.src = 'https://webapi.amap.com/loader.js'
    loaderScript.async = true
    loaderScript.onload = () => {
      loadAMapWithLoader(resolve, reject)
    }
    loaderScript.onerror = () => {
      console.error('AMapLoader 加载失败')
      reject(new Error('地图加载器加载失败'))
    }
    document.head.appendChild(loaderScript)
  })
}

// 使用 AMapLoader 加载地图
const loadAMapWithLoader = (resolve, reject) => {
  window.AMapLoader.load({
    key: '667c02a928161a07d4329ea398f09182',
    version: '2.0',
    plugins: ['AMap.Scale', 'AMap.ToolBar', 'AMap.Geocoder']
  })
    .then((AMap) => {
      console.log('高德地图API加载完成')
      window.AMap = AMap
      resolve(AMap)
    })
    .catch((e) => {
      console.error('高德地图加载失败:', e)
      reject(e)
    })
}

const openLocationPicker = async () => {
  // 检查是否已选择省市区
  if (!addressCascader.value || addressCascader.value.length === 0) {
    ElMessage.warning('请先选择省市区')
    return
  }

  try {
    await loadMapScript()
    
    // 如果已有坐标，预设选中位置
    if (shopForm.latitude && shopForm.longitude) {
      selectedLocation.latitude = shopForm.latitude
      selectedLocation.longitude = shopForm.longitude
      selectedLocation.address = detailAddress.value || shopForm.address
    }
    
    // 预填搜索关键词
    if (detailAddress.value) {
      searchKeyword.value = detailAddress.value
    }
    
    showMapDialog.value = true
    nextTick(() => {
      setTimeout(async () => {
        await initAMapInstance()
      }, 500)
    })
  } catch (error) {
    console.error('地图加载失败:', error)
    ElMessage.error('地图服务加载失败，请检查网络连接')
  }
}

// 初始化地图实例（用于多个地理编码结果选择）
const initAMapInstanceWithGeocodes = async (geocodes) => {
  if (!window.AMap) {
    ElMessage.error('地图加载失败，请刷新页面重试')
    return
  }

  // 清除之前的地图实例
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }

  // 计算所有点的中心位置
  const bounds = new window.AMap.Bounds()
  geocodes.forEach(geocode => {
    bounds.extend([geocode.location.lng, geocode.location.lat])
  })
  const center = bounds.getCenter()

  mapInstance = new window.AMap.Map('location-map', {
    zoom: 12,
    center: [center.lng, center.lat],
    mapStyle: 'amap://styles/normal',
    viewMode: '2D',
    lang: 'zh_cn',
    showBuildingBlock: true,
    showLabel: true
  })

  // 添加地图控件
  try {
    const scale = new window.AMap.Scale()
    mapInstance.addControl(scale)
    
    const toolbar = new window.AMap.ToolBar({
      position: 'RT'
    })
    mapInstance.addControl(toolbar)
  } catch (error) {
    console.warn('地图控件加载失败:', error)
  }

  // 为每个地理编码结果添加标记
  geocodes.forEach((geocode, index) => {
    const marker = new window.AMap.Marker({
      position: [geocode.location.lng, geocode.location.lat],
      title: geocode.address,
      label: {
        content: `${index + 1}`,
        offset: new window.AMap.Pixel(0, -10)
      }
    })

    // 点击标记选择该位置
    marker.on('click', () => {
      selectedLocation.address = geocode.address
      selectedLocation.latitude = geocode.location.lat
      selectedLocation.longitude = geocode.location.lng
      
      // 高亮选中的标记
      geocodes.forEach((_, i) => {
        const m = mapInstance.getAllOverlays('marker')[i]
        if (m) {
          m.setIcon(i === index ? 
            'https://webapi.amap.com/theme/v1.3/markers/n/mark_r.png' : 
            'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png'
          )
        }
      })
      
      ElMessage.success(`已选择位置: ${geocode.address}`)
    })

    mapInstance.add(marker)
  })

  // 调整地图视野以包含所有标记
  mapInstance.setFitView()
  
  ElMessage.info(`找到${geocodes.length}个匹配的地址，请在地图中点击选择`)
}

const initAMapInstance = async () => {
  const AMap = window.AMap
  if (!AMap) {
    ElMessage.error('地图加载失败，请刷新页面重试')
    return
  }

  // 清除之前的地图实例
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }

  // 优先使用已保存的坐标，其次使用区域默认坐标
  const centerCoords = getDefaultCoordsByCode(addressCascader.value)
  const defaultLat = shopForm.latitude || centerCoords.lat
  const defaultLng = shopForm.longitude || centerCoords.lng

  console.log('初始化地图，中心坐标:', defaultLng, defaultLat)

  try {
    mapInstance = new AMap.Map('location-map', {
      zoom: shopForm.latitude ? 16 : 13, // 如果有已保存坐标，放大显示
      center: [defaultLng, defaultLat],
      viewMode: '2D'
    })

    // 添加地图控件
    try {
      mapInstance.addControl(new AMap.Scale())
      mapInstance.addControl(new AMap.ToolBar({ position: 'RT' }))
    } catch (controlError) {
      console.warn('地图控件加载失败，但不影响基本功能:', controlError)
    }

    // 如果已有位置信息，添加标记并设置选中状态
    if (shopForm.latitude && shopForm.longitude) {
      const address = detailAddress.value || shopForm.address || '已保存位置'
      addMarker(shopForm.longitude, shopForm.latitude, address)
      selectedLocation.latitude = shopForm.latitude
      selectedLocation.longitude = shopForm.longitude
      selectedLocation.address = address
    } else {
      // 如果没有已保存的位置，在选中区域中心添加一个提示标记
      const selectedNames = getSelectedAddressNames(addressCascader.value)
      const areaName = selectedNames.join('')
      addMarker(defaultLng, defaultLat, `${areaName}区域中心（点击地图选择具体位置）`)
      selectedLocation.latitude = defaultLat
      selectedLocation.longitude = defaultLng
      selectedLocation.address = `${areaName}区域中心`
    }

    // 地图点击事件
    mapInstance.on('click', async (e) => {
      const { lng, lat } = e.lnglat
      addMarker(lng, lat)
      
      // 使用逆地理编码获取地址
      const address = await reverseGeocode(lng, lat)
      selectedLocation.address = address
      selectedLocation.latitude = lat
      selectedLocation.longitude = lng
      
      // 更新标记的信息窗口
      if (marker && marker.infoWindow) {
        marker.infoWindow.setContent(`<div style="padding: 5px;">${address}</div>`)
        marker.infoWindow.open(mapInstance, [lng, lat])
      }
    })

    console.log('地图初始化完成')
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图初始化失败，请刷新页面重试')
  }
}

const addMarker = (lng, lat, address = '') => {
  const AMap = window.AMap
  if (!AMap || !mapInstance) return

  // 清除之前的标记
  if (marker) {
    mapInstance.remove(marker)
  }

  // 添加新标记
  marker = new AMap.Marker({
    position: [lng, lat],
    title: address || '选中位置'
  })
  
  mapInstance.add(marker)
  mapInstance.setCenter([lng, lat])
  
  // 添加信息窗口
  if (address) {
    const infoWindow = new AMap.InfoWindow({
      content: `<div style="padding: 5px;">${address}</div>`,
      offset: new AMap.Pixel(0, -30)
    })
    
    marker.infoWindow = infoWindow
    infoWindow.open(mapInstance, [lng, lat])
  }
}

const searchLocation = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  searching.value = true
  
  // 获取选中的区域名称
  const selectedNames = getSelectedAddressNames(addressCascader.value)
  const baseAddress = selectedNames.join('')
  const fullSearchAddress = baseAddress + searchKeyword.value

  // 使用修复后的地理编码搜索地址
  geocodeAddress(fullSearchAddress)
    .then(geocodes => {
      searching.value = false
      
      if (geocodes.length === 1) {
        // 智能选择后的单个结果，直接定位
        const geocode = geocodes[0]
        const { lng, lat } = geocode.location
        
        // 将地图中心移动到搜索结果位置
        mapInstance.setCenter([lng, lat])
        mapInstance.setZoom(16)
        
        addMarker(lng, lat, geocode.address)
        selectedLocation.address = geocode.address
        selectedLocation.latitude = lat
        selectedLocation.longitude = lng
        
        ElMessage.success(`找到位置 (${geocode.level}): ${geocode.address}`)
      } else if (geocodes.length > 1) {
        // 多个结果，显示所有标记让用户选择
        // 清除现有标记
        mapInstance.clearMap()
        
        // 计算所有点的中心位置
        const bounds = new window.AMap.Bounds()
        geocodes.forEach(geocode => {
          bounds.extend([geocode.location.lng, geocode.location.lat])
        })
        
        // 为每个结果添加标记，并显示精度级别
        geocodes.forEach((geocode, index) => {
          const marker = new window.AMap.Marker({
            position: [geocode.location.lng, geocode.location.lat],
            title: `${geocode.level}: ${geocode.address}`,
            label: {
              content: `${index + 1}`,
              offset: new window.AMap.Pixel(0, -10)
            }
          })

          // 点击标记选择该位置
          marker.on('click', () => {
            selectedLocation.address = geocode.address
            selectedLocation.latitude = geocode.location.lat
            selectedLocation.longitude = geocode.location.lng
            ElMessage.success(`已选择位置 (${geocode.level}): ${geocode.address}`)
          })

          mapInstance.add(marker)
        })
        
        // 调整地图视野以包含所有标记
        mapInstance.setFitView()
        ElMessage.info(`找到${geocodes.length}个匹配的地址，请点击地图标记选择`)
      }
    })
    .catch(error => {
      searching.value = false
      console.error('搜索失败:', error)
      ElMessage.error('搜索失败，请尝试其他关键词或直接在地图上点击选择')
    })
}

const handleMapDialogClose = () => {
  showMapDialog.value = false
  // 清理地图实例
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  // 重置选中位置
  Object.assign(selectedLocation, {
    address: '',
    latitude: null,
    longitude: null,
    geocodes: []
  })
}

const confirmLocation = () => {
  if (!selectedLocation.latitude || !selectedLocation.longitude) {
    ElMessage.warning('请先选择位置')
    return
  }

  shopForm.latitude = selectedLocation.latitude
  shopForm.longitude = selectedLocation.longitude
  
  // 更新详细地址
  detailAddress.value = selectedLocation.address
  
  // 构建完整地址
  let baseAddress = ''
  if (addressCascader.value && addressCascader.value.length > 0) {
    const selectedNames = getSelectedAddressNames(addressCascader.value)
    baseAddress = selectedNames.join('')
  }
  
  shopForm.address = selectedLocation.address || (baseAddress + detailAddress.value)
  
  updatePreview()
  showMapDialog.value = false
  ElMessage.success('位置选择成功')
}

// 保存店铺信息
const saveShopInfo = async () => {
  try {
    await shopFormRef.value.validate()
    
    // 确保地址是完整的
    if (fullAddress.value) {
      shopForm.address = fullAddress.value
    }
    
    saving.value = true
    const response = await updateShopInfo(shopForm)
    
    if (response.success) {
      ElMessage.success('店铺信息保存成功')
      updatePreview()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存店铺信息失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

// 重置表单
const resetForm = async () => {
  try {
    await ElMessageBox.confirm('确定要重置表单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    shopFormRef.value.resetFields()
    await loadShopInfo()
  } catch {
    // 用户取消
  }
}

// 添加标签
const addTag = () => {
  const value = tagInputValue.value.trim()
  if (value && !shopForm.tags.includes(value)) {
    shopForm.tags.push(value)
    updatePreview()
  }
  tagInputVisible.value = false
  tagInputValue.value = ''
}

// 删除标签
const removeTag = (index) => {
  shopForm.tags.splice(index, 1)
  updatePreview()
}

// 显示标签输入框
const showTagInput = () => {
  tagInputVisible.value = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

// 刷新预览
const refreshPreview = () => {
  updatePreview()
  ElMessage.success('预览已刷新')
}
</script>

<style scoped>
.shop-info-container {
  display: flex;
  height: 100vh;
  background-color: #f5f5f5;
}

/* 左侧管理面板 */
.management-panel {
  flex: 1;
  padding: 20px;
  background-color: white;
  overflow-y: auto;
  border-right: 1px solid #e4e7ed;
}

.panel-header {
  margin-bottom: 24px;
}

.panel-header h2 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.panel-subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.shop-form {
  max-width: 600px;
}

.form-section {
  margin-bottom: 20px;
}

.section-title {
  font-weight: 600;
  color: #303133;
}

.tag-item {
  margin-right: 8px;
  margin-bottom: 8px;
}

.tag-input {
  width: 100px;
  margin-right: 8px;
}

.add-tag-btn {
  border-style: dashed;
}

.form-actions {
  margin-top: 30px;
  text-align: right;
}

.form-actions .el-button {
  margin-left: 12px;
}

/* 轮播图管理样式 */
.carousel-upload-area {
  width: 100%;
}

.carousel-images {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.carousel-image-item {
  position: relative;
  width: 120px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid #e4e7ed;
  transition: all 0.3s ease;
}

.carousel-image-item:hover {
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.carousel-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.carousel-image-item:hover .image-overlay {
  opacity: 1;
}

.image-order {
  position: absolute;
  top: 4px;
  left: 4px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

.carousel-upload-btn {
  width: 120px;
  height: 80px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #999;
}

.carousel-upload-btn:hover {
  border-color: #409eff;
  color: #409eff;
}

.carousel-upload-btn p {
  margin: 4px 0 2px 0;
  font-size: 12px;
}

.carousel-upload-btn small {
  font-size: 10px;
  color: #ccc;
}

.carousel-tips {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 6px;
  border-left: 4px solid #409eff;
}

.carousel-tips p {
  margin: 0 0 4px 0;
  font-size: 12px;
  color: #666;
}

.carousel-tips p:last-child {
  margin-bottom: 0;
}

/* 地址级联选择器样式 */
.address-cascader-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.address-cascader {
  width: 100%;
}

/* 详细地址显示框样式 */
.detail-address-display {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff;
  min-height: 40px;
}

.detail-address-display:hover {
  border-color: #409eff;
}

.detail-address-display .address-text {
  color: #303133;
  font-size: 14px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-address-display .address-placeholder {
  color: #c0c4cc;
  font-size: 14px;
  flex: 1;
}

.detail-address-display .address-icon {
  color: #409eff;
  font-size: 16px;
  margin-left: 8px;
}

.detail-address-input {
  flex: 1;
}

.location-picker-btn {
  flex-shrink: 0;
  min-width: 100px;
}

.full-address-display {
  margin-top: 8px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
  border-left: 4px solid #409eff;
}

.full-address-display small {
  color: #666;
  font-size: 12px;
}

.location-coordinates {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
}

/* 地址输入框样式 */
.address-input-container {
  display: flex;
  gap: 8px;
  align-items: center;
}

.address-input-container .el-input {
  flex: 1;
}

.location-picker-btn {
  flex-shrink: 0;
  min-width: 100px;
}

.location-coordinates {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
}

/* 地图对话框样式 */
.location-picker-dialog .el-dialog__body {
  padding: 20px;
}

.map-container {
  height: 500px;
  display: flex;
  flex-direction: column;
}

.map-search {
  margin-bottom: 16px;
}

.location-map {
  flex: 1;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  min-height: 400px;
}

.selected-location-info {
  margin-top: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  border-left: 4px solid #409eff;
}

.location-details h4 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 14px;
}

.location-details p {
  margin: 4px 0;
  font-size: 13px;
  color: #666;
}

/* 轮播图预览样式 */
.banner-carousel {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.5s ease;
}

.banner-indicators {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.5);
  transition: background-color 0.3s ease;
}

.indicator.active {
  background-color: white;
}

.banner-placeholder {
  height: 200px;
  background: linear-gradient(135deg, #FF2442 0%, #FF6B6B 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}

.banner-placeholder p {
  margin: 8px 0 4px 0;
  font-size: 14px;
  opacity: 0.9;
}

.banner-placeholder small {
  font-size: 12px;
  opacity: 0.7;
}
.preview-panel {
  flex: 1;
  padding: 20px;
  background-color: #f8f9fa;
  overflow-y: auto;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.preview-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
  font-weight: 600;
}

/* 小程序模拟器 */
.miniprogram-simulator {
  display: flex;
  justify-content: center;
}

.phone-frame {
  width: 375px;
  height: 667px;
  background: linear-gradient(145deg, #e6e6e6, #ffffff);
  border-radius: 30px;
  padding: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.phone-screen {
  width: 100%;
  height: 100%;
  background-color: #ffffff;
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 状态栏 */
.status-bar {
  height: 44px;
  background-color: #000000;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  font-size: 14px;
  font-weight: 600;
}

.status-icons {
  display: flex;
  gap: 5px;
}

/* 小红书导航栏 */
.xhs-nav-bar {
  height: 44px;
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  border-bottom: 1px solid #f0f0f0;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
  color: #333333;
}

.back-icon {
  color: #666666;
}

/* 小红书内容区域 */
.xhs-content {
  flex: 1;
  overflow-y: auto;
  background-color: #f5f5f5;
}

/* 小红书轮播图区域 */
.xhs-banner-section {
  position: relative;
  height: 200px;
  background: linear-gradient(135deg, #FF2442 0%, #FF6B6B 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.banner-placeholder {
  text-align: center;
}

.banner-placeholder p {
  margin: 8px 0 0 0;
  font-size: 14px;
  opacity: 0.8;
}

.banner-indicators {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.5);
}

.indicator.active {
  background-color: white;
}

/* 小红书店铺信息卡片 */
.xhs-shop-card {
  background-color: white;
  margin: 15px;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.shop-header {
  margin-bottom: 16px;
}

.shop-name {
  margin: 0 0 12px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333333;
}

.shop-tags-section {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.tag-label {
  font-size: 14px;
  color: #666;
  margin-right: 8px;
}

.xhs-tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.xhs-tag {
  /* 使用设计令牌系统 - 高端极简风格 */
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  background: var(--surface-light);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-xs);
  border: 1px solid var(--border-light);
  display: inline-block;
  transition: var(--transition-base);
}

.shop-details {
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
}

.detail-label {
  font-size: 14px;
  color: #666;
  margin-right: 8px;
  min-width: 60px;
}

.detail-text {
  font-size: 14px;
  color: #333;
  flex: 1;
}

.xhs-map-btn {
  background: linear-gradient(135deg, #FF2442 0%, #FF6B6B 100%);
  border: none;
  color: white;
  font-size: 16px;
  padding: 6px;
  margin-left: 8px;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(255, 36, 66, 0.3);
}

/* 小红书公告卡片 - 品牌调性匹配配色 */
/* 符合需求 3.5: 采用与品牌调性匹配的配色，保持信息的清晰传达 */
.xhs-notice-card {
  background: linear-gradient(135deg, var(--surface-light, #FAFBFC) 0%, var(--surface-white, #FFFFFF) 100%);
  margin: 0 15px 15px;
  border-radius: var(--border-radius-base, 12rpx);
  padding: var(--spacing-lg, 24rpx);
  border: 2px solid var(--border-light, #E8E8E8);
  position: relative;
  box-shadow: var(--shadow-xs, 0 2rpx 8rpx rgba(0, 0, 0, 0.08));
  transition: var(--transition-base, all 0.3s ease);
}

.xhs-notice-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4rpx;
  background: linear-gradient(90deg, var(--brand-primary, #2C2C2C) 0%, var(--accent-gold, #D4AF37) 50%, var(--brand-primary, #2C2C2C) 100%);
  border-radius: var(--border-radius-base, 12rpx) var(--border-radius-base, 12rpx) 0 0;
}

.xhs-notice-card:hover {
  box-shadow: var(--shadow-base, 0 4rpx 20rpx rgba(0, 0, 0, 0.08));
  transform: translateY(-2rpx);
}

.notice-content {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm, 12rpx);
}

.notice-text {
  font-size: var(--font-size-base, 28rpx);
  color: var(--text-primary, #111111);
  line-height: 1.6;
  font-weight: var(--font-weight-medium, 500);
  
  /* 降级方案 */
  font-size: 14px;
  color: #111111;
  font-weight: 500;
}

/* 公告图标样式 */
.notice-text::before {
  content: '📢';
  margin-right: var(--spacing-xs, 8rpx);
  font-size: var(--font-size-lg, 32rpx);
  
  /* 降级方案 */
  margin-right: 8px;
  font-size: 16px;
}

/* 公告卡片变体 */
.xhs-notice-card--important {
  border-color: var(--accent-gold, #D4AF37);
  background: linear-gradient(135deg, rgba(212, 175, 55, 0.05) 0%, var(--surface-white, #FFFFFF) 100%);
}

.xhs-notice-card--important::before {
  background: var(--accent-gold, #D4AF37);
}

.xhs-notice-card--important .notice-text {
  color: var(--brand-primary, #2C2C2C);
  font-weight: var(--font-weight-semibold, 600);
  
  /* 降级方案 */
  color: #2C2C2C;
  font-weight: 600;
}

/* 紧急公告样式 */
.xhs-notice-card--urgent {
  border-color: #F5222D;
  background: linear-gradient(135deg, rgba(245, 34, 45, 0.05) 0%, var(--surface-white, #FFFFFF) 100%);
  animation: notice-pulse 2s ease-in-out infinite;
}

.xhs-notice-card--urgent::before {
  background: linear-gradient(90deg, #F5222D 0%, #FF4D4F 50%, #F5222D 100%);
}

.xhs-notice-card--urgent .notice-text {
  color: #F5222D;
  font-weight: var(--font-weight-semibold, 600);
  
  /* 降级方案 */
  font-weight: 600;
}

/* 公告动画 */
@keyframes notice-pulse {
  0%, 100% {
    box-shadow: var(--shadow-xs, 0 2rpx 8rpx rgba(0, 0, 0, 0.08));
  }
  50% {
    box-shadow: 0 4rpx 16rpx rgba(245, 34, 45, 0.2);
  }
}

/* 响应式适配 */
@media screen and (max-width: 480px) {
  .xhs-notice-card {
    margin: 0 var(--spacing-base, 16rpx) var(--spacing-base, 16rpx);
    padding: var(--spacing-base, 16rpx);
    
    /* 降级方案 */
    margin: 0 12px 12px;
    padding: 16px;
  }
  
  .notice-text {
    font-size: var(--font-size-sm, 24rpx);
    
    /* 降级方案 */
    font-size: 13px;
  }
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .xhs-notice-card {
    background: linear-gradient(135deg, var(--surface-color) 0%, var(--background-secondary) 100%);
    border-color: var(--border-color);
  }
  
  .notice-text {
    color: var(--text-primary);
  }
}

/* 小红书Tab导航 */
.xhs-tab-navigation {
  background: #ffffff;
  border-bottom: 1px solid #f0f0f0;
  margin: 0 15px;
  border-radius: 12px 12px 0 0;
}

.tab-container {
  display: flex;
  padding: 0;
}

.tab-item {
  position: relative;
  padding: 15px 10px;
  text-align: center;
  flex: 1;
  min-width: 0;
}

.tab-text {
  font-size: 13px;
  color: #666;
  transition: color 0.3s;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tab-item.active .tab-text {
  color: #FF2442;
  font-weight: bold;
}

.tab-line {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 2px;
  background: #FF2442;
  border-radius: 1px;
}

/* 小红书Tab内容 */
.xhs-tab-content {
  background: white;
  margin: 0 15px 15px;
  border-radius: 0 0 12px 12px;
  padding: 40px 20px;
  text-align: center;
  border-top: 1px solid #f0f0f0;
}

.content-placeholder {
  color: #999;
}

.content-placeholder p {
  margin: 8px 0 4px 0;
  font-size: 14px;
}

.content-placeholder small {
  font-size: 12px;
  color: #ccc;
}
</style>