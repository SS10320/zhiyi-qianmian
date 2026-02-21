<template>
  <div class="reset-password-container">
    <el-card class="reset-password-card">
      <template #header>
        <div class="card-header">
          <h2>修改密码</h2>
          <p>无短信能力下：请使用旧密码 + 图形验证码修改</p>
        </div>
      </template>
      <el-form :model="resetForm" :rules="rules" ref="resetFormRef" label-width="0">
        <el-form-item prop="phone">
          <el-input
            v-model="resetForm.phone"
            placeholder="请输入手机号"
            maxlength="11"
            clearable
          >
            <template #prefix>
              <el-icon><Phone /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="captchaCode">
          <div class="captcha-group">
            <el-input
              v-model="resetForm.captchaCode"
              placeholder="请输入图形验证码"
              maxlength="4"
              clearable
              style="flex: 1"
            >
              <template #prefix>
                <el-icon><Picture /></el-icon>
              </template>
            </el-input>
            <div class="captcha-image" @click="refreshCaptcha">
              <img v-if="captchaImage" :src="captchaImage" alt="验证码" />
              <span v-else>点击获取</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item prop="oldPassword">
          <el-input
            v-model="resetForm.oldPassword"
            type="password"
            placeholder="请输入旧密码"
            show-password
            clearable
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="newPassword">
          <el-input
            v-model="resetForm.newPassword"
            type="password"
            placeholder="请设置新密码（至少6位）"
            show-password
            clearable
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="resetForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
            clearable
            @keyup.enter="handleReset"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleReset"
            :loading="loading"
            style="width: 100%"
            size="large"
          >
            修改密码
          </el-button>
        </el-form-item>
      </el-form>
      <div class="reset-footer">
        <el-link type="primary" @click="goToLogin">返回登录</el-link>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Phone, Lock, Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const resetFormRef = ref<FormInstance>()
const loading = ref(false)
const captchaImage = ref('')
const captchaLoading = ref(false)

const resetForm = reactive({
  phone: '',
  captchaId: '',
  captchaCode: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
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

// 密码验证规则
const validatePassword = (rule: any, value: string, callback: Function) => {
  if (!value) {
    callback(new Error('请输入新密码'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6位'))
  } else {
    callback()
  }
}

// 确认密码验证规则
const validateConfirmPassword = (rule: any, value: string, callback: Function) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== resetForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  phone: phoneRule,
  captchaCode: [
    { required: true, message: '请输入图形验证码', trigger: 'blur' },
    { pattern: /^[0-9A-Za-z]{4}$/, message: '图形验证码为4位字符', trigger: 'blur' },
  ],
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }],
}

// 获取图形验证码
const loadCaptcha = async () => {
  captchaLoading.value = true
  try {
    const res = await request.get('/auth/captcha')
    resetForm.captchaId = res.data.captchaId
    captchaImage.value = res.data.imageBase64
  } catch (error: any) {
    ElMessage.error('获取图形验证码失败')
  } finally {
    captchaLoading.value = false
  }
}

// 刷新图形验证码
const refreshCaptcha = () => {
  resetForm.captchaCode = ''
  loadCaptcha()
}

// 重置密码
const handleReset = async () => {
  if (!resetFormRef.value) return

  await resetFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await request.post('/auth/reset-password', {
          phone: resetForm.phone,
          oldPassword: resetForm.oldPassword,
          newPassword: resetForm.newPassword,
          captchaId: resetForm.captchaId,
          captchaCode: resetForm.captchaCode,
        })
        ElMessage.success('密码修改成功，请使用新密码登录')
        router.push('/login')
      } catch (error: any) {
        ElMessage.error(error.message || '密码重置失败')
      } finally {
        loading.value = false
      }
    }
  })
}

// 跳转登录
const goToLogin = () => {
  router.push('/login')
}

// 组件挂载时加载图形验证码
onMounted(() => {
  loadCaptcha()
})
</script>

<style scoped>
.reset-password-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.reset-password-card {
  width: 100%;
  max-width: 500px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0 0 8px 0;
  color: #409eff;
  font-size: 28px;
  font-weight: 600;
}

.card-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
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
  font-size: 12px;
  color: #909399;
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

.reset-footer {
  text-align: center;
  margin-top: 20px;
}
</style>
