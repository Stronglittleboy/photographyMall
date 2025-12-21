<template>
  <div class="feedback-list">
    <el-card>
      <template #header>
        <span>反馈管理</span>
      </template>
      
      <el-table :data="feedbacks" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="customerName" label="客户姓名" width="100" />
        <el-table-column prop="customerPhone" label="联系电话" width="120" />
        <el-table-column prop="content" label="反馈内容" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已处理' ? 'success' : 'warning'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              size="small" 
              type="success" 
              @click="handleProcess(row)"
              v-if="row.status === '待处理'"
            >
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const feedbacks = ref([
  {
    id: 1,
    customerName: '张三',
    customerPhone: '13800138000',
    content: '服务很好，摄影师很专业，拍摄效果超出预期！',
    status: '已处理',
    createTime: '2025-12-18 10:30:00'
  },
  {
    id: 2,
    customerName: '李四',
    customerPhone: '13800138001',
    content: '希望能增加更多的拍摄场景选择',
    status: '待处理',
    createTime: '2025-12-18 11:15:00'
  },
  {
    id: 3,
    customerName: '王五',
    customerPhone: '13800138002',
    content: '预约流程很方便，期待拍摄效果',
    status: '已处理',
    createTime: '2025-12-17 14:20:00'
  }
])

const handleView = (row) => {
  ElMessageBox.alert(row.content, '反馈详情', {
    confirmButtonText: '关闭'
  })
}

const handleProcess = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要标记为已处理吗？',
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    row.status = '已处理'
    ElMessage.success('处理成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
.feedback-list {
  padding: 20px;
}
</style>