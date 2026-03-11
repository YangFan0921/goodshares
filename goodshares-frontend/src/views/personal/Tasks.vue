<template>
  <div class="tasks-page">
    <div class="card">
      <div class="page-header">
        <div>
          <h2>我的任务</h2>
          <p>查看分配给你的待回答、未解决和已解决的问题。</p>
        </div>
      </div>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="未回答" name="noAnswer" />
        <el-tab-pane label="未解决" name="unSolve" />
        <el-tab-pane label="已解决" name="solved" />
      </el-tabs>
      <div v-loading="loading">
        <div
          v-for="item in pageInfo.list || []"
          :key="item.id"
          class="task-row"
          @click="$router.push(`/question/detail/${item.questionId || item.id}`)"
        >
          <div class="task-top">
            <div class="task-title">{{ item.questionTitle || item.title || '相关问题' }}</div>
            <span class="status-tag" :class="statusClass(item.status)">{{ statusText(item.status) }}</span>
          </div>

          <div v-if="item.createdate" class="task-preview">{{ item.createdate }}</div>

          <div class="task-meta">
            <span>提问人：{{ item.nickname || '未知' }}</span>
            <span>{{ formatTime(item.createtime) }}</span>
            <span class="task-views">
              <el-icon><View /></el-icon>
              {{ item.pageView || 0 }}
            </span>
          </div>

          <div v-if="getTagList(item.tagNames).length" class="task-tags">
            <el-tag
              v-for="tag in getTagList(item.tagNames)"
              :key="`${item.questionId || item.id}-${tag}`"
              size="small"
              effect="plain"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <div v-if="(pageInfo.list || []).length === 0" class="empty-state">
          <el-empty description="暂无任务" />
        </div>

        <div v-if="(pageInfo.pages || 0) > 1" class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="pageInfo.total || 0"
            :page-size="8"
            :current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNoAnswerTasks, getUnSolveTasks, getSolvedTasks } from '../../api/notice'

const activeTab = ref('noAnswer')
const pageInfo = ref({})
const currentPage = ref(1)
const loading = ref(true)

const apiMap = {
  noAnswer: getNoAnswerTasks,
  unSolve: getUnSolveTasks,
  solved: getSolvedTasks
}

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

function statusText(status) {
  const map = { 0: '待解决', 1: '解决中', 2: '已解决' }
  return map[status] || '未知'
}

function statusClass(status) {
  const map = { 0: 'status-posted', 1: 'status-solving', 2: 'status-solved' }
  return map[status] || ''
}

function getTagList(tagNames) {
  if (!tagNames) return []
  return tagNames
    .split(',')
    .map(tag => tag.trim())
    .filter(Boolean)
}

async function loadData(page) {
  loading.value = true
  try {
    const apiFn = apiMap[activeTab.value]
    const res = await apiFn(page)
    pageInfo.value = res.data || {}
  } catch (e) {
    pageInfo.value = {}
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  currentPage.value = 1
  loadData(1)
}

function handlePageChange(page) {
  currentPage.value = page
  loadData(page)
}

onMounted(() => loadData(1))
</script>

<style scoped>
.tasks-page {
  max-width: 900px;
  margin: 0 auto;
}

h2 {
  margin: 0;
}

.task-row {
  padding: 16px;
  border-radius: var(--radius-md);
  background: var(--color-bg-warm);
  margin-bottom: 12px;
  cursor: pointer;
  transition: background var(--transition-fast), transform var(--transition-fast), box-shadow var(--transition-fast);
  border: 1px solid var(--color-border);
}

.task-row:last-child {
  margin-bottom: 0;
}

.task-row:hover {
  background: var(--color-bg-warm-hover);
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.task-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.task-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.task-preview {
  margin-top: 8px;
  color: #888;
  font-size: 13px;
}

.task-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 16px;
  margin-top: 10px;
  color: #999;
  font-size: 13px;
}

.task-views {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.task-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 768px) {
  .task-top {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
