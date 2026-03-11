<template>
  <div class="dashboard-container">
    <div class="header">
      <h2>平台运营大屏概述</h2>
      <div class="actions">
        <el-button @click="fetchData" :loading="loading" circle>
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 顶层关键指标 -->
    <div class="metrics-row">
      <el-card shadow="hover" class="metric-card" v-loading="loading">
        <template #header><div class="card-title">平台总问题数</div></template>
        <div class="metric-value">{{ dashboardData?.totalQuestions || 0 }}</div>
      </el-card>

      <el-card shadow="hover" class="metric-card" v-loading="loading">
        <template #header><div class="card-title">平台总回答数</div></template>
        <div class="metric-value">{{ dashboardData?.totalAnswers || 0 }}</div>
      </el-card>

      <el-card shadow="hover" class="metric-card" v-loading="loading">
        <template #header><div class="card-title">平台总用户数</div></template>
        <div class="metric-value">{{ dashboardData?.totalUsers || 0 }}</div>
      </el-card>

      <el-card shadow="hover" class="metric-card metric-primary" v-loading="loading">
        <template #header><div class="card-title">今日新增问题</div></template>
        <div class="metric-value">{{ dashboardData?.todayNewQuestions || 0 }}</div>
      </el-card>
    </div>

    <!-- 中部图表 -->
    <div class="charts-row">
      <!-- 近7日发帖趋势折线图 -->
      <el-card shadow="hover" class="chart-card flex-2" v-loading="loading">
        <template #header><div class="card-title">近7日互动趋势</div></template>
        <div ref="trendChartRef" class="chart-container"></div>
      </el-card>

      <!-- 解决状态分布环形图 -->
      <el-card shadow="hover" class="chart-card flex-1" v-loading="loading">
        <template #header><div class="card-title">问题解决状态</div></template>
        <div ref="statusChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 底部图表 -->
    <div class="charts-row">
      <!-- 热门标签柱状图 -->
      <el-card shadow="hover" class="chart-card flex-1" v-loading="loading">
        <template #header><div class="card-title">热门领域分布 (Top 10)</div></template>
        <div ref="tagChartRef" class="chart-container" style="height: 350px;"></div>
      </el-card>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { getDashboardData } from '../../api/question'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts/core'
import { LineChart, PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, GridComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([LineChart, PieChart, BarChart, TitleComponent, TooltipComponent, GridComponent, LegendComponent, CanvasRenderer])

const loading = ref(true)
const dashboardData = ref(null)

const trendChartRef = ref(null)
const statusChartRef = ref(null)
const tagChartRef = ref(null)

let trendChart = null
let statusChart = null
let tagChart = null

const initCharts = () => {
  if (!trendChartRef.value) return
  
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  if (!statusChart) statusChart = echarts.init(statusChartRef.value)
  if (!tagChart) tagChart = echarts.init(tagChartRef.value)

  updateCharts()
}

const updateCharts = () => {
  if (!dashboardData.value) return
  const data = dashboardData.value

  // 1. 趋势折线图
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['新增提问', '新增回答'], top: 0, right: '4%' },
    grid: { top: '15%', left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: data.dateLabels || [] },
    yAxis: { type: 'value' },
    series: [
      {
        name: '新增提问',
        type: 'line',
        itemStyle: { color: '#c97b3a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(201, 123, 58, 0.3)' },
            { offset: 1, color: 'rgba(201, 123, 58, 0.05)' }
          ])
        },
        data: data.questionTrend || []
      },
      {
        name: '新增回答',
        type: 'line',
        itemStyle: { color: '#5470c6' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(84, 112, 198, 0.3)' },
            { offset: 1, color: 'rgba(84, 112, 198, 0.05)' }
          ])
        },
        data: data.answerTrend || []
      }
    ]
  })

  // 2. 状态环形图
  statusChart.setOption({
    tooltip: { trigger: 'item' },
    legend: {
      top: '5%',
      left: 'center',
      formatter: function (name) {
        let value = 0;
        if (name === '待解决') value = data.postedCount || 0;
        else if (name === '解决中') value = data.solvingCount || 0;
        else if (name === '已解决') value = data.solvedCount || 0;
        return `${name} ${value}`;
      }
    },
    series: [
      {
        name: '解决状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: 20, fontWeight: 'bold' }
        },
        labelLine: { show: false },
        data: [
          { value: data.postedCount || 0, name: '待解决', itemStyle: { color: '#909399' } },
          { value: data.solvingCount || 0, name: '解决中', itemStyle: { color: '#e6a23c' } },
          { value: data.solvedCount || 0, name: '已解决', itemStyle: { color: '#67c23a' } }
        ]
      }
    ]
  })

  // 3. 标签分布柱状图
  const tagNames = (data.tagDistribution || []).map(t => t.tag_name)
  const tagCounts = (data.tagDistribution || []).map(t => t.cnt)
  
  tagChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: tagNames, axisLabel: { interval: 0, rotate: 30 } },
    yAxis: { type: 'value' },
    series: [
      {
        name: '关联问题数',
        type: 'bar',
        barWidth: '50%',
        itemStyle: { color: '#88a876', borderRadius: [4, 4, 0, 0] },
        data: tagCounts
      }
    ]
  })
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDashboardData()
    dashboardData.value = res.data
    nextTick(() => {
      initCharts()
    })
  } catch (err) {
    ElMessage.error('无法获取平台大屏数据')
    console.error(err)
  } finally {
    loading.value = false
  }
}

const handleResize = () => {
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
.dashboard-container {
  padding: 24px;
  background-color: var(--color-bg-base, #fff9f3);
  min-height: calc(100vh - 60px);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header h2 {
  margin: 0;
  font-size: 24px;
  color: var(--color-text, #333);
}

.metrics-row {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
}

.metric-card {
  flex: 1;
  border-radius: var(--radius-lg, 12px);
  border: none;
}

.metric-primary {
  background: linear-gradient(135deg, var(--color-primary, #c97b3a) 0%, var(--color-primary-dark, #b06a2f) 100%);
}

.metric-primary .card-title,
.metric-primary .metric-value {
  color: #fff;
}

.card-title {
  font-size: 14px;
  color: var(--color-text-muted, #999);
}

.metric-value {
  font-size: 36px;
  font-weight: 600;
  line-height: 1.2;
  color: var(--color-text, #333);
  margin-top: 10px;
}

.charts-row {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  border-radius: var(--radius-lg, 12px);
  border: none;
}

.flex-1 { flex: 1; }
.flex-2 { flex: 2; }

.chart-container {
  height: 300px;
  width: 100%;
}

@media (max-width: 900px) {
  .metrics-row, .charts-row {
    flex-direction: column;
  }
}
</style>
