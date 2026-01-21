<template>
  <ContentManagementLayout
    title="优惠活动管理"
    subtitle="管理店铺优惠活动，修改后右侧小程序页面会实时更新"
    :nav-title="previewData.shopName"
    @refresh-preview="refreshPreview"
  >
    <template #content>
      <el-form
        ref="discountFormRef"
        :model="discountForm"
        :rules="discountRules"
        label-width="100px"
        class="discount-form"
      >
        <!-- 优惠活动管理 -->
        <el-card class="form-section">
          <template #header>
            <div class="section-header">
              <span class="section-title">优惠活动</span>
              <el-button type="primary" size="small" @click="addDiscount">
                <el-icon><Plus /></el-icon>
                添加活动
              </el-button>
            </div>
          </template>

          <div class="discount-list">
            <div
              v-for="(discount, index) in discountForm.discounts"
              :key="index"
              class="discount-item"
            >
              <div class="discount-header">
                <el-input
                  v-model="discount.title"
                  placeholder="活动标题"
                  @input="updatePreview"
                  class="discount-title-input"
                />
                <el-select
                  v-model="discount.type"
                  placeholder="优惠类型"
                  @change="updatePreview"
                  style="width: 120px"
                >
                  <el-option label="满减" value="full_reduction" />
                  <el-option label="折扣" value="discount" />
                  <el-option label="限时特价" value="special_price" />
                  <el-option label="新客优惠" value="new_customer" />
                </el-select>
                <el-button
                  type="danger"
                  size="small"
                  circle
                  @click="removeDiscount(index)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>

              <div class="discount-content">
                <!-- 活动描述 -->
                <el-input
                  v-model="discount.description"
                  type="textarea"
                  :rows="2"
                  placeholder="活动描述"
                  @input="updatePreview"
                  style="margin-bottom: 12px"
                />

                <!-- 优惠设置 -->
                <div class="discount-settings">
                  <div v-if="discount.type === 'full_reduction'" class="setting-row">
                    <span class="setting-label">满减设置：</span>
                    <el-input
                      v-model="discount.minAmount"
                      placeholder="满"
                      @input="updatePreview"
                      style="width: 100px"
                    >
                      <template #prepend>满</template>
                      <template #append>元</template>
                    </el-input>
                    <el-input
                      v-model="discount.reduceAmount"
                      placeholder="减"
                      @input="updatePreview"
                      style="width: 100px; margin-left: 8px"
                    >
                      <template #prepend>减</template>
                      <template #append>元</template>
                    </el-input>
                  </div>

                  <div v-if="discount.type === 'discount'" class="setting-row">
                    <span class="setting-label">折扣设置：</span>
                    <el-input
                      v-model="discount.discountRate"
                      placeholder="折扣"
                      @input="updatePreview"
                      style="width: 100px"
                    >
                      <template #append>折</template>
                    </el-input>
                  </div>

                  <div v-if="discount.type === 'special_price'" class="setting-row">
                    <span class="setting-label">特价设置：</span>
                    <el-input
                      v-model="discount.specialPrice"
                      placeholder="特价"
                      @input="updatePreview"
                      style="width: 120px"
                    >
                      <template #prepend>¥</template>
                    </el-input>
                  </div>

                  <div v-if="discount.type === 'new_customer'" class="setting-row">
                    <span class="setting-label">新客优惠：</span>
                    <el-input
                      v-model="discount.newCustomerDiscount"
                      placeholder="优惠金额"
                      @input="updatePreview"
                      style="width: 120px"
                    >
                      <template #prepend">¥</template>
                    </el-input>
                  </div>
                </div>

                <!-- 活动时间 -->
                <div class="time-settings">
                  <span class="setting-label">活动时间：</span>
                  <el-date-picker
                    v-model="discount.startTime"
                    type="datetime"
                    placeholder="开始时间"
                    @change="updatePreview"
                    style="width: 180px"
                  />
                  <span style="margin: 0 8px">至</span>
                  <el-date-picker
                    v-model="discount.endTime"
                    type="datetime"
                    placeholder="结束时间"
                    @change="updatePreview"
                    style="width: 180px"
                  />
                </div>

                <!-- 活动状态 -->
                <div class="status-settings">
                  <el-switch
                    v-model="discount.enabled"
                    @change="updatePreview"
                    active-text="启用"
                    inactive-text="禁用"
                  />
                </div>
              </div>

              <!-- 排序控制 -->
              <div class="discount-sort">
                <el-button
                  size="small"
                  :disabled="index === 0"
                  @click="moveDiscount(index, -1)"
                >
                  <el-icon><ArrowUp /></el-icon>
                </el-button>
                <el-button
                  size="small"
                  :disabled="index === discountForm.discounts.length - 1"
                  @click="moveDiscount(index, 1)"
                >
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
              </div>
            </div>
          </div>

          <div v-if="discountForm.discounts.length === 0" class="empty-state">
            <el-icon size="48"><PriceTag /></el-icon>
            <p>暂无优惠活动</p>
            <el-button type="primary" @click="addDiscount">添加第一个活动</el-button>
          </div>
        </el-card>

        <div class="form-actions">
          <el-button @click="resetForm">重置</el-button>
          <el-button type="primary" @click="saveDiscounts" :loading="saving">
            保存修改
          </el-button>
        </div>
      </el-form>
    </template>

    <template #preview>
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

      <!-- 优惠活动预览 -->
      <div class="xhs-discounts-content">
        <div v-if="previewData.discounts.length > 0" class="discounts-list">
          <div
            v-for="discount in previewData.discounts.filter(d => d.enabled)"
            :key="discount.title"
            class="discount-card"
          >
            <div class="discount-badge">
              <span v-if="discount.type === 'full_reduction'">满减</span>
              <span v-else-if="discount.type === 'discount'">折扣</span>
              <span v-else-if="discount.type === 'special_price'">特价</span>
              <span v-else-if="discount.type === 'new_customer'">新客</span>
            </div>
            <div class="discount-info">
              <div class="discount-title">{{ discount.title }}</div>
              <div class="discount-desc">{{ discount.description }}</div>
              <div class="discount-value">
                <span v-if="discount.type === 'full_reduction'">
                  满{{ discount.minAmount }}减{{ discount.reduceAmount }}
                </span>
                <span v-else-if="discount.type === 'discount'">
                  {{ discount.discountRate }}折优惠
                </span>
                <span v-else-if="discount.type === 'special_price'">
                  特价¥{{ discount.specialPrice }}
                </span>
                <span v-else-if="discount.type === 'new_customer'">
                  新客立减¥{{ discount.newCustomerDiscount }}
                </span>
              </div>
            </div>
            <div class="discount-action">
              <button class="use-btn">立即使用</button>
            </div>
          </div>
        </div>
        <div v-else class="discounts-placeholder">
          <el-icon size="40"><PriceTag /></el-icon>
          <p>暂无优惠活动</p>
          <small>请在左侧添加优惠活动</small>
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
  PriceTag
} from '@element-plus/icons-vue'
import ContentManagementLayout from '@/components/ContentManagementLayout.vue'
import { getDiscounts, updateDiscounts } from '@/api/discounts'

// 表单引用
const discountFormRef = ref()

// 表单数据
const discountForm = reactive({
  discounts: []
})

// 预览数据
const previewData = reactive({
  shopName: '蔓莎公主摄影工作室',
  discounts: []
})

// 加载状态
const saving = ref(false)

// 表单验证规则
const discountRules = {
  // 可以添加验证规则
}

// 页面加载时获取数据
onMounted(async () => {
  await loadDiscounts()
})

// 加载优惠数据
const loadDiscounts = async () => {
  try {
    const response = await getDiscounts()
    if (response.success) {
      discountForm.discounts = response.data || []
      updatePreview()
    } else {
      ElMessage.error(response.message || '加载优惠数据失败')
    }
  } catch (error) {
    console.error('加载优惠数据失败:', error)
    ElMessage.error('加载优惠数据失败')
    // 使用默认数据作为后备
    discountForm.discounts = [
      {
        title: '新客专享优惠',
        type: 'new_customer',
        description: '首次拍摄立享优惠，仅限新客户',
        newCustomerDiscount: '200',
        startTime: new Date(),
        endTime: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000),
        enabled: true
      },
      {
        title: '满减活动',
        type: 'full_reduction',
        description: '消费满额立减，优惠多多',
        minAmount: '2000',
        reduceAmount: '300',
        startTime: new Date(),
        endTime: new Date(Date.now() + 15 * 24 * 60 * 60 * 1000),
        enabled: true
      }
    ]
    updatePreview()
  }
}

// 更新预览数据
const updatePreview = () => {
  previewData.discounts = [...discountForm.discounts]
}

// 添加优惠
const addDiscount = () => {
  discountForm.discounts.push({
    title: '',
    type: 'full_reduction',
    description: '',
    minAmount: '',
    reduceAmount: '',
    discountRate: '',
    specialPrice: '',
    newCustomerDiscount: '',
    startTime: null,
    endTime: null,
    enabled: true
  })
  updatePreview()
}

// 删除优惠
const removeDiscount = (index) => {
  discountForm.discounts.splice(index, 1)
  updatePreview()
  ElMessage.success('优惠活动删除成功')
}

// 移动优惠
const moveDiscount = (index, direction) => {
  const newIndex = index + direction
  if (newIndex >= 0 && newIndex < discountForm.discounts.length) {
    const temp = discountForm.discounts[index]
    discountForm.discounts[index] = discountForm.discounts[newIndex]
    discountForm.discounts[newIndex] = temp
    updatePreview()
  }
}

// 保存优惠
const saveDiscounts = async () => {
  try {
    await discountFormRef.value.validate()
    
    saving.value = true
    const response = await updateDiscounts(discountForm.discounts)
    if (response.success) {
      ElMessage.success('优惠活动保存成功')
      updatePreview()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存优惠失败:', error)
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
    
    discountFormRef.value.resetFields()
    await loadDiscounts()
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
.discount-form {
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

.discount-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.discount-item {
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  padding: 20px;
  background: #fafafa;
}

.discount-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.discount-title-input {
  flex: 1;
}

.discount-content {
  margin-bottom: 16px;
}

.discount-settings {
  margin-bottom: 12px;
}

.setting-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.setting-label {
  font-size: 14px;
  color: #666;
  margin-right: 8px;
  min-width: 80px;
}

.time-settings {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.status-settings {
  display: flex;
  align-items: center;
}

.discount-sort {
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

.xhs-discounts-content {
  background: white;
  margin: 0 15px 15px;
  border-radius: 0 0 12px 12px;
  padding: 20px;
  min-height: 300px;
}

.discounts-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.discount-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #FF2442 0%, #FF6B6B 100%);
  border-radius: 12px;
  padding: 16px;
  color: white;
  position: relative;
  overflow: hidden;
}

.discount-card::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 0;
  height: 0;
  border-left: 20px solid transparent;
  border-top: 20px solid rgba(255, 255, 255, 0.2);
}

.discount-badge {
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  margin-right: 12px;
}

.discount-info {
  flex: 1;
}

.discount-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.discount-desc {
  font-size: 12px;
  opacity: 0.9;
  margin-bottom: 4px;
}

.discount-value {
  font-size: 16px;
  font-weight: 600;
}

.discount-action {
  flex-shrink: 0;
}

.use-btn {
  background: white;
  color: #FF2442;
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.discounts-placeholder {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.discounts-placeholder p {
  margin: 16px 0 8px 0;
  font-size: 16px;
}

.discounts-placeholder small {
  font-size: 14px;
  color: #ccc;
}
</style>