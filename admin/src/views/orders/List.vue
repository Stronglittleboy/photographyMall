<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <div class="header-actions">
            <el-select v-model="statusFilter" placeholder="订单状态" style="width: 120px; margin-right: 10px;">
              <el-option label="全部" value="" />
              <el-option label="待支付" value="pending" />
              <el-option label="已支付" value="paid" />
              <el-option label="已完成" value="completed" />
              <el-option label="已取消" value="cancelled" />
            </el-select>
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
      
      <el-table :data="orders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="customerName" label="客户姓名" width="100" />
        <el-table-column prop="customerPhone" label="联系电话" width="120" />
        <el-table-column prop="serviceName" label="服务项目" />
        <el-table-column prop="totalAmount" label="订单金额" width="100">
          <template #default="{ row }">
            ¥{{ row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已支付" width="100">
          <template #default="{ row }">
            ¥{{ row.paidAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="100" />
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              size="small" 
              type="success" 
              @click="handleConfirmPayment(row)"
              v-if="row.status === 'pending'"
            >
              确认支付
            </el-button>
            <el-button 
              size="small" 
              type="warning" 
              @click="handleRefund(row)"
              v-if="row.status === 'paid'"
            >
              退款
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

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="60%">
      <div v-if="selectedOrder" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ selectedOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(selectedOrder.status)">
              {{ getStatusText(selectedOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="客户姓名">{{ selectedOrder.customerName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ selectedOrder.customerPhone }}</el-descriptions-item>
          <el-descriptions-item label="服务项目">{{ selectedOrder.serviceName }}</el-descriptions-item>
          <el-descriptions-item label="服务时长">{{ selectedOrder.serviceDuration }}小时</el-descriptions-item>
          <el-descriptions-item label="订单金额">¥{{ selectedOrder.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="已支付金额">¥{{ selectedOrder.paidAmount }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ selectedOrder.paymentMethod }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ selectedOrder.createTime }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ selectedOrder.notes || '无' }}</el-descriptions-item>
        </el-descriptions>
        
        <div v-if="selectedOrder.serviceItems && selectedOrder.serviceItems.length > 0" style="margin-top: 20px;">
          <h4>服务项目明细</h4>
          <el-table :data="selectedOrder.serviceItems" style="width: 100%">
            <el-table-column prop="serviceName" label="服务名称" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="subtotal" label="小计" width="100">
              <template #default="{ row }">¥{{ row.subtotal }}</template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useListRefresh } from '@/composables/useDataRefresh'

const statusFilter = ref('')
const dateRange = ref([])
const detailVisible = ref(false)
const selectedOrder = ref(null)

const orders = ref([
  {
    id: 1,
    orderNo: 'ORD20251218001',
    customerName: '张三',
    customerPhone: '13800138000',
    serviceName: '经典婚纱摄影',
    serviceDuration: 4,
    totalAmount: 4988,
    paidAmount: 4988,
    status: 'paid',
    paymentMethod: '微信支付',
    createTime: '2025-12-18 10:30:00',
    notes: '客户要求拍摄清新风格',
    serviceItems: [
      { serviceName: '经典婚纱摄影', price: 4988, quantity: 1, subtotal: 4988 }
    ]
  },
  {
    id: 2,
    orderNo: 'ORD20251218002',
    customerName: '李四',
    customerPhone: '13800138001',
    serviceName: '个人写真摄影',
    serviceDuration: 2,
    totalAmount: 988,
    paidAmount: 0,
    status: 'pending',
    paymentMethod: '支付宝',
    createTime: '2025-12-18 11:15:00',
    notes: '',
    serviceItems: [
      { serviceName: '个人写真摄影', price: 988, quantity: 1, subtotal: 988 }
    ]
  },
  {
    id: 3,
    orderNo: 'ORD20251217003',
    customerName: '王五',
    customerPhone: '13800138002',
    serviceName: '证件照拍摄',
    serviceDuration: 0.5,
    totalAmount: 40,
    paidAmount: 40,
    status: 'completed',
    paymentMethod: '现金',
    createTime: '2025-12-17 14:20:00',
    notes: '需要蓝底证件照',
    serviceItems: [
      { serviceName: '证件照拍摄', price: 40, quantity: 1, subtotal: 40 }
    ]
  }
])

// 使用列表刷新组合式函数
const { 
  loading, 
  refresh, 
  refreshImmediate,
  currentPage,
  pageSize,
  total,
  handlePageChange,
  handleSizeChange,
  search: searchOrders
} = useListRefresh(async (params) => {
  // 这里应该调用真实的订单API
  console.log('加载订单数据，参数:', params)
  
  // 模拟API调用，包含搜索和分页逻辑
  let filteredOrders = [...orders.value]
  
  // 状态过滤
  if (statusFilter.value) {
    filteredOrders = filteredOrders.filter(order => order.status === statusFilter.value)
  }
  
  // 日期范围过滤
  if (dateRange.value && dateRange.value.length === 2) {
    const [startDate, endDate] = dateRange.value
    filteredOrders = filteredOrders.filter(order => {
      const orderDate = new Date(order.createTime)
      return orderDate >= startDate && orderDate <= endDate
    })
  }
  
  // 分页处理
  const start = (params.page - 1) * params.size
  const end = start + params.size
  const paginatedOrders = filteredOrders.slice(start, end)
  
  return {
    data: paginatedOrders,
    total: filteredOrders.length,
    current: params.page
  }
})

const getStatusType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'paid': 'success',
    'completed': 'info',
    'cancelled': 'danger',
    'refunded': 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'pending': '待支付',
    'paid': '已支付',
    'completed': '已完成',
    'cancelled': '已取消',
    'refunded': '已退款'
  }
  return textMap[status] || status
}

const handleSearch = () => {
  // 使用搜索功能，传入当前的过滤条件
  const searchParams = {}
  
  if (statusFilter.value) {
    searchParams.status = statusFilter.value
  }
  
  if (dateRange.value && dateRange.value.length === 2) {
    searchParams.startDate = dateRange.value[0]
    searchParams.endDate = dateRange.value[1]
  }
  
  searchOrders(searchParams)
}

const handleView = (row) => {
  selectedOrder.value = row
  detailVisible.value = true
}

const handleConfirmPayment = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要确认订单 "${row.orderNo}" 的支付吗？`,
      '确认支付',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 这里应该调用API确认支付
    row.status = 'paid'
    row.paidAmount = row.totalAmount
    ElMessage.success('支付确认成功')
    
    // 操作成功后刷新数据
    refreshImmediate()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleRefund = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要为订单 "${row.orderNo}" 办理退款吗？`,
      '确认退款',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 这里应该调用API处理退款
    row.status = 'refunded'
    row.paidAmount = 0
    ElMessage.success('退款处理成功')
    
    // 操作成功后刷新数据
    refreshImmediate()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}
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

.order-detail {
  padding: 10px 0;
}

.order-detail h4 {
  margin: 20px 0 10px 0;
  color: #333;
}
</style>