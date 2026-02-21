<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <div class="logo-section">
            <Logo type="circle" size="small" variant="circle" fallback-text="智" />
          </div>
          <h2 class="brand-name">智译千面</h2>
          <p class="brand-subtitle">智能本地化创意伙伴</p>
        </div>
      </template>
      <el-form :model="loginForm" :rules="passwordRules" ref="passwordFormRef" label-width="0" class="login-form">
          <el-form :model="loginForm" :rules="passwordRules" ref="passwordFormRef" label-width="0">
            <el-form-item prop="phone">
              <el-input
                v-model="loginForm.phone"
                placeholder="请输入手机号"
                maxlength="11"
                clearable
              >
                <template #prefix>
                  <el-icon><Phone /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                clearable
                @keyup.enter="handlePasswordLogin"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                @click="handlePasswordLogin"
                :loading="loading"
                style="width: 100%"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
      </el-form>
      <div class="login-footer">
        <el-link type="primary" @click="goToRegister">还没有账号？立即注册</el-link>
        <el-link type="primary" @click="goToResetPassword" style="margin-left: 20px">修改密码</el-link>
      </div>
      <div class="agreement-section">
        <el-checkbox v-model="agreedTerms" size="small">
          我已阅读并同意
          <el-link type="primary" @click="openAgreement('user-agreement')" :underline="false">
            《用户协议》
          </el-link>
          和
          <el-link type="primary" @click="openAgreement('privacy-policy')" :underline="false">
            《隐私政策》
          </el-link>
        </el-checkbox>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Phone, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import request from '@/utils/request'
import Logo from '@/components/Logo.vue'

const router = useRouter()
const userStore = useUserStore()
const passwordFormRef = ref<FormInstance>()
const loading = ref(false)
const agreedTerms = ref(false)

const loginForm = reactive({
  phone: '',
  password: '',
})

// 手机号验证规则
const phoneRule = [
  { required: true, message: '请输入手机号', trigger: 'blur' },
  {
    pattern: /^1[3-9]\d{9}$/,
    message: '请输入正确的手机号',
    trigger: 'blur',
  },
]

const passwordRules: FormRules = {
  phone: phoneRule,
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

// 密码登录
const handlePasswordLogin = async () => {
  if (!passwordFormRef.value) return

  if (!agreedTerms.value) {
    ElMessage.warning('请先同意用户协议和隐私政策')
    return
  }

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await request.post('/auth/login', {
          phone: loginForm.phone,
          password: loginForm.password,
        })
        userStore.setToken(res.data.token)
        userStore.setUserInfo({
          userId: res.data.userId,
          phone: res.data.phone,
          username: res.data.username,
        })
        ElMessage.success('登录成功')
        router.push('/brand-registration')
      } catch (error: any) {
        ElMessage.error(error.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}

// 跳转注册
const goToRegister = () => {
  router.push('/register')
}

// 打开协议文档
const openAgreement = (type: string) => {
  window.open(`/docs/${type}.md`, '_blank')
}

// 跳转密码重置
const goToResetPassword = () => {
  router.push('/reset-password')
}
</script>

<style scoped>
.login-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
  padding: 20px;
  overflow: hidden;
}

@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

/* 背景装饰 */
.background-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  pointer-events: none;
  overflow: hidden;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  animation: float 20s infinite ease-in-out;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
  animation-delay: 5s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  left: 10%;
  animation-delay: 10s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(30px, -30px) scale(1.1);
  }
  66% {
    transform: translate(-20px, 20px) scale(0.9);
  }
}

.login-card {
  position: relative;
  width: 100%;
  max-width: 480px;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.95);
  z-index: 1;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.card-header {
  text-align: center;
  padding: 10px 0;
}

.logo-section {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.logo-section :deep(.logo-wrapper) {
  max-width: 64px;
  max-height: 64px;
}

.brand-name {
  margin: 0 0 8px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 1px;
}

.brand-subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
  font-weight: 400;
}

.login-tabs {
  margin-top: 20px;
}

.captcha-group {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-image {
  width: 120px;
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.captcha-image img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.captcha-image:hover {
  border-color: #409eff;
}

.code-input-group {
  display: flex;
  gap: 10px;
}

.code-input-group :deep(.el-input) {
  flex: 1;
}

.login-form {
  margin-top: 30px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.login-form :deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.25);
}

.login-form :deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.login-form :deep(.el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.login-form :deep(.el-button--primary:active) {
  transform: translateY(0);
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}

.login-footer :deep(.el-link) {
  font-size: 14px;
  transition: all 0.3s ease;
}

.login-footer :deep(.el-link:hover) {
  transform: translateY(-1px);
}

.agreement-section {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  text-align: center;
}

.agreement-section :deep(.el-checkbox__label) {
  font-size: 12px;
  color: #606266;
}

.agreement-section :deep(.el-link) {
  font-size: 12px;
  margin: 0 2px;
}
</style>
