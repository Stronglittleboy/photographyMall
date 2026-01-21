<template>
  <div class="appointment-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="margin-right: 10px;"
            />
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="appointments" style="width: 100%" v-loading="loading">
        <el-table-column prop="appointmentNo" label="预约号" width="150" />
        <el-table-column prop="serviceName" label="服务名称" />
        <el-table-column prop="customerName" label="客户姓名" width="100" />
        <el-table-column prop="customerPhone" label="联系电话" width="120" />
        <el-table-column prop="appointmentTime" label="预约时间" width="180" />
        <el-table-column prop="peopleCount" label="人数" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="预约时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              size="small" 
              type="success" 
              @click="handleConfirm(row)"
              v-if="row.status === '待确认'"
            >
              确认
            </el-button>
            <el-button 
              size="small" 
              type="warning" 
              @click="handleCancel(row)"
              v-if="row.status !== '已完成' && row.status !== '已取消'"
            >
              取消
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
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useListRefresh } from '@/composables/useDataRefresh'
import { REFRESH_EVENTS, refresh } from '@/utils/refreshBus'

const dateRange = ref([])

const appointments = ref([
  {
    id: 1,
    appointmentNo: 'APT20251218001',
    serviceName: '主题婚纱摄影',
    customerName: '张三',
    customerPhone: '13800138000',
    appointmentTime: '2025-12-20 14:00:00',
    peopleCount: 2,
    status: '已确认',
    createTime: '2025-12-18 10:30:00'
  },
  {
    id: 2,
    appointmentNo: 'APT20251218002',
    serviceName: '写真摄影',
    customerName: '李四',
    customerPhone: '13800138001',
    appointmentTime: '2025-12-21 10:00:00',
    peopleCount: 1,
    status: '待确认',
    createTime: '2025-12-18 11:15:00'
  },
  {
    id: 3,
    appointmentNo: 'APT20251217003',
    serviceName: '形象照',
    customerName: '王五',
    customerPhone: '13800138002',
    appointmentTime: '2025-12-19 15:00:00',
    peopleCount: 1,
    status: '已完成',
    createTime: '2025-12-17 14:20:00'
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
  search: searchAppointments
} = useListRefresh(async (params) => {
  // 这里应该调用真实的预约API
  console.log('加载预约数据，参数:', params)
  
  // 模拟API调用，包含搜索和分页逻辑
  let filteredAppointments = [...appointments.value]
  
  // 日期范围过滤
  if (dateRange.value && dateRange.value.length === 2) {
    const [startDate, endDate] = dateRange.value
    filteredAppointments = filteredAppointments.filter(appointment => {
      const appointmentDate = new Date(appointment.appointmentTime)
      return appointmentDate >= startDate && appointmentDate <= endDate
    })
  }
  
  // 分页处理
  const start = (params.page - 1) * params.size
  const end = start + params.size
  const paginatedAppointments = filteredAppointments.slice(start, end)
  
  return {
    data: paginatedAppointments,
    total: filteredAppointments.length,
    current: params.page
  }
}, {
  refreshEvents: [REFRESH_EVENTS.APPOINTMENTS] // 监听预约刷新事件
})

const getStatusType = (status) => {
  const typeMap = {
    '待确认': 'warning',
    '已确认': 'success',
    '进行中': 'primary',
    '已完成': 'info',
    '已取消': 'danger'
  }
  return typeMap[status] || 'info'
}

const handleSearch = () => {
  // 使用搜索功能，传入当前的过滤条件
  const searchParams = {}
  
  if (dateRange.value && dateRange.value.length === 2) {
    searchParams.startDate = dateRange.value[0]
    searchParams.endDate = dateRange.value[1]
  }
  
  searchAppointments(searchParams)
}

const handleView = (row) => {
  ElMessage.info(`查看预约 ${row.appointmentNo}`)
}

const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要确认预约 "${row.appointmentNo}" 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用确认API
    row.status = '已确认'
    ElMessage.success('预约确认成功')
    
    // 操作成功后刷新数据
    refreshImmediate()
    // 触发刷新事件通知其他组件
    refresh.appointments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消预约 "${row.appointmentNo}" 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用取消API
    row.status = '已取消'
    ElMessage.success('预约取消成功')
    
    // 操作成功后刷新数据
    refreshImmediate()
    // 触发刷新事件通知其他组件
    refresh.appointments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}
</script>

<style scoped>
.appointment-list {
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
</style>