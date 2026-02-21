<template>
  <div class="data-dashboard-container">
    <el-container class="dashboard-shell">
      <el-header class="dashboard-header">
        <div class="header-left">
          <Logo type="circle" size="small" variant="circle" fallback-text="数" />
          <div>
            <h1>数据轮盘 · 智能数据分析</h1>
            <p>基于数据库和 AI 的数据分析与可视化平台</p>
          </div>
        </div>
        <div class="header-right">
          <el-button @click="goToDashboard" type="primary" plain>
            控制台
          </el-button>
          <el-dropdown>
            <span class="user-info">
              <el-icon><User /></el-icon>
              <span>{{ userStore?.userInfo?.username || userStore?.userInfo?.phone || '用户' }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToDashboard">返回控制台</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="dashboard-main">
        <!-- 提示信息 -->
        <el-alert
          v-if="showMetabaseTip"
          type="info"
          :closable="true"
          @close="showMetabaseTip = false"
          style="margin-bottom: 20px"
        >
          <template #title>
            <strong>💡 提示：</strong> 建议部署 Metabase 等 BI 工具来连接数据库，实现更强大的数据可视化功能。
            <el-link type="primary" href="https://www.metabase.com/docs/latest/installation-and-operation/installation.html" target="_blank" style="margin-left: 10px">
              查看 Metabase 安装指南
            </el-link>
          </template>
        </el-alert>

        <!-- 搜索区域 -->
        <el-card class="search-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Search /></el-icon>
              <span>数据查询</span>
            </div>
          </template>
          
          <el-form :model="queryForm" label-width="120px" @submit.prevent="handleQuery">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="查询类型">
                  <el-radio-group v-model="queryForm.queryType" @change="handleQueryTypeChange">
                    <el-radio label="trend">趋势分析</el-radio>
                    <el-radio label="summary">数据摘要</el-radio>
                    <el-radio label="anomaly">异常检测</el-radio>
                    <el-radio label="custom">自定义查询</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="分析维度">
                  <el-select v-model="queryForm.analysisDimension" placeholder="选择分析维度" clearable>
                    <el-option label="销售数据" value="sales" />
                    <el-option label="价格趋势" value="price" />
                    <el-option label="排名变化" value="rank" />
                    <el-option label="评论分析" value="reviews" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item 
                  :label="queryForm.queryType === 'custom' ? '自然语言查询' : '关键词/商品ID'"
                  :required="queryForm.queryType === 'custom'">
                  <el-input
                    v-model="queryForm.keyword"
                    :placeholder="queryForm.queryType === 'custom' 
                      ? '例如：分析最近30天的销售趋势，找出异常点' 
                      : '输入关键词或商品ID（多个用逗号分隔）'"
                    clearable
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="时间范围">
                  <el-select v-model="queryForm.timeRange" placeholder="选择时间范围">
                    <el-option label="最近7天" value="7d" />
                    <el-option label="最近30天" value="30d" />
                    <el-option label="最近90天" value="90d" />
                    <el-option label="自定义" value="custom" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20" v-if="queryForm.timeRange === 'custom'">
              <el-col :span="12">
                <el-form-item label="开始日期">
                  <el-date-picker
                    v-model="queryForm.startDate"
                    type="date"
                    placeholder="选择开始日期"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="结束日期">
                  <el-date-picker
                    v-model="queryForm.endDate"
                    type="date"
                    placeholder="选择结束日期"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item>
              <el-button type="primary" @click="handleQuery" :loading="loading" size="large">
                <el-icon><Search /></el-icon>
                开始分析
              </el-button>
              <el-button @click="handleReset" size="large">重置</el-button>
              <el-button @click="openMetabaseGuide" type="info" size="large" plain>
                <el-icon><Link /></el-icon>
                查看 BI 工具配置指南
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 结果展示区域 -->
        <div v-if="result" class="results-section">
          <!-- 数据来源提示 -->
          <el-alert
            v-if="result.rawData?.data_source === 'sample'"
            type="warning"
            :closable="false"
            style="margin-bottom: 20px"
          >
            <template #title>
              <strong>提示：</strong> 当前显示的是示例数据。请先配置数据源：
              <ul style="margin: 10px 0 0 20px; padding: 0">
                <li>在数据库中创建商品数据表（如 product_sales）</li>
                <li>或部署 Metabase 等 BI 工具连接数据库</li>
                <li>或通过爬虫/API 定期抓取数据存入数据库</li>
              </ul>
            </template>
          </el-alert>

          <!-- 数据摘要 -->
          <el-row :gutter="20" class="summary-row">
            <el-col :span="6" v-if="result.summary?.totalSales">
              <el-card class="summary-card" shadow="hover">
                <div class="summary-item">
                  <div class="summary-label">总销售额</div>
                  <div class="summary-value">¥{{ formatNumber(result.summary.totalSales) }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6" v-if="result.summary?.avgPrice">
              <el-card class="summary-card" shadow="hover">
                <div class="summary-item">
                  <div class="summary-label">平均价格</div>
                  <div class="summary-value">¥{{ formatNumber(result.summary.avgPrice) }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6" v-if="result.summary?.totalQuantity">
              <el-card class="summary-card" shadow="hover">
                <div class="summary-item">
                  <div class="summary-label">总销量</div>
                  <div class="summary-value">{{ formatNumber(result.summary.totalQuantity) }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6" v-if="result.summary?.productCount">
              <el-card class="summary-card" shadow="hover">
                <div class="summary-item">
                  <div class="summary-label">商品数量</div>
                  <div class="summary-value">{{ result.summary.productCount }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- AI分析结果 -->
          <el-card class="ai-analysis-card" shadow="hover" v-if="result.aiAnalysis">
            <template #header>
              <div class="card-header">
                <el-icon><Connection /></el-icon>
                <span>AI 智能分析</span>
              </div>
            </template>
            
            <div v-if="result.aiAnalysis.insights" class="insights-section">
              <h3>核心洞察</h3>
              <p class="insights-text">{{ result.aiAnalysis.insights }}</p>
            </div>

            <el-divider v-if="result.aiAnalysis.keyFindings && result.aiAnalysis.keyFindings.length > 0" />

            <div v-if="result.aiAnalysis.keyFindings && result.aiAnalysis.keyFindings.length > 0" class="findings-section">
              <h3>关键发现</h3>
              <ul class="findings-list">
                <li v-for="(finding, index) in result.aiAnalysis.keyFindings" :key="index">
                  {{ finding }}
                </li>
              </ul>
            </div>

            <el-divider v-if="result.aiAnalysis.recommendations && result.aiAnalysis.recommendations.length > 0" />

            <div v-if="result.aiAnalysis.recommendations && result.aiAnalysis.recommendations.length > 0" class="recommendations-section">
              <h3>建议行动</h3>
              <el-tag
                v-for="(rec, index) in result.aiAnalysis.recommendations"
                :key="index"
                type="success"
                class="recommendation-tag"
              >
                {{ rec }}
              </el-tag>
            </div>

            <!-- 趋势预测 -->
            <div v-if="result.aiAnalysis.trendPrediction" class="trend-prediction-section">
              <el-divider />
              <h3>趋势预测</h3>
              <p class="trend-text">{{ result.aiAnalysis.trendPrediction }}</p>
            </div>
          </el-card>

          <!-- 可视化图表 -->
          <el-card class="chart-card" shadow="hover" v-if="result.visualization">
            <template #header>
              <div class="card-header">
                <el-icon><DataLine /></el-icon>
                <span>数据可视化</span>
              </div>
            </template>
            
            <div ref="chartContainer" class="chart-container"></div>
          </el-card>
        </div>

        <!-- 加载状态 -->
        <el-card v-if="loading" class="loading-card" shadow="hover">
          <el-skeleton :rows="5" animated />
        </el-card>

        <!-- 错误提示 -->
        <el-alert
          v-if="error"
          :title="error"
          type="error"
          :closable="true"
          @close="error = null"
          show-icon
          style="margin-top: 20px"
        />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, ArrowDown, Search, Connection, DataLine, Link } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import request from '@/utils/request'
import * as echarts from 'echarts'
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

// 查询表单
const queryForm = ref({
  queryType: 'trend',
  keyword: '',
  analysisDimension: 'sales',
  timeRange: '30d',
  startDate: '',
  endDate: '',
  naturalLanguageQuery: ''
})

// 状态
const loading = ref(false)
const error = ref<string | null>(null)
const result = ref<any>(null)
const chartContainer = ref<HTMLElement | null>(null)
const showMetabaseTip = ref(true)
let chartInstance: echarts.ECharts | null = null

// 查询类型变化
const handleQueryTypeChange = () => {
  if (queryForm.value.queryType === 'custom') {
    queryForm.value.naturalLanguageQuery = queryForm.value.keyword
  } else {
    queryForm.value.naturalLanguageQuery = ''
  }
}

// 执行查询
const handleQuery = async () => {
  if (queryForm.value.queryType === 'custom' && !queryForm.value.keyword) {
    ElMessage.warning('请输入查询内容')
    return
  }

  loading.value = true
  error.value = null
  result.value = null

  try {
    ElMessage.closeAll()
    const payload: any = {
      queryType: queryForm.value.queryType,
      analysisDimension: queryForm.value.analysisDimension,
      timeRange: queryForm.value.timeRange
    }

    if (queryForm.value.queryType === 'custom') {
      payload.naturalLanguageQuery = queryForm.value.keyword
    } else if (queryForm.value.keyword) {
      // 如果是多个商品ID，转换为数组
      if (queryForm.value.keyword.includes(',')) {
        payload.productIds = queryForm.value.keyword.split(',').map((id: string) => id.trim())
      } else {
        payload.keyword = queryForm.value.keyword
      }
    }

    if (queryForm.value.timeRange === 'custom') {
      payload.startDate = queryForm.value.startDate
      payload.endDate = queryForm.value.endDate
    }

    const resp = await request.post('/translation/data-analysis/analyze', payload)
    result.value = resp.data

    // 渲染图表
    await nextTick()
    renderChart()

    ElMessage.closeAll()
    ElMessage.success('数据分析完成！')
  } catch (e: any) {
    error.value = e.message || '查询失败'
    result.value = null
    ElMessage.closeAll()
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
}

// 渲染图表
const renderChart = () => {
  if (!chartContainer.value || !result.value?.visualization) {
    return
  }

  // 销毁旧图表
  if (chartInstance) {
    chartInstance.dispose()
  }

  // 创建新图表
  chartInstance = echarts.init(chartContainer.value)

  const visualization = result.value.visualization
  let option: any = {}

  if (visualization.chartType === 'line' && visualization.timeSeries) {
    // 折线图
    option = {
      title: {
        text: '趋势分析',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: visualization.timeSeries.map((p: any) => p.date)
      },
      yAxis: {
        type: 'value',
        name: '销售额'
      },
      series: [{
        name: '销售额',
        data: visualization.timeSeries.map((p: any) => p.value),
        type: 'line',
        smooth: true,
        areaStyle: {}
      }]
    }
  } else if (visualization.chartType === 'bar' && visualization.categories) {
    // 柱状图
    option = {
      title: {
        text: '对比分析',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: visualization.categories.map((c: any) => c.name)
      },
      yAxis: {
        type: 'value'
      },
      series: [{
        data: visualization.categories.map((c: any) => c.value),
        type: 'bar'
      }]
    }
  } else {
    // 默认图表
    option = {
      title: {
        text: '数据概览',
        left: 'center'
      },
      tooltip: {},
      series: [{
        type: 'pie',
        data: []
      }]
    }
  }

  chartInstance.setOption(option)

  // 响应式调整
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
}

// 重置表单
const handleReset = () => {
  queryForm.value = {
    queryType: 'trend',
    keyword: '',
    analysisDimension: 'sales',
    timeRange: '30d',
    startDate: '',
    endDate: '',
    naturalLanguageQuery: ''
  }
  result.value = null
  error.value = null
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
}

// 格式化数字
const formatNumber = (num: number) => {
  if (num >= 1000000) {
    return (num / 1000000).toFixed(2) + 'M'
  } else if (num >= 1000) {
    return (num / 1000).toFixed(2) + 'K'
  }
  return num.toFixed(2)
}

// 打开 Metabase 配置指南
const openMetabaseGuide = () => {
  window.open('https://www.metabase.com/docs/latest/installation-and-operation/installation.html', '_blank')
}

// 导航方法
const goToDashboard = () => {
  router.push('/dashboard')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

// 清理
onBeforeUnmount(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
})
</script>

<style scoped>
.data-dashboard-container {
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

.search-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  font-size: 16px;
}

.results-section {
  margin-top: 20px;
}

.summary-row {
  margin-bottom: 20px;
}

.summary-card {
  text-align: center;
}

.summary-item {
  padding: 10px;
}

.summary-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.ai-analysis-card {
  margin-bottom: 20px;
}

.insights-section,
.findings-section,
.recommendations-section,
.trend-prediction-section {
  margin: 20px 0;
}

.insights-section h3,
.findings-section h3,
.recommendations-section h3,
.trend-prediction-section h3 {
  margin-bottom: 15px;
  color: #333;
  font-size: 16px;
}

.insights-text,
.trend-text {
  line-height: 1.8;
  color: #555;
  font-size: 15px;
}

.findings-list {
  list-style: none;
  padding: 0;
}

.findings-list li {
  padding: 8px 0;
  border-bottom: 1px solid #eee;
  color: #555;
}

.findings-list li:last-child {
  border-bottom: none;
}

.recommendation-tag {
  margin: 5px 10px 5px 0;
  padding: 8px 15px;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-container {
  width: 100%;
  height: 400px;
  min-height: 400px;
}

.loading-card {
  margin-top: 20px;
}
</style>
