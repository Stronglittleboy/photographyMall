<template>
  <div class="shop-images">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>轮播图管理</span>
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
          >
            <el-button type="primary">
              <el-icon><Plus /></el-icon>
              上传图片
            </el-button>
          </el-upload>
        </div>
      </template>
      
      <div class="images-grid">
        <div
          v-for="(image, index) in images"
          :key="image.id"
          class="image-item"
        >
          <div class="image-wrapper">
            <img :src="image.url" :alt="image.name" />
            <div class="image-overlay">
              <el-button
                type="primary"
                size="small"
                circle
                @click="previewImage(image)"
              >
                <el-icon><View /></el-icon>
              </el-button>
              <el-button
                type="danger"
                size="small"
                circle
                @click="deleteImage(image)"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          <div class="image-info">
            <p class="image-name">{{ image.name }}</p>
            <p class="image-order">排序: {{ index + 1 }}</p>
          </div>
        </div>
        
        <div class="upload-placeholder" v-if="images.length === 0">
          <el-icon size="48"><Picture /></el-icon>
          <p>暂无轮播图，点击上传按钮添加</p>
        </div>
      </div>
    </el-card>
    
    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="60%">
      <div class="preview-container">
        <img :src="previewImageData.url" :alt="previewImageData.name" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getShopImages, deleteShopImage } from '@/api/shop'

const images = ref([
  {
    id: 1,
    name: '店铺门头',
    url: '/img/微信图片_20251218140937_180_1433.jpg'
  },
  {
    id: 2,
    name: '拍摄场景',
    url: '/img/微信图片_20251218140938_181_1433.jpg'
  },
  {
    id: 3,
    name: '作品展示',
    url: '/img/微信图片_20251218140939_182_1433.jpg'
  }
])

const previewVisible = ref(false)
const previewImageData = ref({})

const uploadUrl = computed(() => '/api/v1/shop/images')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('admin_token')}`
}))

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  ElMessage.success('上传成功')
  loadImages()
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const previewImage = (image) => {
  previewImageData.value = image
  previewVisible.value = true
}

const deleteImage = async (image) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除图片 "${image.name}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteShopImage(image.id)
    ElMessage.success('删除成功')
    loadImages()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const loadImages = async () => {
  try {
    const data = await getShopImages()
    images.value = data
  } catch (error) {
    console.error('加载图片失败:', error)
  }
}

onMounted(() => {
  loadImages()
})
</script>

<style scoped>
.shop-images {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.images-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  min-height: 200px;
}

.image-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.image-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.image-wrapper {
  position: relative;
  height: 150px;
  overflow: hidden;
}

.image-wrapper img {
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
  gap: 10px;
  opacity: 0;
  transition: opacity 0.3s;
}

.image-wrapper:hover .image-overlay {
  opacity: 1;
}

.image-info {
  padding: 10px;
  background: #f5f7fa;
}

.image-name {
  font-size: 14px;
  font-weight: bold;
  margin: 0 0 5px 0;
  color: #333;
}

.image-order {
  font-size: 12px;
  color: #666;
  margin: 0;
}

.upload-placeholder {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  padding: 40px;
}

.preview-container {
  text-align: center;
}

.preview-container img {
  max-width: 100%;
  max-height: 60vh;
  object-fit: contain;
}
</style>