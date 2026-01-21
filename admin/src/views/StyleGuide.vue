<template>
  <div class="style-guide">
    <div class="style-guide__header">
      <h1>摄影主题样式指南</h1>
      <p class="text-secondary">Photography Theme Style Guide</p>
    </div>

    <!-- 按钮样式展示 -->
    <section class="style-section">
      <h2>按钮组件 Button Components</h2>
      
      <!-- 按钮类型 -->
      <div class="demo-block">
        <h3>按钮类型 Button Types</h3>
        <div class="button-row">
          <PhotographyButton type="primary">主要按钮</PhotographyButton>
          <PhotographyButton type="secondary">次要按钮</PhotographyButton>
          <PhotographyButton type="text">文本按钮</PhotographyButton>
          <PhotographyButton type="danger">危险按钮</PhotographyButton>
          <PhotographyButton type="success">成功按钮</PhotographyButton>
        </div>
      </div>

      <!-- 按钮尺寸 -->
      <div class="demo-block">
        <h3>按钮尺寸 Button Sizes</h3>
        <div class="button-row align-center">
          <PhotographyButton type="primary" size="small">小号按钮</PhotographyButton>
          <PhotographyButton type="primary" size="medium">中号按钮</PhotographyButton>
          <PhotographyButton type="primary" size="large">大号按钮</PhotographyButton>
        </div>
      </div>

      <!-- 带图标的按钮 -->
      <div class="demo-block">
        <h3>图标按钮 Icon Buttons</h3>
        <div class="button-row">
          <PhotographyButton type="primary" icon-left="el-icon-camera">拍摄照片</PhotographyButton>
          <PhotographyButton type="secondary" icon-left="el-icon-picture">查看相册</PhotographyButton>
          <PhotographyButton type="text" icon-right="el-icon-arrow-right">了解更多</PhotographyButton>
        </div>
      </div>

      <!-- 按钮状态 -->
      <div class="demo-block">
        <h3>按钮状态 Button States</h3>
        <div class="button-row">
          <PhotographyButton type="primary">正常状态</PhotographyButton>
          <PhotographyButton type="primary" disabled>禁用状态</PhotographyButton>
          <PhotographyButton type="primary" loading>加载中</PhotographyButton>
        </div>
      </div>

      <!-- 摄影主题装饰 -->
      <div class="demo-block">
        <h3>摄影主题装饰 Photography Theme Decorations</h3>
        <div class="button-row">
          <PhotographyButton type="primary" theme="camera">相机装饰</PhotographyButton>
          <PhotographyButton type="secondary" theme="aperture">光圈效果</PhotographyButton>
          <PhotographyButton type="primary" theme="pulse">脉冲动画</PhotographyButton>
        </div>
      </div>

      <!-- 块级按钮 -->
      <div class="demo-block">
        <h3>块级按钮 Block Buttons</h3>
        <div class="button-column">
          <PhotographyButton type="primary" block>全宽主要按钮</PhotographyButton>
          <PhotographyButton type="secondary" block>全宽次要按钮</PhotographyButton>
        </div>
      </div>

      <!-- 按钮组 -->
      <div class="demo-block">
        <h3>按钮组 Button Groups</h3>
        <div class="photography-button-group">
          <PhotographyButton type="primary">上一页</PhotographyButton>
          <PhotographyButton type="primary">当前页</PhotographyButton>
          <PhotographyButton type="primary">下一页</PhotographyButton>
        </div>
      </div>
    </section>

    <!-- 色彩系统展示 -->
    <section class="style-section">
      <h2>色彩系统 Color System</h2>
      
      <div class="demo-block">
        <h3>主色调 Primary Colors</h3>
        <div class="color-palette">
          <div class="color-item">
            <div class="color-box" style="background: var(--primary-light)"></div>
            <span>浅金色</span>
            <code>#F4E4BC</code>
          </div>
          <div class="color-item">
            <div class="color-box" style="background: var(--primary-color)"></div>
            <span>暖金色</span>
            <code>#D4AF37</code>
          </div>
          <div class="color-item">
            <div class="color-box" style="background: var(--primary-dark)"></div>
            <span>深金色</span>
            <code>#B8941F</code>
          </div>
        </div>
      </div>

      <div class="demo-block">
        <h3>功能色 Functional Colors</h3>
        <div class="color-palette">
          <div class="color-item">
            <div class="color-box" style="background: var(--success-color)"></div>
            <span>成功</span>
            <code>#52C41A</code>
          </div>
          <div class="color-item">
            <div class="color-box" style="background: var(--warning-color)"></div>
            <span>警告</span>
            <code>#FAAD14</code>
          </div>
          <div class="color-item">
            <div class="color-box" style="background: var(--error-color)"></div>
            <span>错误</span>
            <code>#F5222D</code>
          </div>
          <div class="color-item">
            <div class="color-box" style="background: var(--info-color)"></div>
            <span>信息</span>
            <code>#1890FF</code>
          </div>
        </div>
      </div>
    </section>

    <!-- 字体系统展示 -->
    <section class="style-section">
      <h2>字体系统 Typography System</h2>
      
      <div class="demo-block">
        <h3>标题层级 Heading Hierarchy</h3>
        <div class="typography-demo">
          <h1>一级标题 Heading 1</h1>
          <h2>二级标题 Heading 2</h2>
          <h3>三级标题 Heading 3</h3>
          <h4>四级标题 Heading 4</h4>
          <h5>五级标题 Heading 5</h5>
          <h6>六级标题 Heading 6</h6>
        </div>
      </div>

      <div class="demo-block">
        <h3>正文样式 Body Text</h3>
        <div class="typography-demo">
          <p class="text-primary">主要文字：这是一段主要文字内容，用于展示正文的基本样式。</p>
          <p class="text-secondary">次要文字：这是一段次要文字内容，用于辅助说明和补充信息。</p>
          <p class="text-disabled">禁用文字：这是一段禁用状态的文字内容。</p>
        </div>
      </div>
    </section>

    <!-- 卡片组件展示 -->
    <section class="style-section">
      <h2>卡片组件 Card Components</h2>
      
      <!-- 基础卡片 -->
      <div class="demo-block">
        <h3>基础卡片 Basic Cards</h3>
        <div class="photography-card-grid photography-card-grid--col-3">
          <PhotographyCard
            image="https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=400"
            title="经典婚纱摄影"
            description="专业的婚纱摄影服务，记录您人生中最美好的时刻。包含化妆造型、服装搭配、专业拍摄等全套服务。"
            :price="4988"
            tag="热门"
            :tags="['婚纱摄影', '专业团队', '一对一服务']"
            :meta="[
              { icon: 'el-icon-camera', text: '专业摄影师' },
              { icon: 'el-icon-time', text: '4-6小时' },
              { icon: 'el-icon-picture', text: '50+精修照片' }
            ]"
          >
            <template #footer>
              <PhotographyButton type="primary" size="small">立即预约</PhotographyButton>
              <PhotographyButton type="text" size="small">查看详情</PhotographyButton>
            </template>
          </PhotographyCard>
          
          <PhotographyCard
            type="service"
            image="https://images.unsplash.com/photo-1554048612-b6a482b224b8?w=400"
            title="个性写真摄影"
            description="展现您独特魅力的个性写真，多种风格可选，专业后期制作。"
            :price="1288"
            service-icon="el-icon-user"
            :features="['多种风格选择', '专业化妆师', '精美相册制作', '数字底片赠送']"
          >
            <template #footer>
              <PhotographyButton type="secondary" size="small" block>了解更多</PhotographyButton>
            </template>
          </PhotographyCard>
          
          <PhotographyCard
            type="work"
            image="https://images.unsplash.com/photo-1511285560929-80b456fea0bc?w=400"
            title="户外风景摄影"
            :work-info="{
              title: '春日樱花',
              description: '捕捉春天最美的瞬间'
            }"
            :photographer="{
              name: '张摄影师',
              role: '资深摄影师',
              avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100'
            }"
          />
        </div>
      </div>

      <!-- 卡片类型 -->
      <div class="demo-block">
        <h3>卡片类型 Card Types</h3>
        <div class="photography-card-grid photography-card-grid--col-2">
          <PhotographyCard
            type="horizontal"
            image="https://images.unsplash.com/photo-1583939003579-730e3918a45a?w=300"
            title="横向卡片布局"
            description="适合展示详细信息的横向卡片布局，图片和内容并排显示。"
            :price="2888"
            :tags="['横向布局', '详细展示']"
          >
            <template #footer>
              <PhotographyButton type="primary" size="small">选择套餐</PhotographyButton>
            </template>
          </PhotographyCard>
          
          <PhotographyCard
            type="compact"
            image="https://images.unsplash.com/photo-1542038784456-1ea8e935640e?w=400"
            title="紧凑型卡片"
            description="节省空间的紧凑型卡片设计。"
            :price="888"
          />
        </div>
      </div>

      <!-- 卡片样式变体 -->
      <div class="demo-block">
        <h3>卡片样式变体 Card Variants</h3>
        <div class="photography-card-grid photography-card-grid--col-3">
          <PhotographyCard
            variant="default"
            image="https://images.unsplash.com/photo-1519741497674-611481863552?w=400"
            title="默认样式"
            description="标准的卡片样式，带有边框和阴影。"
          />
          
          <PhotographyCard
            variant="borderless"
            image="https://images.unsplash.com/photo-1519741497674-611481863552?w=400"
            title="无边框样式"
            description="简洁的无边框卡片样式。"
          />
          
          <PhotographyCard
            variant="shadow"
            image="https://images.unsplash.com/photo-1519741497674-611481863552?w=400"
            title="阴影样式"
            description="带有明显阴影效果的卡片样式。"
          />
        </div>
      </div>

      <!-- 卡片状态 -->
      <div class="demo-block">
        <h3>卡片状态 Card States</h3>
        <div class="photography-card-grid photography-card-grid--col-2">
          <PhotographyCard
            :loading="true"
            title="加载中的卡片"
            description="这是一个加载状态的卡片示例。"
          />
          
          <div class="photography-card photography-card--empty">
            <div class="photography-card--empty__icon">📷</div>
            <div class="photography-card--empty__text">暂无内容</div>
            <div class="photography-card--empty__description">还没有上传任何作品</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 表单组件展示 -->
    <section class="style-section">
      <h2>表单组件 Form Components</h2>
      
      <!-- 基础表单 -->
      <div class="demo-block">
        <h3>基础表单 Basic Form</h3>
        <PhotographyForm
          v-model="formData"
          :rules="formRules"
          label-width="100px"
        >
          <el-form-item label="服务名称" prop="serviceName">
            <el-input
              v-model="formData.serviceName"
              placeholder="请输入服务名称"
              prefix-icon="el-icon-camera"
            />
          </el-form-item>
          
          <el-form-item label="服务价格" prop="price">
            <el-input
              v-model="formData.price"
              placeholder="请输入价格"
              suffix-icon="el-icon-money"
            >
              <template #append>元</template>
            </el-input>
          </el-form-item>
          
          <el-form-item label="服务描述" prop="description">
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="4"
              placeholder="请输入服务描述"
            />
          </el-form-item>
          
          <el-form-item label="服务类型" prop="type">
            <el-select v-model="formData.type" placeholder="请选择服务类型">
              <el-option label="婚纱摄影" value="wedding" />
              <el-option label="个人写真" value="portrait" />
              <el-option label="证件照" value="id-photo" />
              <el-option label="商业摄影" value="commercial" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="是否推荐" prop="recommended">
            <el-switch v-model="formData.recommended" />
          </el-form-item>
          
          <el-form-item label="服务特色" prop="features">
            <el-checkbox-group v-model="formData.features">
              <el-checkbox value="professional">专业团队</el-checkbox>
              <el-checkbox value="makeup">化妆造型</el-checkbox>
              <el-checkbox value="retouching">精修照片</el-checkbox>
              <el-checkbox value="album">精美相册</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          
          <el-form-item label="服务等级" prop="level">
            <el-radio-group v-model="formData.level">
              <el-radio value="basic">基础版</el-radio>
              <el-radio value="standard">标准版</el-radio>
              <el-radio value="premium">豪华版</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="服务时长" prop="duration">
            <el-slider
              v-model="formData.duration"
              :min="1"
              :max="8"
              :step="1"
              show-stops
              show-input
            />
          </el-form-item>
          
          <el-form-item label="预约日期" prop="date">
            <el-date-picker
              v-model="formData.date"
              type="date"
              placeholder="选择预约日期"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="服务图片" prop="images">
            <el-upload
              class="upload-demo"
              drag
              action="#"
              multiple
              :auto-upload="false"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                将文件拖到此处，或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  只能上传jpg/png文件，且不超过500kb
                </div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item>
            <div class="button-group">
              <PhotographyButton type="primary" @click="handleFormSubmit">
                提交表单
              </PhotographyButton>
              <PhotographyButton type="secondary" @click="handleFormReset">
                重置表单
              </PhotographyButton>
            </div>
          </el-form-item>
        </PhotographyForm>
      </div>

      <!-- 表单主题变体 -->
      <div class="demo-block">
        <h3>表单主题变体 Form Theme Variants</h3>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 40px;">
          <!-- 浮动标签主题 -->
          <div>
            <h4>浮动标签主题</h4>
            <PhotographyForm
              v-model="floatingFormData"
              theme="floating"
              label-width="0"
            >
              <el-form-item label="用户名">
                <el-input v-model="floatingFormData.username" />
              </el-form-item>
              <el-form-item label="邮箱地址">
                <el-input v-model="floatingFormData.email" />
              </el-form-item>
            </PhotographyForm>
          </div>
          
          <!-- 主题装饰 -->
          <div>
            <h4>主题装饰</h4>
            <PhotographyForm
              v-model="themedFormData"
              theme="themed"
              label-width="80px"
            >
              <el-form-item label="姓名" class="is-success">
                <el-input v-model="themedFormData.name" />
              </el-form-item>
              <el-form-item label="电话" class="is-error">
                <el-input v-model="themedFormData.phone" />
              </el-form-item>
            </PhotographyForm>
          </div>
        </div>
      </div>

      <!-- 表单尺寸 -->
      <div class="demo-block">
        <h3>表单尺寸 Form Sizes</h3>
        <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 20px;">
          <div>
            <h4>大尺寸</h4>
            <PhotographyForm v-model="sizeFormData" size="large" label-width="60px">
              <el-form-item label="输入">
                <el-input v-model="sizeFormData.large" placeholder="大尺寸输入框" />
              </el-form-item>
            </PhotographyForm>
          </div>
          
          <div>
            <h4>默认尺寸</h4>
            <PhotographyForm v-model="sizeFormData" size="default" label-width="60px">
              <el-form-item label="输入">
                <el-input v-model="sizeFormData.default" placeholder="默认尺寸输入框" />
              </el-form-item>
            </PhotographyForm>
          </div>
          
          <div>
            <h4>小尺寸</h4>
            <PhotographyForm v-model="sizeFormData" size="small" label-width="60px">
              <el-form-item label="输入">
                <el-input v-model="sizeFormData.small" placeholder="小尺寸输入框" />
              </el-form-item>
            </PhotographyForm>
          </div>
        </div>
      </div>
    </section>

    <!-- 轮播组件展示 -->
    <section class="style-section">
      <h2>轮播组件 Carousel Components</h2>
      
      <!-- 全屏轮播 -->
      <div class="demo-block">
        <h3>全屏沉浸式轮播 Fullscreen Carousel</h3>
        <div style="height: 60vh; position: relative;">
          <PhotographyCarousel
            :items="carouselItems"
            type="fullscreen"
            :autoplay="true"
            :interval="4000"
            :show-progress="true"
            :show-thumbnails="true"
            @change="handleCarouselChange"
            @action-click="handleActionClick"
          />
        </div>
      </div>

      <!-- 紧凑型轮播 -->
      <div class="demo-block">
        <h3>紧凑型轮播 Compact Carousel</h3>
        <PhotographyCarousel
          :items="compactCarouselItems"
          type="compact"
          effect="fade"
          :autoplay="false"
          :show-progress="false"
          :show-thumbnails="false"
        />
      </div>

      <!-- 卡片式轮播 -->
      <div class="demo-block">
        <h3>卡片式轮播 Card Carousel</h3>
        <div style="max-width: 800px; margin: 0 auto;">
          <PhotographyCarousel
            :items="cardCarouselItems"
            type="card"
            effect="slide"
            :autoplay="true"
            :interval="3000"
            :show-controls="true"
            :show-indicators="true"
          />
        </div>
      </div>

      <!-- 视差效果轮播 -->
      <div class="demo-block">
        <h3>视差效果轮播 Parallax Carousel</h3>
        <PhotographyCarousel
          :items="parallaxCarouselItems"
          type="compact"
          effect="parallax"
          :autoplay="true"
          :interval="5000"
          :show-progress="true"
        />
      </div>
    </section>

    <!-- 杂志式排版展示 -->
    <section class="style-section">
      <h2>杂志式排版 Magazine Layout</h2>
      
      <!-- 基础杂志布局 -->
      <div class="demo-block">
        <h3>基础杂志布局 Basic Magazine Layout</h3>
        <PhotographyMagazine
          title="蔓莎公主摄影杂志"
          subtitle="记录美好时光的专业摄影"
          :date="new Date()"
          :articles="magazineArticles"
          layout="default"
          @link-click="handleMagazineLinkClick"
        />
      </div>

      <!-- 带侧边栏的杂志布局 -->
      <div class="demo-block">
        <h3>带侧边栏的杂志布局 Magazine with Sidebar</h3>
        <PhotographyMagazine
          title="摄影技巧分享"
          subtitle="提升摄影技能的专业指导"
          :date="new Date()"
          :articles="sidebarMagazineArticles"
          :sidebar="magazineSidebar"
          layout="with-sidebar"
        />
      </div>

      <!-- 多栏杂志布局 -->
      <div class="demo-block">
        <h3>多栏杂志布局 Multi-column Magazine</h3>
        <PhotographyMagazine
          title="摄影作品集"
          subtitle="精选摄影作品展示"
          :date="new Date()"
          :articles="columnMagazineArticles"
          layout="columns"
        />
      </div>
    </section>

    <!-- 间距系统展示 -->
    <section class="style-section">
      <h2>间距系统 Spacing System</h2>
      
      <div class="demo-block">
        <h3>间距示例 Spacing Examples</h3>
        <div class="spacing-demo">
          <div class="spacing-item" style="padding: var(--spacing-xs)">
            <span>XS (4px)</span>
          </div>
          <div class="spacing-item" style="padding: var(--spacing-sm)">
            <span>SM (8px)</span>
          </div>
          <div class="spacing-item" style="padding: var(--spacing-base)">
            <span>Base (12px)</span>
          </div>
          <div class="spacing-item" style="padding: var(--spacing-md)">
            <span>MD (16px)</span>
          </div>
          <div class="spacing-item" style="padding: var(--spacing-lg)">
            <span>LG (24px)</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import PhotographyButton from '@/components/PhotographyButton.vue'
import PhotographyCard from '@/components/PhotographyCard.vue'
import PhotographyForm from '@/components/PhotographyForm.vue'
import PhotographyCarousel from '@/components/PhotographyCarousel.vue'
import PhotographyMagazine from '@/components/PhotographyMagazine.vue'

// 表单数据
const formData = ref({
  serviceName: '',
  price: '',
  description: '',
  type: '',
  recommended: false,
  features: [],
  level: 'standard',
  duration: 4,
  date: '',
  images: []
})

// 表单验证规则
const formRules = {
  serviceName: [
    { required: true, message: '请输入服务名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    { pattern: /^\d+(\.\d{1,2})?$/, message: '请输入正确的价格格式', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入服务描述', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择服务类型', trigger: 'change' }
  ]
}

// 浮动标签表单数据
const floatingFormData = ref({
  username: '',
  email: ''
})

// 主题装饰表单数据
const themedFormData = ref({
  name: '张三',
  phone: ''
})

// 尺寸表单数据
const sizeFormData = ref({
  large: '',
  default: '',
  small: ''
})

// 表单提交处理
const handleFormSubmit = () => {
  console.log('Form submitted:', formData.value)
}

// 表单重置处理
const handleFormReset = () => {
  formData.value = {
    serviceName: '',
    price: '',
    description: '',
    type: '',
    recommended: false,
    features: [],
    level: 'standard',
    duration: 4,
    date: '',
    images: []
  }
}

// 轮播数据
const carouselItems = ref([
  {
    image: 'https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=1200',
    thumbnail: 'https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=200',
    title: '经典婚纱摄影',
    subtitle: '记录人生最美好的时刻',
    description: '专业的婚纱摄影团队，为您打造完美的婚纱照片，留住爱情最美的瞬间。',
    actions: [
      { text: '立即预约', type: 'primary', size: 'large' },
      { text: '查看作品', type: 'secondary', size: 'large' }
    ]
  },
  {
    image: 'https://images.unsplash.com/photo-1554048612-b6a482b224b8?w=1200',
    thumbnail: 'https://images.unsplash.com/photo-1554048612-b6a482b224b8?w=200',
    title: '个性写真摄影',
    subtitle: '展现独特的个人魅力',
    description: '多种风格选择，专业化妆造型，为您打造最具个性的写真作品。',
    actions: [
      { text: '了解套餐', type: 'primary', size: 'large' }
    ]
  },
  {
    image: 'https://images.unsplash.com/photo-1511285560929-80b456fea0bc?w=1200',
    thumbnail: 'https://images.unsplash.com/photo-1511285560929-80b456fea0bc?w=200',
    title: '户外风景摄影',
    subtitle: '捕捉自然之美',
    description: '专业的户外摄影服务，记录大自然的壮美景色和人与自然的和谐瞬间。',
    actions: [
      { text: '预约拍摄', type: 'primary', size: 'large' },
      { text: '查看案例', type: 'text', size: 'large' }
    ]
  }
])

const compactCarouselItems = ref([
  {
    image: 'https://images.unsplash.com/photo-1583939003579-730e3918a45a?w=800',
    title: '商业摄影服务',
    description: '专业的商业摄影解决方案'
  },
  {
    image: 'https://images.unsplash.com/photo-1542038784456-1ea8e935640e?w=800',
    title: '产品摄影',
    description: '精美的产品展示摄影'
  }
])

const cardCarouselItems = ref([
  {
    image: 'https://images.unsplash.com/photo-1519741497674-611481863552?w=800',
    title: '艺术摄影',
    subtitle: '创意无限',
    description: '融合艺术与技术的创意摄影作品'
  },
  {
    image: 'https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=800',
    title: '时尚摄影',
    subtitle: '潮流前沿',
    description: '紧跟时尚潮流的专业摄影服务'
  }
])

const parallaxCarouselItems = ref([
  {
    image: 'https://images.unsplash.com/photo-1511285560929-80b456fea0bc?w=1200',
    title: '视差效果展示',
    subtitle: '沉浸式体验',
    description: '通过视差滚动效果，创造更加沉浸的视觉体验'
  },
  {
    image: 'https://images.unsplash.com/photo-1554048612-b6a482b224b8?w=1200',
    title: '动态视觉',
    subtitle: '层次丰富',
    description: '多层次的视觉效果，带来更加丰富的用户体验'
  }
])

// 轮播事件处理
const handleCarouselChange = (data) => {
  console.log('Carousel changed:', data)
}

const handleActionClick = (data) => {
  console.log('Action clicked:', data)
}

// 杂志文章数据
const magazineArticles = ref([
  {
    title: '摄影艺术的魅力',
    meta: {
      author: {
        name: '张摄影师',
        avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100'
      },
      date: new Date(),
      category: '摄影技巧',
      readTime: 5
    },
    featuredImage: {
      src: 'https://images.unsplash.com/photo-1606216794074-735e91aa2c92?w=800',
      alt: '摄影作品',
      caption: '专业摄影师的精美作品展示'
    },
    paragraphs: [
      '摄影是一门艺术，它能够捕捉瞬间的美好，定格时光的流逝。在蔓莎公主摄影工作室，我们致力于为每一位客户创造独特而难忘的摄影体验。',
      '我们的专业团队拥有丰富的摄影经验，无论是婚纱摄影、个人写真还是商业摄影，都能为您提供最优质的服务。我们相信，每一张照片都应该讲述一个故事，传达一种情感。',
      '通过精心的构图、专业的用光和后期制作，我们将您最美好的瞬间永远保存下来。让我们一起创造属于您的摄影艺术作品。'
    ],
    quote: {
      text: '摄影是光影的艺术，更是情感的表达。',
      author: '著名摄影师'
    }
  }
])

const sidebarMagazineArticles = ref([
  {
    title: '人像摄影技巧分享',
    meta: {
      author: { name: '李摄影师' },
      date: new Date(),
      category: '人像摄影'
    },
    paragraphs: [
      '人像摄影是摄影艺术中最具挑战性的领域之一。它不仅需要技术的精湛，更需要对人物情感的深刻理解。',
      '在拍摄人像时，光线的运用至关重要。柔和的自然光能够很好地表现人物的肌理和情感，而人工光源则可以创造更多的戏剧效果。',
      '构图方面，我们要注意人物在画面中的位置，背景的选择，以及整体的视觉平衡。每一个细节都会影响最终的效果。'
    ],
    pullquote: '好的人像摄影作品，应该能够触动观者的心灵。'
  }
])

const columnMagazineArticles = ref([
  {
    title: '摄影器材选择指南',
    paragraphs: [
      '选择合适的摄影器材是拍出好照片的基础。对于初学者来说，不需要一开始就购买最昂贵的设备，而应该根据自己的需求和预算来选择。',
      '相机机身的选择要考虑传感器尺寸、像素数量、对焦系统等因素。镜头的选择则更为重要，不同焦段的镜头适合不同的拍摄场景。',
      '除了相机和镜头，三脚架、滤镜、闪光灯等配件也是必不可少的。它们能够帮助我们在各种环境下都能拍出理想的照片。',
      '最重要的是，器材只是工具，真正决定照片质量的是摄影师的技术和创意。不断学习和实践才是提高摄影水平的关键。'
    ]
  }
])

const magazineSidebar = ref({
  title: '相关链接',
  links: [
    { text: '摄影作品集', url: '#portfolio' },
    { text: '服务价格', url: '#pricing' },
    { text: '预约拍摄', url: '#booking' },
    { text: '联系我们', url: '#contact' }
  ]
})

// 杂志链接点击处理
const handleMagazineLinkClick = (data) => {
  console.log('Magazine link clicked:', data)
}
</script>

<style lang="scss" scoped>
.style-guide {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-2xl);
  
  &__header {
    text-align: center;
    margin-bottom: var(--spacing-3xl);
    padding-bottom: var(--spacing-xl);
    border-bottom: 2px solid var(--border-color);
    
    h1 {
      font-family: var(--font-family-title);
      color: var(--primary-color);
      margin-bottom: var(--spacing-base);
    }
  }
}

.style-section {
  margin-bottom: var(--spacing-3xl);
  
  > h2 {
    font-family: var(--font-family-title);
    color: var(--text-primary);
    margin-bottom: var(--spacing-xl);
    padding-bottom: var(--spacing-base);
    border-bottom: 1px solid var(--border-color);
  }
}

.demo-block {
  margin-bottom: var(--spacing-2xl);
  padding: var(--spacing-xl);
  background: var(--surface-color);
  border-radius: var(--border-radius-lg);
  box-shadow: 0 4px 16px var(--shadow-light);
  
  h3 {
    color: var(--text-primary);
    margin-bottom: var(--spacing-lg);
    font-size: var(--font-size-xl);
  }
}

.button-row {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-base);
  
  &.align-center {
    align-items: center;
  }
}

.button-column {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-base);
}

.color-palette {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: var(--spacing-lg);
}

.color-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  
  .color-box {
    width: 100%;
    height: 80px;
    border-radius: var(--border-radius-base);
    box-shadow: 0 2px 8px var(--shadow-light);
  }
  
  span {
    font-weight: var(--font-weight-medium);
    color: var(--text-primary);
  }
  
  code {
    font-size: var(--font-size-sm);
    color: var(--text-secondary);
  }
}

.typography-demo {
  h1, h2, h3, h4, h5, h6 {
    margin-bottom: var(--spacing-base);
  }
  
  p {
    margin-bottom: var(--spacing-base);
  }
}

.spacing-demo {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-base);
}

.spacing-item {
  background: var(--primary-light);
  border: 2px dashed var(--primary-color);
  border-radius: var(--border-radius-base);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  
  span {
    background: var(--surface-color);
    padding: var(--spacing-xs) var(--spacing-base);
    border-radius: var(--border-radius-sm);
    font-weight: var(--font-weight-medium);
    color: var(--primary-dark);
  }
}

@media (max-width: 768px) {
  .style-guide {
    padding: var(--spacing-lg);
  }
  
  .button-row {
    flex-direction: column;
  }
  
  .color-palette {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  }
}
</style>