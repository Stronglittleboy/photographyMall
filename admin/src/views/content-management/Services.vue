<template>
  <ContentManagementLayout
    title="服务项目管理"
    subtitle="管理摄影服务项目，修改后右侧小程序页面会实时更新"
    :nav-title="previewData.shopName"
    @refresh-preview="refreshPreview"
  >
    <template #content>
      <el-form
        ref="serviceFormRef"
        :model="serviceForm"
        :rules="serviceRules"
        label-width="100px"
        class="service-form"
      >
        <!-- 服务项目管理 -->
        <el-card class="form-section">
          <template #header>
            <div class="section-header">
              <span class="section-title">服务项目</span>
              <el-button type="primary" size="small" @click="addService">
                <el-icon><Plus /></el-icon>
                添加服务
              </el-button>
            </div>
          </template>

          <div class="service-list">
            <div
              v-for="(service, index) in serviceForm.services"
              :key="index"
              class="service-item"
            >
              <div class="service-header">
                <el-input
                  v-model="service.name"
                  placeholder="服务名称"
                  @input="updatePreview"
                  class="service-name-input"
                />
                <el-select
                  v-model="service.categoryId"
                  placeholder="选择分类"
                  @change="updatePreview"
                  style="width: 150px"
                >
                  <el-option
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :value="category.id"
                  />
                </el-select>
                <el-button
                  type="danger"
                  size="small"
                  circle
                  @click="removeService(index)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>

              <div class="service-content">
                <div class="service-left">
                  <!-- 服务图片 -->
                  <div class="service-image">
                    <img
                      v-if="service.image"
                      :src="service.image"
                      alt="服务图片"
                      class="image-preview"
                    />
                    <div v-else class="image-placeholder" @click="uploadServiceImage(index)">
                      <el-icon size="32"><Picture /></el-icon>
                      <p>点击上传图片</p>
                    </div>
                    <div v-if="service.image" class="image-overlay" @click="uploadServiceImage(index)">
                      <el-icon><Edit /></el-icon>
                    </div>
                  </div>
                </div>

                <div class="service-right">
                  <!-- 服务描述 -->
                  <el-input
                    v-model="service.description"
                    type="textarea"
                    :rows="3"
                    placeholder="服务描述"
                    @input="updatePreview"
                  />

                  <!-- 价格信息 -->
                  <div class="price-section">
                    <el-input
                      v-model="service.price"
                      placeholder="价格"
                      @input="updatePreview"
                      style="width: 120px"
                    >
                      <template #prepend>¥</template>
                    </el-input>
                    <el-input
                      v-model="service.originalPrice"
                      placeholder="原价（可选）"
                      @input="updatePreview"
                      style="width: 140px; margin-left: 12px"
                    >
                      <template #prepend>原价¥</template>
                    </el-input>
                  </div>

                  <!-- 服务标签 -->
                  <div class="service-tags">
                    <el-tag
                      v-for="(tag, tagIndex) in service.tags"
                      :key="tagIndex"
                      closable
                      @close="removeServiceTag(index, tagIndex)"
                      size="small"
                    >
                      {{ tag }}
                    </el-tag>
                    <el-input
                      v-if="service.tagInputVisible"
                      ref="tagInputRef"
                      v-model="service.tagInputValue"
                      size="small"
                      @keyup.enter="addServiceTag(index)"
                      @blur="addServiceTag(index)"
                      style="width: 80px"
                    />
                    <el-button
                      v-else
                      size="small"
                      @click="showServiceTagInput(index)"
                      style="margin-left: 8px"
                    >
                      + 标签
                    </el-button>
                  </div>
                </div>
              </div>

              <!-- 排序控制 -->
              <div class="service-sort">
                <el-button
                  size="small"
                  :disabled="index === 0"
                  @click="moveService(index, -1)"
                >
                  <el-icon><ArrowUp /></el-icon>
                </el-button>
                <el-button
                  size="small"
                  :disabled="index === serviceForm.services.length - 1"
                  @click="moveService(index, 1)"
                >
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
              </div>
            </div>
          </div>

          <div v-if="serviceForm.services.length === 0" class="empty-state">
            <el-icon size="48"><Camera /></el-icon>
            <p>暂无服务项目</p>
            <el-button type="primary" @click="addService">添加第一个服务</el-button>
          </div>
        </el-card>

        <div class="form-actions">
          <el-button @click="resetForm">重置</el-button>
          <el-button type="primary" @click="saveServices" :loading="saving">
            保存修改
          </el-button>
        </div>
      </el-form>

      <!-- 隐藏的文件上传 -->
      <input
        ref="imageUploadRef"
        type="file"
        accept="image/*"
        style="display: none"
        @change="handleImageUpload"
      />
    </template>

    <template #preview>
      <!-- Tab导航 -->
      <div class="xhs-tab-navigation">
        <div class="tab-container">
          <div class="tab-item">
            <span class="tab-text">优惠折扣</span>
          </div>
          <div class="tab-item">
            <span class="tab-text">商品分类</span>
          </div>
          <div class="tab-item active">
            <span class="tab-text">预约服务</span>
            <div class="tab-line"></div>
          </div>
          <div class="tab-item">
            <span class="tab-text">商家信息</span>
          </div>
        </div>
      </div>

      <!-- 服务项目预览 -->
      <div class="xhs-services-content">
        <div v-if="previewData.services.length > 0" class="services-list">
          <div
            v-for="service in previewData.services"
            :key="service.name"
            class="service-card"
          >
            <div class="service-image-preview">
              <img
                v-if="service.image"
                :src="service.image"
                alt="服务图片"
                class="service-img"
              />
              <div v-else class="service-img-placeholder">
                <el-icon size="24"><Camera /></el-icon>
              </div>
            </div>
            <div class="service-info">
              <div class="service-title">{{ service.name }}</div>
              <div class="service-desc">{{ service.description || '暂无描述' }}</div>
              <div class="service-price">
                <span class="current-price">¥{{ service.price || '0' }}</span>
                <span v-if="service.originalPrice" class="original-price">¥{{ service.originalPrice }}</span>
              </div>
              <div v-if="service.tags.length > 0" class="service-tags-preview">
                <span
                  v-for="tag in service.tags"
                  :key="tag"
                  class="service-tag"
                >
                  {{ tag }}
                </span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="services-placeholder">
          <el-icon size="40"><Camera /></el-icon>
          <p>暂无服务项目</p>
          <small>请在左侧添加服务项目</small>
        </div>
      </div>
    </template>
  </ContentManagementLayout>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Delete,
  ArrowUp,
  ArrowDown,
  Picture,
  Edit,
  Camera
} from '@element-plus/icons-vue'
import ContentManagementLayout from '@/components/ContentManagementLayout.vue'
import { getServices, updateServices, getServiceCategories } from '@/api/services'

// 表单引用
const serviceFormRef = ref()
const tagInputRef = ref()
const imageUploadRef = ref()

// 当前上传图片的服务索引
const currentUploadIndex = ref(-1)

// 表单数据
const serviceForm = reactive({
  services: []
})

// 预览数据
const previewData = reactive({
  shopName: '蔓莎公主摄影工作室',
  services: []
})

// 分类数据
const categories = ref([])

// 加载状态
const saving = ref(false)

// 表单验证规则
const serviceRules = {
  // 可以添加验证规则
}

// 页面加载时获取数据
onMounted(async () => {
  await loadCategories()
  await loadServices()
})

// 加载分类数据
const loadCategories = async () => {
  try {
    const response = await getServiceCategories()
    if (response.success) {
      categories.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载分类数据失败')
      // 使用默认数据作为后备
      categories.value = [
        { id: 1, name: '婚纱摄影' },
        { id: 2, name: '儿童摄影' },
        { id: 3, name: '全家福' }
      ]
    }
  } catch (error) {
    console.error('加载分类数据失败:', error)
    categories.value = [
      { id: 1, name: '婚纱摄影' },
      { id: 2, name: '儿童摄影' },
      { id: 3, name: '全家福' }
    ]
  }
}

// 加载服务数据
const loadServices = async () => {
  try {
    const response = await getServices()
    if (response.success) {
      serviceForm.services = response.data || []
      updatePreview()
    } else {
      ElMessage.error(response.message || '加载服务数据失败')
    }
  } catch (error) {
    console.error('加载服务数据失败:', error)
    ElMessage.error('加载服务数据失败')
    // 使用默认数据作为后备
    serviceForm.services = [
      {
        name: '婚纱摄影套餐',
        categoryId: 1,
        description: '专业婚纱摄影，包含化妆造型、服装租赁、精修照片',
        price: '2999',
        originalPrice: '3999',
        image: '',
        tags: ['包化妆', '包造型', '精修'],
        tagInputVisible: false,
        tagInputValue: ''
      },
      {
        name: '儿童写真',
        categoryId: 2,
        description: '可爱宝宝写真，记录成长美好时光',
        price: '1299',
        originalPrice: '',
        image: '',
        tags: ['亲子', '可爱'],
        tagInputVisible: false,
        tagInputValue: ''
      }
    ]
    updatePreview()
  }
}

// 更新预览数据
const updatePreview = () => {
  previewData.services = [...serviceForm.services]
}

// 添加服务
const addService = () => {
  serviceForm.services.push({
    name: '',
    categoryId: '',
    description: '',
    price: '',
    originalPrice: '',
    image: '',
    tags: [],
    tagInputVisible: false,
    tagInputValue: ''
  })
  updatePreview()
}

// 删除服务
const removeService = (index) => {
  serviceForm.services.splice(index, 1)
  updatePreview()
  ElMessage.success('服务删除成功')
}

// 移动服务
const moveService = (index, direction) => {
  const newIndex = index + direction
  if (newIndex >= 0 && newIndex < serviceForm.services.length) {
    const temp = serviceForm.services[index]
    serviceForm.services[index] = serviceForm.services[newIndex]
    serviceForm.services[newIndex] = temp
    updatePreview()
  }
}

// 上传服务图片
const uploadServiceImage = (index) => {
  currentUploadIndex.value = index
  imageUploadRef.value?.click()
}

// 处理图片上传
const handleImageUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 检查文件大小和格式
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过2MB')
    return
  }

  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    ElMessage.warning('请选择JPG、PNG或WEBP格式的图片')
    return
  }

  // 使用FileReader预览图片
  const reader = new FileReader()
  reader.onload = (e) => {
    if (currentUploadIndex.value >= 0) {
      serviceForm.services[currentUploadIndex.value].image = e.target.result
      updatePreview()
      ElMessage.success('图片上传成功')
    }
  }
  reader.readAsDataURL(file)

  // 清空input
  event.target.value = ''
}

// 添加服务标签
const addServiceTag = (serviceIndex) => {
  const service = serviceForm.services[serviceIndex]
  const value = service.tagInputValue.trim()
  if (value && !service.tags.includes(value)) {
    service.tags.push(value)
    updatePreview()
  }
  service.tagInputVisible = false
  service.tagInputValue = ''
}

// 删除服务标签
const removeServiceTag = (serviceIndex, tagIndex) => {
  serviceForm.services[serviceIndex].tags.splice(tagIndex, 1)
  updatePreview()
}

// 显示标签输入框
const showServiceTagInput = (serviceIndex) => {
  serviceForm.services[serviceIndex].tagInputVisible = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

// 保存服务
const saveServices = async () => {
  try {
    await serviceFormRef.value.validate()
    
    saving.value = true
    const response = await updateServices(serviceForm.services)
    if (response.success) {
      ElMessage.success('服务保存成功')
      updatePreview()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存服务失败:', error)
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
    
    serviceFormRef.value.resetFields()
    await loadCategories()
    await loadServices()
  } catch {
    // 用户取消
  }
}

// 刷新预览
const refreshPreview = () => {
  updatePreview()
  ElMessage.success('预览已刷新')
}
</script>

<style scoped>
.service-form {
  max-width: 700px;
}

.form-section {
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  font-weight: 600;
  color: #303133;
}

.service-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.service-item {
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  padding: 20px;
  background: #fafafa;
}

.service-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.service-name-input {
  flex: 1;
}

.service-content {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.service-left {
  flex-shrink: 0;
}

.service-image {
  position: relative;
  width: 120px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px dashed #d9d9d9;
  cursor: pointer;
}

.image-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  background: #f5f5f5;
}

.image-placeholder p {
  margin: 4px 0 0 0;
  font-size: 12px;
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
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
}

.service-image:hover .image-overlay {
  opacity: 1;
}

.service-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.price-section {
  display: flex;
  align-items: center;
}

.service-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.service-sort {
  display: flex;
  justify-content: center;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #e4e7ed;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-state p {
  margin: 16px 0;
  font-size: 16px;
}

.form-actions {
  margin-top: 30px;
  text-align: right;
}

.form-actions .el-button {
  margin-left: 12px;
}

/* 预览样式 */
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

.xhs-services-content {
  background: white;
  margin: 0 15px 15px;
  border-radius: 0 0 12px 12px;
  padding: 20px;
  min-height: 300px;
}

.services-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.service-card {
  display: flex;
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e9ecef;
}

.service-image-preview {
  flex-shrink: 0;
  width: 80px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  margin-right: 12px;
}

.service-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.service-img-placeholder {
  width: 100%;
  height: 100%;
  background: #e9ecef;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.service-info {
  flex: 1;
}

.service-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.service-desc {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.4;
}

.service-price {
  margin-bottom: 8px;
}

.current-price {
  font-size: 16px;
  font-weight: 600;
  color: #FF2442;
}

.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
  margin-left: 8px;
}

.service-tags-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.service-tag {
  font-size: 10px;
  color: #666;
  background: #f0f0f0;
  padding: 2px 6px;
  border-radius: 4px;
}

.services-placeholder {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.services-placeholder p {
  margin: 16px 0 8px 0;
  font-size: 16px;
}

.services-placeholder small {
  font-size: 14px;
  color: #ccc;
}
</style>