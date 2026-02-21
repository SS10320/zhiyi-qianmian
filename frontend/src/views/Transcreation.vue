<template>
  <div class="transcreation-container">
    <el-container class="transcreation-shell">
      <el-header class="transcreation-header">
        <div class="header-left">
          <Logo type="circle" size="small" variant="circle" fallback-text="智" />
          <div>
            <h1>跨境智能文化转译引擎 · 控制台</h1>
            <p>面向中国中小卖家的 Amazon US 高级文案助手</p>
          </div>
        </div>
        <div class="header-right">
          <el-button @click="goToBrandRegistration" type="primary" plain>
            品牌登记
          </el-button>
          <el-dropdown>
            <span class="user-info">
              <el-icon><User /></el-icon>
              <span>{{ userStore?.userInfo?.username || userStore?.userInfo?.phone || '用户' }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goBack">返回首页</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="transcreation-main">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="form-card" shadow="hover">
              <TranscreationForm :submitting="loading" @submit="handleSubmit" />
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="preview-card" shadow="hover">
              <PreviewPanel :loading="loading" :error="error" :result="result" />
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import request from '@/utils/request'
import TranscreationForm from '@/components/TranscreationForm.vue'
import PreviewPanel from '@/components/PreviewPanel.vue'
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

const loading = ref(false)
const error = ref<string | null>(null)
const result = ref<any>(null)

const handleSubmit = async (payload: any) => {
  loading.value = true
  error.value = null
  try {
    // 通过统一的 request 客户端调用转译 Orchestrator（经由 Vite 代理到 transcreation-mvp）
    const resp = await request.post('/transcreation/v1/transcreate', payload)
    // request 已经做了 code 判断，这里直接取 data 即可
    result.value = resp.data
    ElMessage.success('文案生成成功！')
  } catch (e: any) {
    error.value = e.message || '请求失败'
    result.value = null
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
}

const goToDashboard = () => {
  router.push('/dashboard')
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.transcreation-container {
  width: 100%;
  min-height: 100vh;
  background: radial-gradient(circle at top left, #e4ecff 0, #f3f6fb 42%, #f3f6fb 100%);
}

.transcreation-shell {
  min-height: 100vh;
}

.transcreation-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #ebeef5;
  background: rgba(255, 255, 255, 0.9);
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-circle {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #1d4f91, #4c7edb);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 18px;
  box-shadow: 0 8px 18px rgba(26, 75, 130, 0.35);
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2933;
}

.header-left p {
  margin: 2px 0 0;
  font-size: 13px;
  color: #6b7280;
}

.transcreation-main {
  padding: 24px;
}

.form-card,
.preview-card {
  height: calc(100vh - 120px);
  overflow: hidden;
}

.form-card :deep(.el-card__body),
.preview-card :deep(.el-card__body) {
  height: 100%;
  overflow-y: auto;
  padding: 20px 22px;
}
</style>
