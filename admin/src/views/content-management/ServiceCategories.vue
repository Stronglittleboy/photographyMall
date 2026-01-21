<template>
  <ContentManagementLayout
    title="服务分类管理"
    subtitle="管理摄影服务的分类，修改后右侧小程序页面会实时更新"
    :nav-title="previewData.shopName"
    @refresh-preview="refreshPreview"
  >
    <template #content>
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="100px"
        class="category-form"
      >
        <!-- 分类管理 -->
        <el-card class="form-section">
          <template #header>
            <div class="section-header">
              <span class="section-title">服务分类</span>
              <el-button type="primary" size="small" @click="addCategory">
                <el-icon><Plus /></el-icon>
                添加分类
              </el-button>
            </div>
          </template>

          <div class="category-list">
            <div
              v-for="(category, index) in categoryForm.categories"
              :key="index"
              class="category-item"
            >
              <div class="category-content">
                <div class="category-icon">
                  <el-input
                    v-model="category.icon"
                    placeholder="图标 emoji"
                    style="width: 60px"
                    maxlength="2"
                  />
                </div>
                <div class="category-info">
                  <el-input
                    v-model="category.name"
                    placeholder="分类名称"
                    @input="updatePreview"
                  />
                  <el-input
                    v-model="category.description"
                    placeholder="分类描述（可选）"
                    @input="updatePreview"
                    style="margin-top: 8px"
                  />
                </div>
                <div class="category-actions">
                  <el-button
                    type="danger"
                    size="small"
                    circle
                    @click="removeCategory(index)"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              
              <!-- 排序控制 -->
              <div class="category-sort">
                <el-button
                  size="small"
                  :disabled="index === 0"
                  @click="moveCategory(index, -1)"
                >
                  <el-icon><ArrowUp /></el-icon>
                </el-button>
                <el-button
                  size="small"
                  :disabled="index === categoryForm.categories.length - 1"
                  @click="moveCategory(index, 1)"
                >
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
              </div>
            </div>
          </div>

          <div v-if="categoryForm.categories.length === 0" class="empty-state">
            <el-icon size="48"><FolderOpened /></el-icon>
            <p>暂无服务分类</p>
            <el-button type="primary" @click="addCategory">添加第一个分类</el-button>
          </div>
        </el-card>

        <div class="form-actions">
          <el-button @click="resetForm">重置</el-button>
          <el-button type="primary" @click="saveCategories" :loading="saving">
            保存修改
          </el-button>
        </div>
      </el-form>
    </template>

    <template #preview>
      <!-- Tab导航 -->
      <div class="xhs-tab-navigation">
        <div class="tab-container">
          <div class="tab-item">
            <span class="tab-text">优惠折扣</span>
          </div>
          <div class="tab-item active">
            <span class="tab-text">商品分类</span>
            <div class="tab-line"></div>
          </div>
          <div class="tab-item">
            <span class="tab-text">预约服务</span>
          </div>
          <div class="tab-item">
            <span class="tab-text">商家信息</span>
          </div>
        </div>
      </div>

      <!-- 分类内容预览 -->
      <div class="xhs-categories-content">
        <div v-if="previewData.categories.length > 0" class="categories-grid">
          <div
            v-for="category in previewData.categories"
            :key="category.name"
            class="category-card"
          >
            <div class="category-icon-display">{{ category.icon || '📷' }}</div>
            <div class="category-name">{{ category.name }}</div>
            <div v-if="category.description" class="category-desc">{{ category.description }}</div>
          </div>
        </div>
        <div v-else class="categories-placeholder">
          <el-icon size="40"><FolderOpened /></el-icon>
          <p>暂无服务分类</p>
          <small>请在左侧添加服务分类</small>
        </div>
      </div>
    </template>
  </ContentManagementLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Delete,
  ArrowUp,
  ArrowDown,
  FolderOpened
} from '@element-plus/icons-vue'
import ContentManagementLayout from '@/components/ContentManagementLayout.vue'
import { getServiceCategories, updateServiceCategories } from '@/api/services'

// 表单引用
const categoryFormRef = ref()

// 表单数据
const categoryForm = reactive({
  categories: []
})

// 预览数据
const previewData = reactive({
  shopName: '蔓莎公主摄影工作室',
  categories: []
})

// 加载状态
const saving = ref(false)

// 表单验证规则
const categoryRules = {
  // 可以添加验证规则
}

// 页面加载时获取数据
onMounted(async () => {
  await loadCategories()
})

// 加载分类数据
const loadCategories = async () => {
  try {
    const response = await getServiceCategories()
    if (response.success) {
      categoryForm.categories = response.data || []
      updatePreview()
    } else {
      ElMessage.error(response.message || '加载分类数据失败')
    }
  } catch (error) {
    console.error('加载分类数据失败:', error)
    ElMessage.error('加载分类数据失败')
    // 使用默认数据作为后备
    categoryForm.categories = [
      { icon: '👰', name: '婚纱摄影', description: '专业婚纱照拍摄' },
      { icon: '👶', name: '儿童摄影', description: '可爱宝宝写真' },
      { icon: '👨‍👩‍👧‍👦', name: '全家福', description: '温馨家庭合影' }
    ]
    updatePreview()
  }
}

// 更新预览数据
const updatePreview = () => {
  previewData.categories = [...categoryForm.categories]
}

// 添加分类
const addCategory = () => {
  categoryForm.categories.push({
    icon: '',
    name: '',
    description: ''
  })
  updatePreview()
}

// 删除分类
const removeCategory = (index) => {
  categoryForm.categories.splice(index, 1)
  updatePreview()
  ElMessage.success('分类删除成功')
}

// 移动分类
const moveCategory = (index, direction) => {
  const newIndex = index + direction
  if (newIndex >= 0 && newIndex < categoryForm.categories.length) {
    const temp = categoryForm.categories[index]
    categoryForm.categories[index] = categoryForm.categories[newIndex]
    categoryForm.categories[newIndex] = temp
    updatePreview()
  }
}

// 保存分类
const saveCategories = async () => {
  try {
    await categoryFormRef.value.validate()
    
    saving.value = true
    const response = await updateServiceCategories(categoryForm.categories)
    if (response.success) {
      ElMessage.success('分类保存成功')
      updatePreview()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存分类失败:', error)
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
    
    categoryFormRef.value.resetFields()
    await loadCategories()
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
.category-form {
  max-width: 600px;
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

.category-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.category-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  background: #fafafa;
}

.category-content {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.category-icon {
  flex-shrink: 0;
}

.category-info {
  flex: 1;
}

.category-actions {
  flex-shrink: 0;
}

.category-sort {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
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

.xhs-categories-content {
  background: white;
  margin: 0 15px 15px;
  border-radius: 0 0 12px 12px;
  padding: 20px;
  min-height: 300px;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.category-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  border: 1px solid #e9ecef;
  transition: all 0.3s ease;
}

.category-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.category-icon-display {
  font-size: 32px;
  margin-bottom: 8px;
}

.category-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.category-desc {
  font-size: 12px;
  color: #666;
  line-height: 1.4;
}

.categories-placeholder {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.categories-placeholder p {
  margin: 16px 0 8px 0;
  font-size: 16px;
}

.categories-placeholder small {
  font-size: 14px;
  color: #ccc;
}
</style>