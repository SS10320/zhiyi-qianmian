import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store'

const request = axios.create({
  baseURL: '/api',
  // 全局请求超时时间（毫秒）：部分 DeepSeek 转译请求可能接近 40 秒，这里放宽到 60 秒
  timeout: 60000,
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    // 添加用户ID到请求头（用于品牌分析等需要用户ID的接口）
    if (userStore.userInfo?.userId) {
      config.headers['X-User-Id'] = String(userStore.userInfo.userId)
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    if (error.response?.status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      window.location.href = '/login'
    }
    // 处理业务错误（400, 409等）- 显示后端返回的错误消息
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
      return Promise.reject(new Error(error.response.data.message))
    }
    // 处理其他错误
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
