<template>
  <div class="feedback-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户反馈管理</span>
          <div class="header-actions">
            <el-select v-model="statusFilter" placeholder="处理状态" style="width: 120px; margin-right: 10px;">
              <el-option label="全部" value="" />
              <el-option label="待处理" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已解决" value="resolved" />
              <el-option label="已关闭" value="closed" />
            </el-select>
            <el-select v-model="typeFilter" placeholder="反馈类型" style="width: 120px; margin-right: 10px;">
              <el-option label="全部" value="" />
              <el-option label="服务投诉" value="complaint" />
              <el-option label="功能建议" value="suggestion" />
              <el-option label="技术问题" value="technical" />
              <el-option label="其他" value="other" />
            </el-select>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="feedbacks" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="customerName" label="客户姓名" width="100" />
        <el-table-column prop="customerPhone" label="联系电话" width="120" />
        <el-table-column prop="type" label="反馈类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="反馈标题" />
        <el-table-column prop="status" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="getPriorityColor(row.priority)" size="small">
              {{ getPriorityText(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              size="small" 
              type="primary" 
              @click="handleReply(row)"
              v-if="row.status !== 'closed'"
            >
              回复
            </el-button>
            <el-button 
              size="small" 
              type="success" 
              @click="handleResolve(row)"
              v-if="row.status === 'processing'"
            >
              解决
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 反馈详情对话框 -->
    <el-dialog v-model="detailVisible" title="反馈详情" width="60%">
      <div v-if="selectedFeedback" class="feedback-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="反馈ID">{{ selectedFeedback.id }}</el-descriptions-item>
          <el-descriptions-item label="反馈类型">
            <el-tag :type="getTypeColor(selectedFeedback.type)">
              {{ getTypeText(selectedFeedback.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="客户姓名">{{ selectedFeedback.customerName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ selectedFeedback.customerPhone }}</el-descriptions-item>
          <el-descriptions-item label="处理状态">
            <el-tag :type="getStatusColor(selectedFeedback.status)">
              {{ getStatusText(selectedFeedback.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="getPriorityColor(selectedFeedback.priority)">
              {{ getPriorityText(selectedFeedback.priority) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="反馈标题" :span="2">{{ selectedFeedback.title }}</el-descriptions-item>
          <el-descriptions-item label="反馈内容" :span="2">
            <div class="feedback-content">{{ selectedFeedback.content }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ selectedFeedback.createTime }}</el-descriptions-item>
          <el-descriptions-item label="最后更新">{{ selectedFeedback.updateTime }}</el-descriptions-item>
        </el-descriptions>
        
        <!-- 回复记录 -->
        <div v-if="selectedFeedback.replies && selectedFeedback.replies.length > 0" style="margin-top: 20px;">
          <h4>回复记录</h4>
          <div v-for="reply in selectedFeedback.replies" :key="reply.id" class="reply-item">
            <div class="reply-header">
              <span class="reply-author">{{ reply.adminName }}</span>
              <span class="reply-time">{{ reply.createTime }}</span>
            </div>
            <div class="reply-content">{{ reply.content }}</div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 回复对话框 -->
    <el-dialog v-model="replyVisible" title="回复反馈" width="50%">
      <el-form ref="replyFormRef" :model="replyForm" :rules="replyRules" label-width="100px">
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="replyForm.status" placeholder="请选择处理状态">
            <el-option label="处理中" value="processing" />
            <el-option label="已解决" value="resolved" />
            <el-option label="已关闭" value="closed" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="回复内容" prop="content">
          <el-input
            v-model="replyForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入回复内容"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReply" :loading="replyLoading">
          提交回复
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useListRefresh } from '@/composables/useDataRefresh'
import { REFRESH_EVENTS, refresh } from '@/utils/refreshBus'

const statusFilter = ref('')
const typeFilter = ref('')
const detailVisible = ref(false)
const replyVisible = ref(false)
const selectedFeedback = ref(null)
const replyLoading = ref(false)
const replyFormRef = ref()

const replyForm = reactive({
  status: '',
  content: ''
})

const replyRules = {
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
  content: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

const feedbacks = ref([
  {
    id: 1,
    customerName: '张三',
    customerPhone: '13800138000',
    type: 'complaint',
    title: '服务态度问题',
    content: '摄影师态度不够热情，拍摄过程中缺乏指导，希望改进服务质量。',
    status: 'pending',
    priority: 'high',
    createTime: '2025-12-18 10:30:00',
    updateTime: '2025-12-18 10:30:00',
    replies: []
  },
  {
    id: 2,
    customerName: '李四',
    customerPhone: '13800138001',
    type: 'suggestion',
    title: '建议增加更多拍摄风格',
    content: '希望能够增加更多的拍摄风格选择，比如复古风、日系风等。',
    status: 'processing',
    priority: 'medium',
    createTime: '2025-12-18 11:15:00',
    updateTime: '2025-12-18 14:20:00',
    replies: [
      {
        id: 1,
        adminName: '管理员',
        content: '感谢您的建议，我们会考虑增加更多拍摄风格。',
        createTime: '2025-12-18 14:20:00'
      }
    ]
  },
  {
    id: 3,
    customerName: '王五',
    customerPhone: '13800138002',
    type: 'technical',
    title: '小程序预约功能异常',
    content: '在小程序中预约时，选择时间后无法提交，请检查技术问题。',
    status: 'resolved',
    priority: 'high',
    createTime: '2025-12-17 14:20:00',
    updateTime: '2025-12-17 16:30:00',
    replies: [
      {
        id: 2,
        adminName: '技术支持',
        content: '问题已修复，请重新尝试预约功能。',
        createTime: '2025-12-17 16:30:00'
      }
    ]
  }
])

// 使用列表刷新组合式函数
const { 
  loading, 
  refresh: refreshData, 
  refreshImmediate,
  currentPage,
  pageSize,
  total,
  handlePageChange,
  handleSizeChange,
  search: searchFeedbacks
} = useListRefresh(async (params) => {
  // 这里应该调用真实的反馈API
  console.log('加载反馈数据，参数:', params)
  
  // 模拟API调用，包含搜索和分页逻辑
  let filteredFeedbacks = [...feedbacks.value]
  
  // 状态过滤
  if (statusFilter.value) {
    filteredFeedbacks = filteredFeedbacks.filter(feedback => feedback.status === statusFilter.value)
  }
  
  // 类型过滤
  if (typeFilter.value) {
    filteredFeedbacks = filteredFeedbacks.filter(feedback => feedback.type === typeFilter.value)
  }
  
  // 分页处理
  const start = (params.page - 1) * params.size
  const end = start + params.size
  const paginatedFeedbacks = filteredFeedbacks.slice(start, end)
  
  return {
    data: paginatedFeedbacks,
    total: filteredFeedbacks.length,
    current: params.page
  }
}, {
  refreshEvents: [REFRESH_EVENTS.FEEDBACK] // 监听反馈刷新事件
})

const getTypeColor = (type) => {
  const colorMap = {
    'complaint': 'danger',
    'suggestion': 'primary',
    'technical': 'warning',
    'other': 'info'
  }
  return colorMap[type] || 'info'
}

const getTypeText = (type) => {
  const textMap = {
    'complaint': '服务投诉',
    'suggestion': '功能建议',
    'technical': '技术问题',
    'other': '其他'
  }
  return textMap[type] || type
}

const getStatusColor = (status) => {
  const colorMap = {
    'pending': 'warning',
    'processing': 'primary',
    'resolved': 'success',
    'closed': 'info'
  }
  return colorMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'pending': '待处理',
    'processing': '处理中',
    'resolved': '已解决',
    'closed': '已关闭'
  }
  return textMap[status] || status
}

const getPriorityColor = (priority) => {
  const colorMap = {
    'low': 'info',
    'medium': 'warning',
    'high': 'danger'
  }
  return colorMap[priority] || 'info'
}

const getPriorityText = (priority) => {
  const textMap = {
    'low': '低',
    'medium': '中',
    'high': '高'
  }
  return textMap[priority] || priority
}

const handleSearch = () => {
  // 使用搜索功能，传入当前的过滤条件
  const searchParams = {}
  
  if (statusFilter.value) {
    searchParams.status = statusFilter.value
  }
  
  if (typeFilter.value) {
    searchParams.type = typeFilter.value
  }
  
  searchFeedbacks(searchParams)
}

const handleView = (row) => {
  selectedFeedback.value = row
  detailVisible.value = true
}

const handleReply = (row) => {
  selectedFeedback.value = row
  replyForm.status = row.status === 'pending' ? 'processing' : row.status
  replyForm.content = ''
  replyVisible.value = true
}

const handleResolve = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要将反馈 "${row.title}" 标记为已解决吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用解决API
    row.status = 'resolved'
    row.updateTime = new Date().toLocaleString()
    ElMessage.success('反馈已标记为已解决')
    
    // 操作成功后刷新数据
    refreshImmediate()
    // 触发刷新事件通知其他组件
    refresh.feedback()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleSubmitReply = async () => {
  if (!replyFormRef.value) return
  
  try {
    await replyFormRef.value.validate()
    replyLoading.value = true
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新反馈状态和添加回复
    selectedFeedback.value.status = replyForm.status
    selectedFeedback.value.updateTime = new Date().toLocaleString()
    
    if (!selectedFeedback.value.replies) {
      selectedFeedback.value.replies = []
    }
    
    selectedFeedback.value.replies.push({
      id: Date.now(),
      adminName: '管理员',
      content: replyForm.content,
      createTime: new Date().toLocaleString()
    })
    
    ElMessage.success('回复提交成功')
    replyVisible.value = false
    
    // 回复成功后刷新数据
    refreshImmediate()
    // 触发刷新事件通知其他组件
    refresh.feedback()
  } catch (error) {
    ElMessage.error('回复提交失败')
  } finally {
    replyLoading.value = false
  }
}
</script>

<style scoped>
.feedback-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.feedback-detail {
  padding: 10px 0;
}

.feedback-detail h4 {
  margin: 20px 0 10px 0;
  color: #333;
}

.feedback-content {
  line-height: 1.6;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.reply-item {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 10px;
  padding: 15px;
  background-color: #fafafa;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
}

.reply-author {
  font-weight: bold;
  color: #409eff;
}

.reply-time {
  font-size: 12px;
  color: #909399;
}

.reply-content {
  line-height: 1.6;
  color: #333;
}
</style>