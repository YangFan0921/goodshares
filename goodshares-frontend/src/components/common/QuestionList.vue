<template>
  <div>
    <div v-if="loading" class="loading-state">
      <el-skeleton v-for="i in 3" :key="i" :rows="3" animated style="margin-bottom: 16px;" />
    </div>
    <div v-else>
      <div
        v-for="item in questions"
        :key="item.id"
        class="card question-item"
        @click="goToQuestion(item.id)"
      >
        <div class="item-body">
          <div class="item-content">
            <h3 class="item-title">{{ item.title }}</h3>
            <p class="item-preview">{{ stripHtml(item.content) || '\u00A0' }}</p>

            <div class="item-meta">
              <button
                v-if="item.userId"
                type="button"
                class="meta-button"
                @click.stop="goToUser(item.userId)"
              >
                {{ item.userNickName }}
              </button>
              <span v-else>{{ item.userNickName }}</span>
              <span class="meta-divider">&middot;</span>
              <span>{{ formatTime(item.createtime) }}</span>
            </div>

            <div class="item-footer">
              <div v-if="getTagList(item.tagNames).length" class="item-tags">
                <el-tag
                  v-for="tag in getTagList(item.tagNames)"
                  :key="`${item.id}-${tag}`"
                  size="small"
                  effect="plain"
                  round
                  class="tag-chip"
                  @click.stop="goToTag(tag)"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="item-right">
            <img
              v-if="getFirstImage(item.content)"
              :src="getFirstImage(item.content)"
              :alt="item.title"
              class="item-thumb"
              @error="handleThumbError"
            />
            <div class="item-indicators">
              <button
                type="button"
                class="status-button"
                @click.stop="goToStatus(item.status)"
              >
                <span class="status-tag" :class="statusClass(item.status)">{{ statusText(item.status) }}</span>
              </button>
              <div class="item-views">
                <el-icon><View /></el-icon>
                <span>{{ item.pageViews || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="questions.length === 0" class="empty-state">
        <el-empty description="暂无问题" />
      </div>

      <div v-if="totalPages > 1" class="pagination-wrap">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="$emit('page-change', $event)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { View } from '@element-plus/icons-vue'

defineProps({
  questions: { type: Array, default: () => [] },
  total: { type: Number, default: 0 },
  pageSize: { type: Number, default: 8 },
  currentPage: { type: Number, default: 1 },
  totalPages: { type: Number, default: 0 },
  loading: { type: Boolean, default: false }
})

defineEmits(['page-change'])

const router = useRouter()

function goToQuestion(id) {
  router.push(`/question/detail/${id}`)
}

function goToUser(userId) {
  router.push(`/user/${userId}`)
}

function goToTag(tagName) {
  router.push(`/tag/${encodeURIComponent(tagName)}`)
}

function goToStatus(status) {
  router.push(`/status/${status}`)
}

function statusText(status) {
  const map = { 0: '待解决', 1: '解决中', 2: '已解决' }
  return map[status] || '未知'
}

function statusClass(status) {
  const map = { 0: 'status-posted', 1: 'status-solving', 2: 'status-solved' }
  return map[status] || ''
}

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

function getFirstImage(html) {
  if (!html) return null
  const match = html.match(/<img[^>]+src=["']([^"']+)["']/)
  return match ? match[1] : null
}

function stripHtml(html) {
  if (!html) return ''
  return html.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()
}

function getTagList(tagNames) {
  if (!tagNames) return []
  return tagNames
    .split(',')
    .map(tag => tag.trim())
    .filter(Boolean)
}

function handleThumbError(event) {
  event.target.style.display = 'none'
}
</script>

<style scoped>
.question-item {
  cursor: pointer;
  padding: 20px 24px;
  transition: box-shadow var(--transition-base), transform var(--transition-base);
}

.question-item:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

.item-body {
  display: flex;
  gap: 20px;
}

.item-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.item-row-1 {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.item-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--color-text);
  margin: 0;
  min-width: 0;
  flex: 1;
  line-height: 1.4;
}

.item-preview {
  margin: 0;
  font-size: 13px;
  color: var(--color-text-muted);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: calc(13px * 1.5 * 2);
}

.item-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  color: var(--color-text-muted);
  font-size: 13px;
  align-items: center;
}

.meta-divider {
  color: var(--color-border);
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.item-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  flex: 1;
  min-width: 0;
}

.item-right {
  display: flex;
  align-items: stretch;
  gap: 14px;
  flex-shrink: 0;
}

.item-indicators {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
  flex-shrink: 0;
}

.item-views {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--color-text-muted);
  font-size: 13px;
  flex-shrink: 0;
}

.meta-button,
.status-button {
  border: none;
  background: transparent;
  padding: 0;
  font: inherit;
}

.meta-button {
  color: var(--color-text-link);
  cursor: pointer;
}

.meta-button:hover {
  color: var(--color-primary-dark);
}

.status-button {
  cursor: pointer;
  flex-shrink: 0;
}

.tag-chip {
  cursor: pointer;
}

:deep(.tag-chip.el-tag) {
  padding: 0 8px;
  font-size: 12px;
  line-height: 20px;
}

.item-thumb {
  width: 120px;
  height: 90px;
  object-fit: cover;
  border-radius: var(--radius-md);
  flex-shrink: 0;
  align-self: center;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

@media (max-width: 640px) {
  .item-body {
    flex-direction: column;
  }

  .item-right {
    flex-direction: row-reverse;
    justify-content: space-between;
  }

  .item-thumb {
    width: 80px;
    height: 60px;
  }
}
</style>
