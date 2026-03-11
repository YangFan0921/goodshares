<template>
  <div class="notice-page">
    <div class="card notice-card">
      <div class="page-header">
        <div>
          <h2>全部消息</h2>
          <p>查看所有与提问、回答、评论、点赞相关的动态。</p>
        </div>
      </div>

      <div v-loading="loading">
        <div v-if="pageInfo.list?.length" class="notice-list">
          <div
            v-for="item in pageInfo.list"
            :key="item.id"
            class="notice-row"
            :class="{ unread: !item.isRead }"
          >
            <div class="notice-main">
              <div class="notice-line">
                <button class="inline-link actor" @click="goToUser(item.actorUser?.id)">
                  {{ item.actorUser?.nickname || '某人' }}
                </button>
                <strong>{{ item.actionText }}</strong>
                <button
                  v-if="item.comment"
                  class="inline-link"
                  @click="openNotice(item)"
                >
                  {{ item.comment.text || '相关评论' }}
                </button>
                <button
                  v-else-if="item.answer"
                  class="inline-link"
                  @click="openNotice(item)"
                >
                  {{ item.answer.text || '相关回答' }}
                </button>
                <button
                  v-else-if="item.question"
                  class="inline-link"
                  @click="openNotice(item)"
                >
                  {{ item.question.text || '相关问题' }}
                </button>
              </div>
              <div class="notice-meta">
                <span class="read-flag" :class="{ unread: !item.isRead }">
                  {{ item.isRead ? '已读' : '未读' }}
                </span>
                <span class="text-muted">{{ formatTime(item.createtime) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="empty-state">
          <el-empty description="暂无消息" />
        </div>

        <div v-if="(pageInfo.pages || 0) > 1" class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="pageInfo.total || 0"
            :page-size="10"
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
import { getAllNotices, markNoticeRead } from '../../api/notice'
import { buildNoticeRoute } from '../../utils/notice'
import { useNoticeStore } from '../../stores/notice'

const router = useRouter()
const noticeStore = useNoticeStore()
const pageInfo = ref({})
const currentPage = ref(1)
const loading = ref(true)

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

async function loadData(page = 1) {
  loading.value = true
  try {
    const res = await getAllNotices(page, 10)
    pageInfo.value = res.data || {}
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  currentPage.value = page
  loadData(page)
}

function goToUser(userId) {
  if (!userId) return
  router.push(`/user/${userId}`)
}

async function openNotice(item) {
  const route = buildNoticeRoute(item)
  if (!route) return
  if (item.id && !item.isRead) {
    try {
      await markNoticeRead(item.id)
      item.isRead = true
      noticeStore.applyNoticeRead(item.id)
    } catch (error) {
      // Ignore mark-read failure and continue navigation.
    }
  }
  router.push(route)
}

onMounted(() => loadData(1))
</script>

<style scoped>
.notice-page {
  max-width: 920px;
  margin: 0 auto;
}

.notice-card {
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

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-row {
  padding: 18px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, rgba(255, 249, 241, 0.92), rgba(250, 242, 233, 0.96));
  border: 1px solid var(--color-border);
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.notice-row:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.notice-row.unread {
  border-color: rgba(202, 128, 64, 0.3);
  box-shadow: 0 12px 24px rgba(195, 141, 84, 0.08);
}

.notice-line {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: baseline;
  line-height: 1.7;
  color: #413327;
}

.notice-meta {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.inline-link {
  border: none;
  background: transparent;
  padding: 0;
  color: #b66423;
  cursor: pointer;
}

.inline-link:hover {
  color: #8c4c1e;
}

.actor {
  font-weight: 700;
}

.read-flag {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(142, 116, 91, 0.1);
  color: #7d6550;
  font-size: 12px;
}

.read-flag.unread {
  background: rgba(202, 128, 64, 0.14);
  color: #b66423;
}

.text-muted {
  color: #9a8a79;
  font-size: 13px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
