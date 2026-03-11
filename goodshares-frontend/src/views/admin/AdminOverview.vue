<template>
  <div class="admin-page">
    <AdminPageNav />

    <div class="page-header">
      <div>
        <h2>后台总览</h2>
        <p>查看平台运营数据、隐藏内容和风险内容概览。</p>
      </div>
      <el-button :loading="loading" @click="fetchData">刷新</el-button>
    </div>

    <div class="metrics-grid">
      <div v-for="item in summaryCards" :key="item.label" class="metric-card card">
        <div class="metric-label">{{ item.label }}</div>
        <div class="metric-value">{{ item.value }}</div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card chart-card">
        <div class="card-title">近 7 日互动趋势</div>
        <div ref="trendChartRef" class="chart"></div>
      </div>
      <div class="card chart-card">
        <div class="card-title">问题状态分布</div>
        <div ref="statusChartRef" class="chart"></div>
      </div>
      <div class="card chart-card full-width">
        <div class="card-title">热门标签 Top 10</div>
        <div ref="tagChartRef" class="chart"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts/core'
import { LineChart, PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, GridComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { ElMessage } from 'element-plus'
import AdminPageNav from '../../components/admin/AdminPageNav.vue'
import { getAdminOverview } from '../../api/admin'

echarts.use([LineChart, PieChart, BarChart, TitleComponent, TooltipComponent, GridComponent, LegendComponent, CanvasRenderer])

const loading = ref(false)
const overview = ref(createEmptyOverview())
const trendChartRef = ref(null)
const statusChartRef = ref(null)
const tagChartRef = ref(null)

let trendChart = null
let statusChart = null
let tagChart = null

const summaryCards = computed(() => [
  { label: '可见问题', value: overview.value.totalQuestions || 0 },
  { label: '可见回答', value: overview.value.totalAnswers || 0 },
  { label: '用户总数', value: overview.value.totalUsers || 0 },
  { label: '今日新增问题', value: overview.value.todayNewQuestions || 0 },
  { label: '待审举报', value: overview.value.pendingReports || 0 },
  { label: '锁定用户', value: overview.value.lockedUsers || 0 },
  { label: '禁用用户', value: overview.value.disabledUsers || 0 },
  { label: '隐藏内容', value: hiddenContentCount.value }
])

const hiddenContentCount = computed(() =>
  (overview.value.hiddenQuestions || 0) +
  (overview.value.hiddenArticles || 0) +
  (overview.value.hiddenAnswers || 0) +
  (overview.value.hiddenComments || 0) +
  (overview.value.hiddenArticleComments || 0)
)

function createEmptyOverview() {
  return {
    totalQuestions: 0,
    totalAnswers: 0,
    totalUsers: 0,
    todayNewQuestions: 0,
    pendingReports: 0,
    lockedUsers: 0,
    disabledUsers: 0,
    hiddenQuestions: 0,
    hiddenArticles: 0,
    hiddenAnswers: 0,
    hiddenComments: 0,
    hiddenArticleComments: 0,
    dateLabels: [],
    questionTrend: [],
    answerTrend: [],
    tagDistribution: [],
    statusDistribution: []
  }
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getAdminOverview()
    overview.value = res.data?.data || createEmptyOverview()
    await nextTick()
    initCharts()
    updateCharts()
  } catch (error) {
    ElMessage.error('加载后台总览失败')
  } finally {
    loading.value = false
  }
}

function initCharts() {
  if (trendChartRef.value && !trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  if (statusChartRef.value && !statusChart) {
    statusChart = echarts.init(statusChartRef.value)
  }
  if (tagChartRef.value && !tagChart) {
    tagChart = echarts.init(tagChartRef.value)
  }
}

function updateCharts() {
  if (!trendChart || !statusChart || !tagChart) return

  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['新增问题', '新增回答'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: overview.value.dateLabels || [] },
    yAxis: { type: 'value' },
    series: [
      {
        name: '新增问题',
        type: 'line',
        smooth: true,
        data: overview.value.questionTrend || [],
        itemStyle: { color: '#c97b3a' }
      },
      {
        name: '新增回答',
        type: 'line',
        smooth: true,
        data: overview.value.answerTrend || [],
        itemStyle: { color: '#5470c6' }
      }
    ]
  })

  const statusItems = Array.isArray(overview.value.statusDistribution) ? overview.value.statusDistribution : []
  const statusMap = { 0: '待解决', 1: '处理中', 2: '已解决' }
  statusChart.setOption({
    tooltip: { trigger: 'item' },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        data: statusItems.map(item => ({
          name: statusMap[item.status] || `状态 ${item.status}`,
          value: item.cnt
        }))
      }
    ]
  })

  const tags = Array.isArray(overview.value.tagDistribution) ? overview.value.tagDistribution : []
  tagChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: tags.map(item => item.tag_name),
      axisLabel: { rotate: 25 }
    },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        barWidth: '50%',
        data: tags.map(item => item.cnt),
        itemStyle: { color: '#88a876', borderRadius: [4, 4, 0, 0] }
      }
    ]
  })
}

function handleResize() {
  trendChart?.resize()
  statusChart?.resize()
  tagChart?.resize()
}

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  statusChart?.dispose()
  tagChart?.dispose()
})
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 28px;
  color: #2f241b;
}

.page-header p {
  margin: 8px 0 0;
  color: #8b7e71;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.metric-card {
  padding: 20px;
}

.metric-label {
  color: #8b7e71;
  font-size: 14px;
}

.metric-value {
  margin-top: 10px;
  font-size: 34px;
  font-weight: 700;
  color: #2f241b;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.chart-card {
  padding: 20px;
}

.full-width {
  grid-column: 1 / -1;
}

.card-title {
  font-weight: 700;
  color: #2f241b;
  margin-bottom: 14px;
}

.chart {
  height: 320px;
}

@media (max-width: 960px) {
  .metrics-grid,
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
