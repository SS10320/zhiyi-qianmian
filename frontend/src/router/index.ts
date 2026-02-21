import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' },
  },
  {
    path: '/reset-password',
    name: 'ResetPassword',
    component: () => import('@/views/ResetPassword.vue'),
    meta: { title: '重置密码' },
  },
  {
    path: '/transcreation',
    name: 'Transcreation',
    component: () => import('@/views/Transcreation.vue'),
    meta: { title: '智能文化转译引擎' },
  },
  {
    path: '/brand-registration',
    name: 'BrandRegistration',
    component: () => import('@/views/BrandRegistration.vue'),
    meta: { title: '品牌登记' },
  },
  {
    path: '/brand-registration/confirm',
    name: 'BrandRegistrationConfirm',
    component: () => import('@/views/BrandRegistrationConfirm.vue'),
    meta: { title: '登记确认' },
  },
  {
    path: '/data-dashboard',
    name: 'DataDashboard',
    component: () => import('@/views/DataDashboard.vue'),
    meta: { title: '数据轮盘' },
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { title: '控制台' },
  },
  {
    path: '/docs/:key',
    name: 'Document',
    component: () => import('@/views/DocumentView.vue'),
    meta: { title: '产品设计文档' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || '智译千面'} - 智能本地化创意伙伴`
  
  // 如果访问首页且已登录，重定向到控制台
  if (to.path === '/' && localStorage.getItem('token')) {
    next('/dashboard')
  } 
  // 如果直接访问登录页且未登录，允许访问（可以从首页跳转过来）
  else if (to.path === '/login' && !localStorage.getItem('token')) {
    next()
  }
  // 其他情况正常访问
  else {
    next()
  }
})

export default router
