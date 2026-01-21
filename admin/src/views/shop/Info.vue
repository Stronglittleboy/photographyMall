<template>
  <div class="shop-info">
    <el-card>
      <template #header>
        <span>店铺基本信息</span>
      </template>
      
      <el-form
        ref="formRef"
        :model="shopInfo"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="店铺名称" prop="name">
          <el-input v-model="shopInfo.name" placeholder="请输入店铺名称" />
        </el-form-item>
        
        <el-form-item label="店铺地址" prop="address">
          <el-input v-model="shopInfo.address" placeholder="请输入店铺地址" />
        </el-form-item>
        
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="shopInfo.phone" placeholder="请输入联系电话" />
        </el-form-item>
        
        <el-form-item label="营业时间" prop="businessHours">
          <el-input v-model="shopInfo.businessHours" placeholder="例如：9:00-18:00" />
        </el-form-item>
        
        <el-form-item label="店铺公告" prop="announcement">
          <el-input
            v-model="shopInfo.announcement"
            type="textarea"
            :rows="4"
            placeholder="请输入店铺公告"
          />
        </el-form-item>
        
        <el-form-item label="拍摄标签">
          <el-tag
            v-for="tag in shopInfo.tags"
            :key="tag"
            closable
            @close="handleTagClose(tag)"
            style="margin-right: 10px;"
          >
            {{ tag }}
          </el-tag>
          <el-input
            v-if="tagInputVisible"
            ref="tagInputRef"
            v-model="tagInputValue"
            size="small"
            style="width: 100px;"
            @keyup.enter="handleTagConfirm"
            @blur="handleTagConfirm"
          />
          <el-button v-else size="small" @click="showTagInput">
            + 添加标签
          </el-button>
        </el-form-item>
        
        <el-form-item label="经纬度">
          <el-col :span="11">
            <el-input v-model.number="shopInfo.latitude" placeholder="纬度" />
          </el-col>
          <el-col :span="2" style="text-align: center;">-</el-col>
          <el-col :span="11">
            <el-input v-model.number="shopInfo.longitude" placeholder="经度" />
          </el-col>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            保存修改
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getShopInfo, updateShopInfo } from '@/api/shop'
import { useDataRefresh } from '@/composables/useDataRefresh'
import { REFRESH_EVENTS, refresh } from '@/utils/refreshBus'

const formRef = ref()
const tagInputRef = ref()
const tagInputVisible = ref(false)
const tagInputValue = ref('')

const shopInfo = reactive({
  name: '蔓莎公主摄影',
  address: '上海市松江区庙前街125号2楼',
  phone: '021-12345678',
  businessHours: '9:00-18:00',
  announcement: '本店即日起，营业时间改早9点到晚6点下班',
  tags: ['婚纱摄影', '写真摄影', '儿童摄影', '证件照', '全家福摄影'],
  latitude: 31.0,
  longitude: 121.2
})

const rules = {
  name: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入店铺地址', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

// 使用数据刷新组合式函数
const { loading: dataLoading, refresh: refreshData } = useDataRefresh(async () => {
  try {
    const data = await getShopInfo()
    Object.assign(shopInfo, data)
    console.log('店铺信息加载成功:', data)
  } catch (error) {
    console.error('加载店铺信息失败:', error)
    ElMessage.error('加载店铺信息失败')
  }
}, {
  refreshEvents: [REFRESH_EVENTS.SHOP_INFO] // 监听店铺信息刷新事件
})

const loading = ref(false)

const handleTagClose = (tag) => {
  shopInfo.tags.splice(shopInfo.tags.indexOf(tag), 1)
}

const showTagInput = () => {
  tagInputVisible.value = true
  nextTick(() => {
    tagInputRef.value.focus()
  })
}

const handleTagConfirm = () => {
  if (tagInputValue.value) {
    shopInfo.tags.push(tagInputValue.value)
  }
  tagInputVisible.value = false
  tagInputValue.value = ''
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    await updateShopInfo(shopInfo)
    ElMessage.success('保存成功')
    
    // 保存成功后触发刷新事件
    refresh.shopInfo()
    refreshData()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  formRef.value.resetFields()
  // 重置后重新加载数据
  refreshData()
}
</script>

<style scoped>
.shop-info {
  padding: 20px;
}
</style>