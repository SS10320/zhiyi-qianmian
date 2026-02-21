import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api/auth': {
        target: 'http://localhost:8089', // auth-service
        changeOrigin: true,
      },
      '/api/translation': {
        target: 'http://localhost:8084', // translation-service (新端口)
        changeOrigin: true,
      },
      // 转译控制台 Orchestrator（Node 服务：transcreation-mvp，端口 4000）
      // 前端通过 /api/transcreation 前缀访问，后端实际路由为 /v1/transcreate 等
      '/api/transcreation': {
        target: 'http://localhost:4000',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/transcreation/, ''),
      },
      '/api': {
        target: 'http://localhost:8089', // 默认指向 auth-service
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: 'dist',
    sourcemap: true,
    chunkSizeWarningLimit: 1000,
  },
})
