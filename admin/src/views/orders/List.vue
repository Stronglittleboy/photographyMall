<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索订单号或服务名称"
              style="width: 200px; margin-right: 10px;"
              clearable
            />
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="orders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="150" />
        <el-table-column prop="serviceName" label="服务名称" />
        <el-table-column prop="customerName" label="客户姓名" width="100" />
        <el-table-column prop="customerPhone" label="联系电话" width="120" />
        <el-table-column prop="amount" label="订单金额" width="100">
          <template #default="{ row }">
            ¥{{ row.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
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
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const orders = ref([
  {
    id: 1,
    orderNo: 'ORD20251218001',
    serviceName: '经典四套主题婚纱摄影',
    customerName: '张三',
    customerPhone: '13800138000',
    amount: 4988,
    status: '已支付',
    createTime: '2025-12-18 10:30:00'
  },
  {
    id: 2,
    orderNo: 'ORD20251218002',
    serviceName: '个性写真',
    customerName: '李四',
    customerPhone: '13800138001',
    amount: 988,
    status: '待支付',
    createTime: '2025-12-18 11:15:00'
  },
  {
    id: 3,
    orderNo: 'ORD20251217003',
    serviceName: '证件照',
    customerName: '王五',
    customerPhone: '13800138002',
    amount: 40,
    status: '已完成',
    createTime: '2025-12-17 14:20:00'
  }
])

const getStatusType = (status) => {
  const typeMap = {
    '待支付': 'warning',
    '已支付': 'success',
    '待确认': 'primary',
    '进行中': 'success',
    '已完成': 'info',
    '已取消': 'danger'
  }
  return typeMap[status] || 'info'
}

const handleSearch = () => {
  ElMessage.info('搜索功能开发中...')
}

const handleView = (row) => {
  ElMessage.info(`查看订单 ${row.orderNo}`)
}

const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要确认订单 "${row.orderNo}" 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    row.status = '已确认'
    ElMessage.success('订单确认成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消订单 "${row.orderNo}" 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    row.status = '已取消'
    ElMessage.success('订单取消成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadOrders()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadOrders()
}

const loadOrders = () => {
  total.value = orders.value.length
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-list {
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