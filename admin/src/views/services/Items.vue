<template>
  <div class="service-items">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>服务项目管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加项目
          </el-button>
        </div>
      </template>

      <el-table :data="items" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="项目名称" />
        <el-table-column prop="categoryName" label="所属分类" width="120" />
        <el-table-column prop="originalPrice" label="原价" width="100">
          <template #default="{ row }">
            ¥{{ row.originalPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="currentPrice" label="现价" width="100">
          <template #default="{ row }">
            ¥{{ row.currentPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="discount" label="折扣" width="80">
          <template #default="{ row }">
            {{ row.discount }}折
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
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
import { Plus } from '@element-plus/icons-vue'
import { useDataRefresh } from '@/composables/useDataRefresh'
import { REFRESH_EVENTS, refresh } from '@/utils/refreshBus'

const items = ref([
  {
    id: 1,
    name: '经典四套主题婚纱摄影',
    categoryName: '婚纱摄影',
    originalPrice: 19600,
    currentPrice: 4988,
    discount: 2.54,
    status: 1
  },
  {
    id: 2,
    name: '肖像形象摄影',
    categoryName: '写真摄影',
    originalPrice: 800,
    currentPrice: 300,
    discount: 3.75,
    status: 1
  },
  {
    id: 3,
    name: '通用证件快照',
    categoryName: '证件照',
    originalPrice: 150,
    currentPrice: 40,
    discount: 2.67,
    status: 1
  }
])

// 使用数据刷新组合式函数
const { loading, refresh: refreshData, refreshImmediate } = useDataRefresh(async () => {
  // 这里应该调用真实的API加载服务项目数据
  console.log('加载服务项目数据')
  // 模拟API调用
  // const data = await getServiceItems()
  // items.value = data
}, {
  refreshEvents: [REFRESH_EVENTS.SERVICE_ITEMS] // 监听服务项目刷新事件
})

const handleAdd = () => {
  ElMessage.info('添加功能开发中...')
  // 添加成功后应该刷新数据
  // refreshImmediate()
}

const handleEdit = (row) => {
  ElMessage.info('编辑功能开发中...')
  // 编辑成功后应该刷新数据
  // refreshImmediate()
}

const handleStatusChange = async (row) => {
  try {
    // 调用状态更新API
    console.log('更新项目状态:', row.id, row.status)
    ElMessage.success('状态更新成功')
    
    // 状态更新后触发刷新事件
    refresh.serviceItems()
  } catch (error) {
    ElMessage.error('状态更新失败')
    // 回滚状态
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除项目 "${row.name}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用删除API
    console.log('删除项目:', row.id)
    ElMessage.success('删除成功')
    
    // 删除成功后立即刷新数据
    refreshImmediate()
    // 同时触发刷新事件通知其他组件
    refresh.serviceItems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}
</script>

<style scoped>
.service-items {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>