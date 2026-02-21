<template>
  <div class="document-container">
    <el-container class="document-shell">
      <el-header class="document-header">
        <div class="header-left">
          <Logo type="circle" size="small" variant="circle" fallback-text="智" />
          <div>
            <h1>{{ documentTitle }}</h1>
            <p>{{ documentSubtitle }}</p>
          </div>
        </div>
        <div class="header-right">
          <el-button @click="goBack" :icon="ArrowLeft">返回首页</el-button>
        </div>
      </el-header>

      <el-main class="document-main">
        <el-card class="document-card" shadow="never">
          <div v-if="documentContent" class="document-content" v-html="documentContent"></div>
          <div v-else class="loading-content">
            <el-skeleton :rows="10" animated />
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import Logo from '@/components/Logo.vue'
import { documentData } from '@/data/documents'

const router = useRouter()
const route = useRoute()

const documentKey = computed(() => route.params.key as string)
const document = computed(() => {
  const key = documentKey.value
  if (!key) {
    return documentData.DEFAULT
  }
  return documentData[key] || documentData.DEFAULT
})
const documentTitle = computed(() => document.value?.title || '产品设计文档')
const documentSubtitle = computed(() => document.value?.subtitle || '智译千面产品设计文档')
const documentContent = computed(() => document.value?.content || '<p>文档不存在</p>')

const goBack = () => {
  router.push('/')
}

onMounted(() => {
  console.log('Document Key:', documentKey.value)
  console.log('Document:', document.value)
})
</script>

<style scoped lang="scss">
.document-container {
  width: 100%;
  min-height: 100vh;
  background: #f5f7fa;
}

.document-shell {
  min-height: 100vh;
}

.document-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: white;
  border-bottom: 1px solid #ebeef5;
  padding: 0 32px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  height: 70px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h1 {
  margin: 0;
  font-size: 24px;
  color: #303133;
  font-weight: 600;
}

.header-left p {
  margin: 4px 0 0 0;
  font-size: 14px;
  color: #909399;
}

.document-main {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.document-card {
  border-radius: 8px;
  padding: 32px;
}

.document-content {
  line-height: 1.8;
  color: #303133;
  
  :deep(h1) {
    font-size: 32px;
    font-weight: 700;
    color: #303133;
    margin: 32px 0 16px 0;
    padding-bottom: 16px;
    border-bottom: 2px solid #409eff;
  }
  
  :deep(h2) {
    font-size: 24px;
    font-weight: 600;
    color: #409eff;
    margin: 24px 0 12px 0;
  }
  
  :deep(h3) {
    font-size: 20px;
    font-weight: 600;
    color: #606266;
    margin: 20px 0 10px 0;
  }
  
  :deep(p) {
    margin: 12px 0;
    font-size: 16px;
  }
  
  :deep(ul), :deep(ol) {
    margin: 12px 0;
    padding-left: 24px;
  }
  
  :deep(li) {
    margin: 8px 0;
    font-size: 16px;
  }
  
  :deep(code) {
    background: #f5f7fa;
    padding: 2px 6px;
    border-radius: 4px;
    font-family: 'Courier New', monospace;
    font-size: 14px;
    color: #e83e8c;
  }
  
  :deep(pre) {
    background: #f5f7fa;
    padding: 16px;
    border-radius: 8px;
    overflow-x: auto;
    margin: 16px 0;
  }
  
  :deep(blockquote) {
    border-left: 4px solid #409eff;
    padding-left: 16px;
    margin: 16px 0;
    color: #606266;
    font-style: italic;
  }
  
  :deep(table) {
    width: 100%;
    border-collapse: collapse;
    margin: 16px 0;
  }
  
  :deep(th), :deep(td) {
    border: 1px solid #ebeef5;
    padding: 12px;
    text-align: left;
  }
  
  :deep(th) {
    background: #f5f7fa;
    font-weight: 600;
  }
}

.loading-content {
  padding: 20px;
}
</style>
