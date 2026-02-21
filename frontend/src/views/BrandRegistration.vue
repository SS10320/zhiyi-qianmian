<template>
  <div class="brand-registration-container">
    <el-container class="registration-shell">
      <el-header class="registration-header">
        <div class="header-left">
          <Logo type="circle" size="small" variant="circle" fallback-text="品" />
          <div>
            <h1>品牌登记服务</h1>
            <p>用于生成你的跨境平台内容与合规规则</p>
          </div>
        </div>
        <el-button @click="goToDashboard" :icon="ArrowLeft">返回控制台</el-button>
      </el-header>

      <el-main class="registration-main">
        <el-card class="form-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Document /></el-icon>
              <span>填写品牌信息</span>
            </div>
          </template>

          <el-form
            :model="formData"
            :rules="rules"
            ref="formRef"
            label-width="160px"
            label-position="left"
            class="brand-form"
          >
            <!-- 目标市场 -->
            <el-form-item label="目标市场" prop="targetMarket" required>
              <el-select
                v-model="formData.targetMarket"
                placeholder="请选择目标市场"
                style="width: 100%"
                size="large"
                @change="handleMarketChange"
              >
                <el-option label="美国" value="US" />
                <el-option label="欧盟" value="EU" />
                <el-option label="日本" value="JP" />
                <el-option label="东南亚" value="SEA" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>

            <!-- 电商平台 -->
            <el-form-item label="电商平台" prop="platforms" required>
              <el-checkbox-group v-model="formData.platforms" @change="handlePlatformChange" class="platform-group">
                <el-checkbox label="Amazon" border>
                  <el-icon><ShoppingBag /></el-icon>
                  <span>Amazon</span>
                </el-checkbox>
                <el-checkbox label="TikTok Shop" border>
                  <el-icon><VideoCamera /></el-icon>
                  <span>TikTok Shop</span>
                </el-checkbox>
                <el-checkbox label="Shopee" border>
                  <el-icon><ShoppingCart /></el-icon>
                  <span>Shopee</span>
                </el-checkbox>
                <el-checkbox label="Mercado Libre" border>
                  <el-icon><Connection /></el-icon>
                  <span>Mercado Libre</span>
                </el-checkbox>
                <el-checkbox label="独立站（Shopify）" border>
                  <el-icon><Shop /></el-icon>
                  <span>独立站（Shopify）</span>
                </el-checkbox>
                <el-checkbox label="其他" border>
                  <el-icon><More /></el-icon>
                  <span>其他</span>
                </el-checkbox>
              </el-checkbox-group>
            </el-form-item>

            <!-- 店铺/品牌基础信息 -->
            <el-divider content-position="left">
              <el-icon><OfficeBuilding /></el-icon>
              <span>店铺/品牌基础信息</span>
            </el-divider>

            <el-form-item label="店铺名称" prop="storeName" required>
              <el-input
                v-model="formData.storeName"
                placeholder="请输入店铺名称（中文/英文）"
                maxlength="100"
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon><Shop /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item label="品牌名称" prop="brandName">
              <el-input
                v-model="formData.brandName"
                placeholder="请输入品牌名称（中文/英文，可选其一）"
                maxlength="100"
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon><Trophy /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item label="主营类目" prop="mainCategory" required>
              <el-select v-model="formData.mainCategory" placeholder="请选择主营类目" style="width: 100%" size="large">
                <el-option label="服饰鞋包" value="apparel_footwear" />
                <el-option label="家居" value="home" />
                <el-option label="3C" value="3c" />
                <el-option label="美妆" value="beauty" />
                <el-option label="户外" value="outdoor" />
                <el-option label="宠物" value="pet" />
                <el-option label="母婴" value="maternal_child" />
                <el-option label="工业五金" value="industrial" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>

            <!-- 平台登记信息（动态显示） -->
            <el-divider content-position="left" v-if="formData.platforms.length > 0">
              <el-icon><Setting /></el-icon>
              <span>平台登记信息</span>
            </el-divider>

            <!-- Amazon 平台信息 -->
            <el-card v-if="formData.platforms.includes('Amazon')" class="platform-card" shadow="never">
              <template #header>
                <div class="platform-header">
                  <el-icon><ShoppingBag /></el-icon>
                  <span>Amazon 平台信息</span>
                </div>
              </template>
              <el-form-item label="Seller ID">
                <el-input v-model="formData.amazon.sellerId" placeholder="可选" maxlength="50" clearable />
              </el-form-item>
              <el-form-item label="站点">
                <el-select v-model="formData.amazon.site" placeholder="请选择站点" style="width: 100%">
                  <el-option label="US" value="US" />
                  <el-option label="CA" value="CA" />
                  <el-option label="UK" value="UK" />
                  <el-option label="DE" value="DE" />
                  <el-option label="FR" value="FR" />
                  <el-option label="IT" value="IT" />
                  <el-option label="ES" value="ES" />
                  <el-option label="JP" value="JP" />
                </el-select>
              </el-form-item>
              <el-form-item label="上架品类">
                <el-checkbox-group v-model="formData.amazon.categories">
                  <el-checkbox label="Electronics">Electronics</el-checkbox>
                  <el-checkbox label="Clothing">Clothing</el-checkbox>
                  <el-checkbox label="Home & Kitchen">Home & Kitchen</el-checkbox>
                  <el-checkbox label="Beauty">Beauty</el-checkbox>
                  <el-checkbox label="Sports">Sports</el-checkbox>
                  <el-checkbox label="Other">Other</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              <el-form-item label="现有Listing链接">
                <el-input
                  v-model="formData.amazon.listingUrl"
                  placeholder="可选，粘贴URL"
                  type="textarea"
                  :rows="2"
                />
              </el-form-item>
            </el-card>

            <!-- TikTok Shop 平台信息 -->
            <el-card v-if="formData.platforms.includes('TikTok Shop')" class="platform-card" shadow="never">
              <template #header>
                <div class="platform-header">
                  <el-icon><VideoCamera /></el-icon>
                  <span>TikTok Shop 平台信息</span>
                </div>
              </template>
              <el-form-item label="店铺所在国家/地区">
                <el-select v-model="formData.tiktok.country" placeholder="请选择国家/地区" style="width: 100%">
                  <el-option label="美国" value="US" />
                  <el-option label="英国" value="UK" />
                  <el-option label="东南亚" value="SEA" />
                  <el-option label="其他" value="OTHER" />
                </el-select>
              </el-form-item>
              <el-form-item label="主要带货形式">
                <el-radio-group v-model="formData.tiktok.contentType">
                  <el-radio label="短视频">短视频</el-radio>
                  <el-radio label="直播">直播</el-radio>
                  <el-radio label="达人分销">达人分销</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-card>

            <!-- 产品信息 -->
            <el-divider content-position="left">
              <el-icon><Box /></el-icon>
              <span>你的产品信息（最少输入，给AI判断用）</span>
            </el-divider>

            <el-form-item label="代表性SKU名称" prop="skuName" required>
              <el-input
                v-model="formData.skuName"
                placeholder="请输入代表性SKU名称（中文）"
                maxlength="200"
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon><Box /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item label="核心卖点" prop="sellingPoints" required>
              <el-input
                v-model="formData.sellingPoints"
                type="textarea"
                :rows="4"
                placeholder="请输入3-5条核心卖点（中文，每行一条）"
                maxlength="500"
                show-word-limit
              />
              <div class="form-tip">
                <el-icon><InfoFilled /></el-icon>
                <span>每行一条卖点，建议3-5条</span>
              </div>
            </el-form-item>

            <el-form-item label="材质/参数/认证">
              <el-input
                v-model="formData.materials"
                type="textarea"
                :rows="3"
                placeholder="可选：如 CE/FDA/ISO/ASTM 等"
                maxlength="300"
                show-word-limit
              />
            </el-form-item>

            <!-- 运营目标 -->
            <el-form-item label="运营目标" prop="operationGoal" required>
              <el-radio-group v-model="formData.operationGoal" class="goal-group">
                <el-radio-button label="quick_launch">
                  <el-icon><Lightning /></el-icon>
                  <span>快速上新</span>
                </el-radio-button>
                <el-radio-button label="improve_conversion">
                  <el-icon><TrendCharts /></el-icon>
                  <span>提升转化</span>
                </el-radio-button>
                <el-radio-button label="reduce_risk">
                  <el-icon><Lock /></el-icon>
                  <span>降低违规风险</span>
                </el-radio-button>
                <el-radio-button label="build_brand">
                  <el-icon><Trophy /></el-icon>
                  <span>建立品牌调性</span>
                </el-radio-button>
              </el-radio-group>
            </el-form-item>

            <!-- 按钮区域 -->
            <el-form-item class="form-actions">
              <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting" :icon="MagicStick">
                提交并让AI分析
              </el-button>
              <el-button size="large" @click="handleSaveDraft" :loading="saving" :icon="Document">
                保存草稿
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-main>
    </el-container>

    <!-- 提交加载对话框 -->
    <el-dialog
      v-model="showLoadingDialog"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      width="500px"
      center
      class="loading-dialog"
    >
      <div class="loading-content">
        <el-icon class="loading-icon" :size="64">
          <Loading />
        </el-icon>
        <h3>正在分析你的平台与品牌信息</h3>
        <p class="loading-tip">预计 10-20 秒</p>
        <p class="loading-desc">
          我们将自动识别你的内容策略类型，并生成最匹配的生成规则与合规底线
        </p>
        <el-progress :percentage="loadingProgress" :status="loadingProgress === 100 ? 'success' : undefined" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Loading,
  ArrowLeft,
  Shop,
  Document,
  ShoppingBag,
  VideoCamera,
  ShoppingCart,
  Connection,
  More,
  OfficeBuilding,
  Trophy,
  Setting,
  Box,
  InfoFilled,
  Lightning,
  TrendCharts,
  Lock,
  MagicStick,
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/store'
import Logo from '@/components/Logo.vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const saving = ref(false)
const showLoadingDialog = ref(false)
const loadingProgress = ref(0)

const formData = reactive({
  targetMarket: '',
  platforms: [] as string[],
  storeName: '',
  brandName: '',
  mainCategory: '',
  amazon: {
    sellerId: '',
    site: '',
    categories: [] as string[],
    listingUrl: '',
  },
  tiktok: {
    country: '',
    contentType: '',
  },
  skuName: '',
  sellingPoints: '',
  materials: '',
  operationGoal: '',
})

const rules: FormRules = {
  targetMarket: [{ required: true, message: '请选择目标市场', trigger: 'change' }],
  platforms: [{ required: true, message: '请至少选择一个电商平台', trigger: 'change' }],
  storeName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  mainCategory: [{ required: true, message: '请选择主营类目', trigger: 'change' }],
  skuName: [{ required: true, message: '请输入代表性SKU名称', trigger: 'blur' }],
  sellingPoints: [{ required: true, message: '请输入核心卖点', trigger: 'blur' }],
  operationGoal: [{ required: true, message: '请选择运营目标', trigger: 'change' }],
}

const handleMarketChange = () => {
  // 市场变化时的处理逻辑
}

const handlePlatformChange = () => {
  // 平台变化时的处理逻辑
}

const handleSubmit = async () => {
  if (!formRef.value) return

  // 检查是否登录
  if (!userStore.userInfo?.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      showLoadingDialog.value = true
      loadingProgress.value = 0

      // 模拟进度
      const progressInterval = setInterval(() => {
        if (loadingProgress.value < 90) {
          loadingProgress.value += 10
        }
      }, 1000)

      try {
        // 调用后端API分析品牌信息
        const response = await request.post('/translation/brand/analyze', {
          targetMarket: formData.targetMarket,
          platforms: formData.platforms,
          storeName: formData.storeName,
          brandName: formData.brandName,
          mainCategory: formData.mainCategory,
          amazon: formData.amazon,
          tiktok: formData.tiktok,
          skuName: formData.skuName,
          sellingPoints: formData.sellingPoints.split('\n').filter((s) => s.trim()),
          materials: formData.materials,
          operationGoal: formData.operationGoal,
        })

        clearInterval(progressInterval)
        loadingProgress.value = 100

        // 等待一下再跳转，让用户看到完成状态
        setTimeout(() => {
          showLoadingDialog.value = false
          // 跳转到确认页面，带上分析结果
          router.push({
            path: '/brand-registration/confirm',
            query: {
              data: encodeURIComponent(JSON.stringify(formData)),
              analysis: encodeURIComponent(JSON.stringify(response.data || {})),
            },
          })
        }, 500)
      } catch (error: any) {
        clearInterval(progressInterval)
        showLoadingDialog.value = false
        ElMessage.error(error.message || '提交失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleSaveDraft = async () => {
  if (!formRef.value) return

  saving.value = true
  try {
    // 保存草稿到本地存储
    localStorage.setItem('brandRegistrationDraft', JSON.stringify(formData))
    ElMessage.success('草稿已保存')
  } catch (error) {
    ElMessage.error('保存草稿失败')
  } finally {
    saving.value = false
  }
}

const goToDashboard = () => {
  router.push('/dashboard')
}

// 加载草稿
const loadDraft = () => {
  const draft = localStorage.getItem('brandRegistrationDraft')
  if (draft) {
    try {
      const draftData = JSON.parse(draft)
      Object.assign(formData, draftData)
    } catch (error) {
      console.error('加载草稿失败', error)
    }
  }
}

// 组件挂载时加载草稿
onMounted(() => {
  loadDraft()
  // 检查登录状态
  if (!userStore.userInfo?.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
  }
})
</script>

<style scoped>
.brand-registration-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-attachment: fixed;
}

.registration-shell {
  min-height: 100vh;
}

.registration-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 0 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-circle {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.header-left h1 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #1f2933;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-left p {
  margin: 4px 0 0;
  font-size: 13px;
  color: #6b7280;
}

.registration-main {
  padding: 32px;
  max-width: 1200px;
  margin: 0 auto;
}

.form-card {
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  border-radius: 16px;
  border: none;
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.brand-form {
  padding: 8px 0;
}

.platform-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  width: 100%;
}

.platform-group :deep(.el-checkbox) {
  margin: 0;
  min-width: 140px;
}

.platform-group :deep(.el-checkbox__label) {
  display: flex;
  align-items: center;
  gap: 6px;
}

.platform-card {
  margin: 16px 0;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.platform-card .platform-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #409eff;
}

.goal-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  width: 100%;
}

.goal-group :deep(.el-radio-button__inner) {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 20px;
}

.form-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
}

.form-actions {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: center;
  gap: 16px;
}

.form-actions :deep(.el-form-item__content) {
  justify-content: center;
}

.loading-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.loading-content {
  text-align: center;
  padding: 40px 20px;
}

.loading-icon {
  color: #667eea;
  animation: rotating 2s linear infinite;
  margin-bottom: 20px;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.loading-content h3 {
  margin: 20px 0 12px;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.loading-tip {
  color: #909399;
  font-size: 14px;
  margin: 8px 0 20px;
}

.loading-desc {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
  margin: 20px 0;
}

:deep(.el-divider__text) {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #409eff;
}
</style>
