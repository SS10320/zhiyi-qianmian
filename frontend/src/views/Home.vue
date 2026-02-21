<template>
  <div class="home-container">
    <el-container class="shell">
      <el-header class="header">
        <div class="header-left">
          <Logo type="circle" size="small" variant="circle" fallback-text="智" />
          <div class="brand-text">
            <h1>智译千面</h1>
            <span class="subtitle">AI 本土化深度转译 · 品牌风格中枢 · 合规守护</span>
          </div>
        </div>
        <div class="header-right">
          <template v-if="!isLoggedIn">
            <el-button text class="header-link">产品文档</el-button>
            <el-button text class="header-link">解决方案</el-button>
            <el-button @click="goTo('Register')">免费注册</el-button>
            <el-button type="primary" @click="goTo('Login')">立即登录</el-button>
          </template>
          <template v-else>
            <el-dropdown>
              <span class="user-info">
                <el-icon><User /></el-icon>
                <span>{{ userStore.userInfo?.username || userStore.userInfo?.phone || '用户' }}</span>
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="goToDashboard">控制台</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </el-header>
      <el-main class="main">
        <div class="main-inner">
          <el-row :gutter="24">
            <el-col :span="15">
              <el-card class="hero-card" shadow="hover">
                <div class="hero-grid">
                  <div class="hero-copy">
                    <h2 class="hero-title">一站式 AI 本土化运营中枢</h2>
                    <p class="hero-subtitle">
                      把品牌风格、文化语境、合规规则与数据效果统一到一套「可治理」的产品体系里，让每一句跨境文案都可追溯、可优化、可合规。
                    </p>
                    <div class="hero-actions">
                      <el-button type="primary" size="large" @click="goTo('Register')">免费注册</el-button>
                      <el-button size="large" plain @click="goTo('Login')">立即登录</el-button>
                      <el-button size="large" plain @click="openDoc('BRAND_STYLE_HUB')">查看产品设计蓝图</el-button>
                    </div>
                    <div class="hero-metrics">
                      <div class="metric-item">
                        <div class="metric-value">4</div>
                        <div class="metric-label">文化战场策略</div>
                      </div>
                      <div class="metric-item">
                        <div class="metric-value">20+</div>
                        <div class="metric-label">核心业务表 & 规则</div>
                      </div>
                      <div class="metric-item">
                        <div class="metric-value">全链路</div>
                        <div class="metric-label">加密与跨境合规</div>
                      </div>
                    </div>
                  </div>
                  <div class="hero-visual">
                    <div class="hero-orbit">
                      <div class="orbit-center">Brand</div>
                      <div class="orbit-node orbit-node-1">Culture</div>
                      <div class="orbit-node orbit-node-2">Copy</div>
                      <div class="orbit-node orbit-node-3">Data</div>
                      <div class="orbit-node orbit-node-4">Compliance</div>
                    </div>
                    <p class="hero-visual-caption">品牌档案 → 战场策略 → 文案版本 → 数据与合规闭环</p>
                  </div>
                </div>
              </el-card>

              <el-card class="timeline-card" shadow="never">
                <template #header>
                  <div class="card-header">
                    <span>一张看懂「智译千面」的产品蓝图</span>
                  </div>
                </template>
                <div class="hero-content">
                <el-timeline>
                  <el-timeline-item timestamp="品牌风格中枢" type="primary">
                    <div class="timeline-item">
                      <div class="title">品牌档案 & JSON Schema</div>
                      <div class="desc">沉淀品牌风格、品类属性与场景资产，驱动全链路统一调性。</div>
                      <el-button text size="small" @click="openDoc('BRAND_STYLE_HUB')">查看品牌风格中枢设计</el-button>
                    </div>
                  </el-timeline-item>
                  <el-timeline-item timestamp="智能文化转译引擎" type="success">
                    <div class="timeline-item">
                      <div class="title">四大战场策略 + LLaMA 3</div>
                      <div class="desc">身份感、专业信任、生活场景、合规敏感四大战场差异化生成文案。</div>
                      <el-button text size="small" @click="openDoc('TRANSLATION_ENGINE')">查看转译引擎设计</el-button>
                    </div>
                  </el-timeline-item>
                  <el-timeline-item timestamp="数据分析与洞察" type="info">
                    <div class="timeline-item">
                      <div class="title">市场 / 竞品 / 效果三维数据</div>
                      <div class="desc">从趋势、对标与转化表现中持续迭代文案策略。</div>
                      <el-button text size="small" @click="openDoc('DATA_ANALYSIS_PANEL')">查看数据面板设计</el-button>
                    </div>
                  </el-timeline-item>
                  <el-timeline-item timestamp="全球合规与增值服务" type="warning">
                    <div class="timeline-item">
                      <div class="title">合规模块 + 商标筛查 / 行业包 / 洞察报告</div>
                      <div class="desc">敏感词过滤、规则校验到商标冲突筛查与行业增强，一站式守护。</div>
                      <el-button text size="small" @click="openDoc('COMPLIANCE_AND_VA')">查看合规 & 增值服务</el-button>
                    </div>
                  </el-timeline-item>
                </el-timeline>
              </div>
              </el-card>
            </el-col>

            <el-col :span="9">
              <el-card class="entry-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>快速入口</span>
                </div>
              </template>
              <el-menu class="entry-menu">
                <el-menu-item index="brand" @click="openDoc('BRAND_STYLE_HUB')">
                  品牌风格中枢
                </el-menu-item>
                <el-menu-item index="translation" @click="goToTranscreation">
                  智能文化转译引擎
                </el-menu-item>
                <el-menu-item index="analysis" @click="openDoc('DATA_ANALYSIS_PANEL')">
                  数据分析面板
                </el-menu-item>
                <el-menu-item index="compliance" @click="openDoc('COMPLIANCE_MODULE')">
                  合规校验模块
                </el-menu-item>
                <el-menu-item index="copywriting" @click="openDoc('COPYWRITING_VERSION_SERVICE')">
                  文案版本 & 平台变体
                </el-menu-item>
                <el-menu-item index="subscription" @click="openDoc('SAAS_SUBSCRIPTION_PLANS')">
                  SaaS 套餐 & 计费
                </el-menu-item>
                <el-menu-item index="value-added" @click="openDoc('VALUE_ADDED_SERVICES')">
                  增值服务（商标/行业包/报告）
                </el-menu-item>
                <el-menu-item index="security" @click="openDoc('SECURITY_GDPR_CCPA_AES')">
                  安全 & GDPR/CCPA
                </el-menu-item>
                <el-menu-item index="feedback" @click="openDoc('WECHATPAY_ORG_RBAC_BILLING')">
                  组织协同 · 支付 · 反馈迭代
                </el-menu-item>
              </el-menu>
            </el-card>

            <el-card class="feedback-card" shadow="never">
              <template #header>
                <div class="card-header">
                  <span>体验反馈</span>
                </div>
              </template>
              <div class="feedback-content">
                <el-rate v-model="rating" allow-half />
                <el-input
                  v-model="feedback"
                  type="textarea"
                  :rows="3"
                  placeholder="欢迎记录你想优先打磨的功能 / 使用感受..."
                />
                <el-button type="primary" size="small" class="feedback-btn" @click="submitFeedback">
                  提交反馈（写入迭代面板）
                </el-button>
              </div>
            </el-card>
          </el-col>
          </el-row>
        </div>
      </el-main>
      <el-footer class="footer">
        <span class="footer-text">智译千面 · 产品蓝图演示页（Front-end Landing）</span>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { User, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import Logo from '@/components/Logo.vue'

const router = useRouter()
const userStore = useUserStore()

// 检查是否已登录
const isLoggedIn = computed(() => !!userStore.token)

// 如果已登录，自动跳转到控制台
onMounted(() => {
  if (isLoggedIn.value) {
    router.push('/dashboard')
  }
})

const rating = ref(0)
const feedback = ref('')

const goTo = (name: string) => {
  if (name === 'Login' || name === 'Register') {
    router.push(`/${name.toLowerCase()}`)
  } else {
    router.push({ name })
  }
}

const goToTranscreation = () => {
  router.push('/transcreation')
}

const goToDashboard = () => {
  router.push('/dashboard')
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

const openDoc = (key: string) => {
  // 跳转到文档页面
  router.push(`/docs/${key}`)
}

const submitFeedback = async () => {
  if (!feedback.value) {
    ElMessage.warning('请先填写反馈内容')
    return
  }
  try {
    await axios.post('/auth/iter/feedback', {
      userId: null,
      orgId: null,
      featureKey: 'landing.home',
      scene: 'home_overview',
      rating: rating.value || null,
      feedbackType: 'idea',
      content: feedback.value,
      metaJson: null,
    })
    ElMessage.success('感谢你的反馈，已写入迭代面板')
    feedback.value = ''
    rating.value = 0
  } catch (e) {
    ElMessage.error('提交失败，请稍后重试')
  }
}
</script>

<style scoped>
.home-container {
  width: 100%;
  height: 100vh;
  background: radial-gradient(circle at top left, #f0f5ff 0, #f9fbff 40%, #ffffff 100%);
}

.shell {
  height: 100%;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #ebeef5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #7c8cff);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 18px;
  box-shadow: 0 10px 20px rgba(64, 158, 255, 0.35);
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.header-left h1 {
  margin: 0;
  font-size: 24px;
  color: #409eff;
  letter-spacing: 2px;
}

.subtitle {
  color: #909399;
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-link {
  color: #606266;
}

.header-link:hover {
  color: #409eff;
}

.main {
  padding-top: 24px;
}

.main-inner {
  max-width: 1200px;
  margin: 0 auto;
}

.hero-card {
  margin-bottom: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.04);
  border-radius: 12px;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.hero-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(0, 1fr);
  gap: 24px;
  align-items: center;
}

.hero-copy {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.hero-content {
  padding: 8px 0;
}

.hero-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.hero-subtitle {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: #606266;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.hero-metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  margin-top: 4px;
}

.metric-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.metric-value {
  font-size: 20px;
  font-weight: 700;
  color: #409eff;
}

.metric-label {
  font-size: 12px;
  color: #909399;
}

.hero-visual {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.hero-orbit {
  position: relative;
  width: 220px;
  height: 220px;
  border-radius: 50%;
  border: 1px dashed rgba(64, 158, 255, 0.35);
  background: radial-gradient(circle at center, #ffffff, #f3f7ff);
}

.orbit-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 84px;
  height: 84px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  box-shadow: 0 10px 25px rgba(64, 158, 255, 0.45);
}

.orbit-node {
  position: absolute;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  background: #ffffff;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
  color: #606266;
}

.orbit-node-1 {
  top: 6%;
  left: 50%;
  transform: translateX(-50%);
}

.orbit-node-2 {
  bottom: 8%;
  left: 12%;
}

.orbit-node-3 {
  bottom: 8%;
  right: 12%;
}

.orbit-node-4 {
  top: 20%;
  right: -4%;
}

.hero-visual-caption {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.timeline-card {
  margin-top: 16px;
}

.timeline-item .title {
  font-weight: 600;
  margin-bottom: 4px;
}

.timeline-item .desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}

.entry-card {
  min-height: 260px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.04);
  border-radius: 12px;
}

.entry-menu {
  border-right: none;
}

.feedback-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.feedback-btn {
  align-self: flex-end;
}

.footer {
  text-align: center;
  color: #a0a3b5;
  font-size: 12px;
  border-top: 1px solid #ebeef5;
}

.footer-text {
  letter-spacing: 1px;
}

@media (max-width: 992px) {
  .hero-grid {
    grid-template-columns: 1fr;
  }

  .main-inner {
    padding: 0 12px;
  }

  .hero-card {
    margin-bottom: 12px;
  }

  .header {
    padding-inline: 12px;
  }

  .header-right {
    gap: 4px;
  }

  .header-link {
    display: none;
  }
}
</style>
