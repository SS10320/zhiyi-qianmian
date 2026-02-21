<template>
  <div class="dashboard-container">
    <el-container class="dashboard-shell">
      <el-header class="dashboard-header">
        <div class="header-left">
          <Logo type="circle" size="small" variant="circle" fallback-text="智" />
          <div>
            <h1>智译千面 · 控制台</h1>
            <p>一站式 AI 本土化运营中枢</p>
          </div>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-icon><User /></el-icon>
              <span>{{ userStore?.userInfo?.username || userStore?.userInfo?.phone || '用户' }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToHome">返回首页</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="dashboard-main">
        <!-- 欢迎区域 -->
        <el-card class="welcome-card" shadow="hover">
          <div class="welcome-content">
            <div class="welcome-text">
              <h2>欢迎回来，{{ userStore?.userInfo?.username || userStore?.userInfo?.phone || '用户' }}！</h2>
              <p>选择下方功能模块开始使用</p>
            </div>
            <div class="welcome-stats">
              <div class="stat-item">
                <div class="stat-value">{{ stats.brandCount || 0 }}</div>
                <div class="stat-label">已登记品牌</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ stats.translationCount || 0 }}</div>
                <div class="stat-label">转译次数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ stats.dataAnalysisCount || 0 }}</div>
                <div class="stat-label">数据分析</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 功能模块网格 -->
        <el-row :gutter="20" class="modules-grid">
          <!-- 品牌登记 -->
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-card 
              class="module-card brand-module" 
              shadow="hover"
              @click="goToBrandRegistration"
            >
              <div class="module-icon brand-icon">
                <el-icon :size="48"><Shop /></el-icon>
              </div>
              <h3 class="module-title">品牌登记</h3>
              <p class="module-desc">创建品牌档案，配置品牌风格与战场策略</p>
              <div class="module-footer">
                <el-button type="primary" plain>立即使用</el-button>
              </div>
            </el-card>
          </el-col>

          <!-- 智能转译 -->
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-card 
              class="module-card translation-module" 
              shadow="hover"
              @click="goToTranscreation"
            >
              <div class="module-icon translation-icon">
                <el-icon :size="48"><DocumentCopy /></el-icon>
              </div>
              <h3 class="module-title">智能转译</h3>
              <p class="module-desc">AI 驱动的文化转译引擎，生成高质量跨境文案</p>
              <div class="module-footer">
                <el-button type="success" plain>立即使用</el-button>
              </div>
            </el-card>
          </el-col>

          <!-- 数据轮盘 -->
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-card 
              class="module-card data-module" 
              shadow="hover"
              @click="goToDataDashboard"
            >
              <div class="module-icon data-icon">
                <el-icon :size="48"><DataLine /></el-icon>
              </div>
              <h3 class="module-title">数据轮盘</h3>
              <p class="module-desc">亚马逊广告数据分析与 AI 洞察</p>
              <div class="module-footer">
                <el-button type="warning" plain>立即使用</el-button>
              </div>
            </el-card>
          </el-col>

          <!-- 用户中心 -->
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-card 
              class="module-card user-module" 
              shadow="hover"
              @click="showUserInfo"
            >
              <div class="module-icon user-icon">
                <el-icon :size="48"><UserFilled /></el-icon>
              </div>
              <h3 class="module-title">用户中心</h3>
              <p class="module-desc">查看个人信息、账户设置与使用统计</p>
              <div class="module-footer">
                <el-button type="info" plain>查看详情</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 最近活动 -->
        <el-card class="activity-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Clock /></el-icon>
              <span>最近活动</span>
            </div>
          </template>
          <el-empty v-if="recentActivities.length === 0" description="暂无活动记录" />
          <el-timeline v-else>
            <el-timeline-item
              v-for="(activity, index) in recentActivities"
              :key="index"
              :timestamp="activity.time"
              :type="activity.type"
            >
              {{ activity.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-main>
    </el-container>

    <!-- 用户信息对话框 -->
    <el-dialog
      v-model="userInfoDialogVisible"
      title="用户信息"
      width="500px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">
          {{ userStore?.userInfo?.username || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ userStore?.userInfo?.phone || '未绑定' }}
        </el-descriptions-item>
        <el-descriptions-item label="用户ID">
          {{ userStore?.userInfo?.userId || '未知' }}
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">
          {{ userStore?.userInfo?.createTime || '未知' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="userInfoDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  User, 
  ArrowDown, 
  Shop, 
  DocumentCopy, 
  DataLine, 
  UserFilled,
  Clock
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import Logo from '@/components/Logo.vue'

const router = useRouter()
const userStore = useUserStore()

// 检查登录状态
onMounted(() => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
  }
})

// 统计数据
const stats = ref({
  brandCount: 0,
  translationCount: 0,
  dataAnalysisCount: 0
})

// 最近活动
const recentActivities = ref([
  // 可以从后端获取，这里先使用示例数据
  // { time: '2024-02-18 14:30', type: 'primary', content: '创建了品牌登记：示例品牌' },
  // { time: '2024-02-18 13:20', type: 'success', content: '完成了智能转译：产品标题' },
  // { time: '2024-02-18 12:10', type: 'warning', content: '执行了数据分析：ACOS 根因诊断' },
])

// 用户信息对话框
const userInfoDialogVisible = ref(false)

// 导航方法
const goToBrandRegistration = () => {
  router.push('/brand-registration')
}

const goToTranscreation = () => {
  router.push('/transcreation')
}

const goToDataDashboard = () => {
  router.push('/data-dashboard')
}

const goToHome = () => {
  router.push('/')
}

const showUserInfo = () => {
  userInfoDialogVisible.value = true
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.dashboard-shell {
  min-height: 100vh;
}

.dashboard-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logo-circle {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.header-left p {
  margin: 5px 0 0 0;
  font-size: 14px;
  color: #666;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #333;
}

.dashboard-main {
  padding: 30px;
}

.welcome-card {
  margin-bottom: 30px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.welcome-text h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #333;
}

.welcome-text p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.welcome-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.modules-grid {
  margin-bottom: 30px;
}

.module-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 100%;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.module-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.module-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  transition: all 0.3s ease;
}

.brand-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.translation-icon {
  background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
  color: white;
}

.data-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.user-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.module-card:hover .module-icon {
  transform: scale(1.1);
}

.module-title {
  text-align: center;
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #333;
}

.module-desc {
  text-align: center;
  margin: 0 0 20px 0;
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  min-height: 44px;
}

.module-footer {
  text-align: center;
}

.activity-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  font-size: 16px;
}

@media (max-width: 768px) {
  .dashboard-main {
    padding: 15px;
  }

  .welcome-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .welcome-stats {
    width: 100%;
    justify-content: space-around;
  }

  .header-left h1 {
    font-size: 18px;
  }

  .header-left p {
    font-size: 12px;
  }
}
</style>
