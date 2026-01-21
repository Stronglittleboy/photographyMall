<template>
  <div class="service-discounts">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>优惠活动管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加活动
          </el-button>
        </div>
      </template>
      
      <el-table :data="discounts" style="width: 100%" v-loading="loading">
        <el-table-column prop="title" label="活动标题" />
        <el-table-column prop="serviceName" label="关联服务" width="150" />
        <el-table-column prop="discountType" label="优惠类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.discountType === 'percentage' ? 'success' : 'warning'">
              {{ row.discountType === 'percentage' ? '折扣' : '减价' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="discountValue" label="优惠力度" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useDataRefresh } from '@/composables/useDataRefresh'
import { REFRESH_EVENTS, refresh } from '@/utils/refreshBus'

const discounts = ref([
  {
    id: 1,
    title: '新年特惠婚纱摄影',
    serviceName: '经典婚纱摄影',
    discountType: 'percentage',
    discountValue: '2.5折',
    startTime: '2025-01-01 00:00:00',
    endTime: '2025-01-31 23:59:59',
    status: '进行中'
  },
  {
    id: 2,
    title: '写真摄影限时优惠',
    serviceName: '个性写真',
    discountType: 'amount',
    discountValue: '减500元',
    startTime: '2025-12-15 00:00:00',
    endTime: '2025-12-31 23:59:59',
    status: '进行中'
  },
  {
    id: 3,
    title: '证件照特价活动',
    serviceName: '证件照',
    discountType: 'percentage',
    discountValue: '3折',
    startTime: '2025-12-01 00:00:00',
    endTime: '2025-12-20 23:59:59',
    status: '即将结束'
  }
])

// 使用数据刷新组合式函数
const { loading, refresh: refreshData, refreshImmediate } = useDataRefresh(async () => {
  // 这里应该调用真实的API加载优惠活动数据
  console.log('加载优惠活动数据')
  // 模拟API调用
  // const data = await getServiceDiscounts()
  // discounts.value = data
}, {
  refreshEvents: [REFRESH_EVENTS.SERVICE_DISCOUNTS] // 监听优惠活动刷新事件
})

const getStatusType = (status) => {
  const typeMap = {
    '进行中': 'success',
    '即将开始': 'warning',
    '即将结束': 'danger',
    '已结束': 'info'
  }
  return typeMap[status] || 'info'
}

const handleAdd = () => {
  ElMessage.info('添加功能开发中...')
  // 添加成功后应该刷新数据
  // refreshImmediate()
  // refresh.serviceDiscounts()
}

const handleEdit = (row) => {
  ElMessage.info('编辑功能开发中...')
  // 编辑成功后应该刷新数据
  // refreshImmediate()
  // refresh.serviceDiscounts()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除活动 "${row.title}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用删除API
    console.log('删除优惠活动:', row.id)
    ElMessage.success('删除成功')
    
    // 删除成功后立即刷新数据
    refreshImmediate()
    // 同时触发刷新事件通知其他组件
    refresh.serviceDiscounts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}
</script>

<style scoped>
.service-discounts {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>