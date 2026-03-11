<template>
  <div class="collections-page">
    <div class="card collections-card">
      <div class="page-header">
        <div>
          <h2>我的收藏</h2>
          <p>这里展示你真正收藏过的问题，可随时取消收藏。</p>
        </div>
      </div>

      <div v-loading="loading">
        <div v-if="pageInfo.list?.length" class="collection-list">
          <div v-for="item in pageInfo.list" :key="`${item.questionId}-${item.collectCreatetime}`" class="collection-row">
            <div class="collection-main" @click="goToQuestion(item.questionId)">
              <h3>{{ item.title }}</h3>
              <div class="collection-meta">
                <button class="author-link" @click.stop="goToUser(item.userId)">
                  {{ item.userNickName }}
                </button>
                <span>{{ formatTime(item.questionCreatetime) }}</span>
                <span class="status-tag" :class="statusClass(item.status)">{{ statusText(item.status) }}</span>
              </div>
              <div class="collect-time">收藏于 {{ formatTime(item.collectCreatetime) }}</div>
            </div>

            <el-button
              type="danger"
              plain
              :loading="removingId === item.questionId"
              @click="handleUncollect(item.questionId)"
            >
              取消收藏
            </el-button>
          </div>
        </div>

        <div v-else class="empty-state">
          <el-empty description="你还没有收藏任何问题" />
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
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCollections, uncollectQuestion } from '../../api/collection'
import { emitUserStatsChanged } from '../../utils/userEvents'

const router = useRouter()
const pageInfo = ref({})
const currentPage = ref(1)
const loading = ref(true)
const removingId = ref(null)

function statusText(status) {
  const map = { 0: '待解决', 1: '处理中', 2: '已解决' }
  return map[status] || '未知'
}

function statusClass(status) {
  const map = { 0: 'status-posted', 1: 'status-solving', 2: 'status-solved' }
  return map[status] || ''
}

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').slice(0, 16)
}

function goToQuestion(questionId) {
  router.push(`/question/detail/${questionId}`)
}

function goToUser(userId) {
  if (!userId) return
  router.push(`/user/${userId}`)
}

async function loadData(page = 1) {
  loading.value = true
  try {
    const res = await getCollections(page, 8)
    pageInfo.value = res.data || {}
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  currentPage.value = page
  loadData(page)
}

async function handleUncollect(questionId) {
  removingId.value = questionId
  try {
    await uncollectQuestion(questionId)
    ElMessage.success('已取消收藏')
    emitUserStatsChanged()
    await loadData(currentPage.value)
    if (!(pageInfo.value.list || []).length && currentPage.value > 1) {
      currentPage.value -= 1
      await loadData(currentPage.value)
    }
  } finally {
    removingId.value = null
  }
}

onMounted(() => loadData(1))
</script>

<style scoped>
.collections-page {
  max-width: 920px;
  margin: 0 auto;
}

.collections-card {
  padding: 28px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 26px;
  color: #34271e;
}

.page-header p {
  margin: 8px 0 0;
  color: #8c7a66;
}

.collection-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.collection-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px;
  border-radius: var(--radius-md);
  background: var(--color-bg-warm);
  border: 1px solid var(--color-border);
  transition: background var(--transition-fast), transform var(--transition-fast);
}

.collection-row:hover {
  background: var(--color-bg-warm-hover);
  transform: translateY(-1px);
}

.collection-main {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.collection-main h3 {
  margin: 0;
  color: #35281f;
}

.collection-meta {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  color: #8f7c69;
  font-size: 13px;
}

.author-link {
  border: none;
  padding: 0;
  background: transparent;
  cursor: pointer;
  color: #b66423;
}

.author-link:hover {
  color: #8c4c1e;
}

.collect-time {
  margin-top: 10px;
  color: #917b65;
  font-size: 13px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 640px) {
  .collection-row {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
