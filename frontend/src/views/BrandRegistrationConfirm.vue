<template>
  <div class="confirm-container">
    <el-container class="confirm-shell">
      <el-header class="confirm-header">
        <div class="header-left">
          <Logo type="circle" size="small" variant="circle" fallback-text="✓" />
          <div>
            <h1>登记成功：请确认信息</h1>
            <p>AI已完成策略匹配</p>
          </div>
        </div>
        <el-button @click="goBack" :icon="ArrowLeft">返回修改</el-button>
      </el-header>

      <el-main class="confirm-main">
        <el-row :gutter="24">
          <!-- 左侧：用户填写的信息 -->
          <el-col :xs="24" :sm="24" :md="14" :lg="14">
            <el-card class="info-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <el-icon><Document /></el-icon>
                  <span>你填写的信息</span>
                </div>
              </template>

              <!-- 市场与平台 -->
              <div class="info-section">
                <h3 class="section-title">
                  <el-icon><Connection /></el-icon>
                  <span>市场与平台</span>
                </h3>
                <div class="info-grid">
                  <div class="info-item">
                    <span class="label">目标市场：</span>
                    <el-tag type="primary" size="large">{{ marketLabel }}</el-tag>
                  </div>
                  <div class="info-item">
                    <span class="label">平台：</span>
                    <div class="platform-tags">
                      <el-tag
                        v-for="(platform, index) in formData.platforms"
                        :key="index"
                        type="success"
                        size="large"
                        style="margin-right: 8px; margin-bottom: 8px"
                      >
                        {{ platform }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 店铺与品牌 -->
              <div class="info-section">
                <h3 class="section-title">
                  <el-icon><OfficeBuilding /></el-icon>
                  <span>店铺与品牌</span>
                </h3>
                <div class="info-grid">
                  <div class="info-item">
                    <span class="label">店铺名：</span>
                    <span class="value">{{ formData.storeName }}</span>
                  </div>
                  <div class="info-item" v-if="formData.brandName">
                    <span class="label">品牌名：</span>
                    <span class="value">{{ formData.brandName }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">主营类目：</span>
                    <el-tag type="info" size="large">{{ categoryLabel }}</el-tag>
                  </div>
                </div>
              </div>

              <!-- 产品概览 -->
              <div class="info-section">
                <h3 class="section-title">
                  <el-icon><Box /></el-icon>
                  <span>产品概览</span>
                </h3>
                <div class="info-grid">
                  <div class="info-item full-width">
                    <span class="label">代表SKU：</span>
                    <span class="value">{{ formData.skuName }}</span>
                  </div>
                  <div class="info-item full-width">
                    <span class="label">核心卖点：</span>
                    <div class="value selling-points">
                      <el-tag
                        v-for="(point, index) in sellingPointsList"
                        :key="index"
                        type="warning"
                        size="large"
                        effect="plain"
                        style="margin-right: 8px; margin-bottom: 8px"
                      >
                        {{ point }}
                      </el-tag>
                    </div>
                  </div>
                  <div class="info-item full-width" v-if="formData.materials">
                    <span class="label">认证/标准：</span>
                    <span class="value">{{ formData.materials || '无' }}</span>
                  </div>
                </div>
              </div>

              <!-- 操作按钮 -->
              <div class="action-buttons">
                <el-button type="primary" size="large" @click="handleConfirm" :icon="Check">
                  确认无误，进入内容工作台
                </el-button>
                <el-button size="large" @click="handleGoBack" :icon="Edit">返回修改</el-button>
              </div>
            </el-card>
          </el-col>

          <!-- 右侧：AI反馈模块 -->
          <el-col :xs="24" :sm="24" :md="10" :lg="10">
            <el-card class="ai-feedback-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <el-icon class="ai-icon"><MagicStick /></el-icon>
                  <span>AI已完成策略归类</span>
                </div>
                <div class="card-subtitle">用于后续文案与合规规则自动适配</div>
              </template>

              <div class="ai-feedback-content">
                <!-- 策略类型 -->
                <div class="feedback-item highlight">
                  <div class="feedback-label">
                    <el-icon><Trophy /></el-icon>
                    <span>你的品牌内容策略类型：</span>
                  </div>
                  <div class="feedback-value strategy-type">
                    {{ aiAnalysis.battlefieldLabel || '高感知身份表达型' }}
                    <el-tag type="success" size="small" style="margin-left: 8px">系统判定</el-tag>
                  </div>
                </div>

                <!-- 置信度 -->
                <div class="feedback-item">
                  <div class="feedback-label">
                    <el-icon><DataAnalysis /></el-icon>
                    <span>置信度：</span>
                  </div>
                  <div class="feedback-value">
                    <el-progress
                      :percentage="(aiAnalysis.confidence || 0.86) * 100"
                      :format="(val) => `${(val / 100).toFixed(2)}`"
                      :color="getConfidenceColor(aiAnalysis.confidence || 0.86)"
                      :stroke-width="12"
                      text-inside
                    />
                  </div>
                </div>

                <!-- 判定依据 -->
                <div class="feedback-item">
                  <div class="feedback-label">
                    <el-icon><Document /></el-icon>
                    <span>判定依据：</span>
                  </div>
                  <div class="feedback-value feedback-text">
                    {{ aiAnalysis.reasoning || '你的卖点更偏向"审美气质/文化表达"（如：气质、东方韵味），场景更偏向"社交展示/仪式感"（如：宴会、拍照）' }}
                  </div>
                </div>

                <!-- 生成策略 -->
                <div class="feedback-item">
                  <div class="feedback-label">
                    <el-icon><Setting /></el-icon>
                    <span>系统将自动启用的生成策略：</span>
                  </div>
                  <div class="feedback-value feedback-text">
                    <ul class="strategy-list">
                      <li v-for="(strategy, index) in aiAnalysis.strategies" :key="index">
                        <el-icon><Check /></el-icon>
                        <span>{{ strategy }}</span>
                      </li>
                      <li v-if="!aiAnalysis.strategies || aiAnalysis.strategies.length === 0">
                        <el-icon><Check /></el-icon>
                        <span>避免将"气质/显瘦/东方韵味"直译为抽象词，转为更具体的英文表达</span>
                      </li>
                      <li v-if="!aiAnalysis.strategies || aiAnalysis.strategies.length === 0">
                        <el-icon><Check /></el-icon>
                        <span>文案会更强调"风格叙事 + 场景氛围 + 文化尊重"，减少参数堆砌</span>
                      </li>
                    </ul>
                  </div>
                </div>

                <!-- 合规提示 -->
                <div class="feedback-item" v-if="aiAnalysis.complianceTips">
                  <div class="feedback-label">
                    <el-icon><Warning /></el-icon>
                    <span>合规提示：</span>
                  </div>
                  <div class="feedback-value feedback-text compliance-tip">
                    {{ aiAnalysis.complianceTips }}
                  </div>
                </div>
              </div>

              <!-- 继续按钮 -->
              <div class="continue-button">
                <el-button type="primary" size="large" @click="handleContinue" style="width: 100%" :icon="Right">
                  开始生成我的{{ platformLabel }}内容
                </el-button>
                <div class="button-tip">跳转内容工作台，带上 AI 识别的战场标签与规则包</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import Logo from '@/components/Logo.vue'
import {
  Check,
  ArrowLeft,
  Document,
  Connection,
  OfficeBuilding,
  Box,
  Trophy,
  MagicStick,
  DataAnalysis,
  Setting,
  Warning,
  Right,
  Edit,
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const formData = ref<any>({})
const aiAnalysis = ref<any>({})

// 市场标签映射
const marketMap: Record<string, string> = {
  US: '美国（US）',
  EU: '欧盟',
  JP: '日本',
  SEA: '东南亚',
  OTHER: '其他',
}

// 类目标签映射
const categoryMap: Record<string, string> = {
  apparel_footwear: '服饰鞋包',
  home: '家居',
  '3c': '3C',
  beauty: '美妆',
  outdoor: '户外',
  pet: '宠物',
  maternal_child: '母婴',
  industrial: '工业五金',
  other: '其他',
}

const marketLabel = computed(() => {
  return marketMap[formData.value.targetMarket] || formData.value.targetMarket
})

const categoryLabel = computed(() => {
  return categoryMap[formData.value.mainCategory] || formData.value.mainCategory
})

const sellingPointsList = computed(() => {
  if (!formData.value.sellingPoints) return []
  if (Array.isArray(formData.value.sellingPoints)) {
    return formData.value.sellingPoints.filter((s: string) => s.trim())
  }
  return formData.value.sellingPoints
    .split('\n')
    .filter((s: string) => s.trim())
    .map((s: string) => s.trim())
})

const platformLabel = computed(() => {
  if (formData.value.platforms && formData.value.platforms.length > 0) {
    return formData.value.platforms.join('/')
  }
  return '平台'
})

const getConfidenceColor = (confidence: number) => {
  if (confidence >= 0.8) return '#67c23a'
  if (confidence >= 0.6) return '#e6a23c'
  return '#f56c6c'
}

const handleConfirm = () => {
  // 跳转到内容工作台（转译引擎）
  router.push({
    path: '/transcreation',
    query: {
      battlefield: aiAnalysis.value.battlefield || 'identity_expressive',
      brandId: aiAnalysis.value.brandId || '',
    },
  })
}

const handleContinue = () => {
  handleConfirm()
}

const handleGoBack = () => {
  router.push({
    path: '/brand-registration',
    query: {
      data: encodeURIComponent(JSON.stringify(formData.value)),
    },
  })
}

const goBack = () => {
  handleGoBack()
}

onMounted(() => {
  // 从路由参数中获取数据
  const dataParam = route.query.data as string
  const analysisParam = route.query.analysis as string

  if (dataParam) {
    try {
      formData.value = JSON.parse(decodeURIComponent(dataParam))
    } catch (error) {
      ElMessage.error('数据解析失败')
      router.push('/brand-registration')
    }
  } else {
    ElMessage.warning('缺少必要数据，返回登记页面')
    router.push('/brand-registration')
  }

  if (analysisParam) {
    try {
      aiAnalysis.value = JSON.parse(decodeURIComponent(analysisParam))
    } catch (error) {
      // 如果没有分析结果，使用默认值
      aiAnalysis.value = {
        battlefieldLabel: '高感知身份表达型',
        confidence: 0.86,
        reasoning:
          '你的卖点更偏向"审美气质/文化表达"（如：气质、东方韵味），场景更偏向"社交展示/仪式感"（如：宴会、拍照）',
        strategies: [
          '避免将"气质/显瘦/东方韵味"直译为抽象词，转为更具体的英文表达',
          '文案会更强调"风格叙事 + 场景氛围 + 文化尊重"，减少参数堆砌',
        ],
        complianceTips:
          '若涉及功效性表述（例如"显瘦效果保证"），会自动降级为更安全表述，降低平台风险',
      }
    }
  } else {
    // 使用默认分析结果
    aiAnalysis.value = {
      battlefieldLabel: '高感知身份表达型',
      confidence: 0.86,
      reasoning:
        '你的卖点更偏向"审美气质/文化表达"（如：气质、东方韵味），场景更偏向"社交展示/仪式感"（如：宴会、拍照）',
      strategies: [
        '避免将"气质/显瘦/东方韵味"直译为抽象词，转为更具体的英文表达',
        '文案会更强调"风格叙事 + 场景氛围 + 文化尊重"，减少参数堆砌',
      ],
      complianceTips:
        '若涉及功效性表述（例如"显瘦效果保证"），会自动降级为更安全表述，降低平台风险',
    }
  }
})
</script>

<style scoped>
.confirm-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-attachment: fixed;
}

.confirm-shell {
  min-height: 100vh;
}

.confirm-header {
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
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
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

.confirm-main {
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
}

.info-card,
.ai-feedback-card {
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  border-radius: 16px;
  border: none;
  overflow: hidden;
  height: 100%;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
}

.ai-icon {
  color: #667eea;
  font-size: 20px;
}

.card-subtitle {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  font-weight: normal;
}

.info-section {
  margin-bottom: 32px;
  padding-bottom: 32px;
  border-bottom: 1px solid #ebeef5;
}

.info-section:last-child {
  border-bottom: none;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.info-item.full-width {
  flex-direction: column;
  align-items: flex-start;
}

.info-item .label {
  font-weight: 500;
  color: #606266;
  min-width: 100px;
  flex-shrink: 0;
}

.info-item .value {
  color: #303133;
  flex: 1;
  font-size: 14px;
}

.platform-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.selling-points {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.action-buttons {
  margin-top: 32px;
  display: flex;
  gap: 12px;
  justify-content: center;
}

.ai-feedback-content {
  margin-bottom: 24px;
}

.feedback-item {
  margin-bottom: 24px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.feedback-item.highlight {
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%);
  border: 1px solid #b3d8ff;
}

.feedback-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.feedback-label {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.feedback-value {
  color: #303133;
}

.strategy-type {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
  padding: 12px 16px;
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  margin-top: 8px;
}

.feedback-text {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
}

.strategy-list {
  margin: 12px 0;
  padding-left: 0;
  list-style: none;
}

.strategy-list li {
  margin-bottom: 10px;
  line-height: 1.8;
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px;
  background: #fff;
  border-radius: 4px;
}

.strategy-list li .el-icon {
  color: #67c23a;
  margin-top: 4px;
  flex-shrink: 0;
}

.compliance-tip {
  padding: 12px 16px;
  background: #fef0f0;
  border-left: 4px solid #f56c6c;
  border-radius: 4px;
  margin-top: 8px;
}

.continue-button {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #ebeef5;
}

.button-tip {
  font-size: 12px;
  color: #909399;
  text-align: center;
  margin-top: 8px;
}

@media (max-width: 768px) {
  .confirm-main {
    padding: 16px;
  }

  .info-card,
  .ai-feedback-card {
    margin-bottom: 16px;
  }
}
</style>
