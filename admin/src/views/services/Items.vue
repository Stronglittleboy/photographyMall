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

      <el-table :data="items" style="width: 100%">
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
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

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

const handleAdd = () => {
  ElMessage.info('添加功能开发中...')
}

const handleEdit = (row) => {
  ElMessage.info('编辑功能开发中...')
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
    
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  // 加载数据
})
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