<template>
  <div class="article-detail-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/articles' }">技术专栏</el-breadcrumb-item>
      <el-breadcrumb-item>文章详情</el-breadcrumb-item>
    </el-breadcrumb>

    <div v-loading="loading" class="article-main-card">
      <template v-if="article">
        <div v-if="article.coverImage" class="article-hero">
          <img :src="article.coverImage" class="hero-img" alt="cover" />
        </div>

        <div class="article-content-wrapper">
          <h1 class="article-title">{{ article.title }}</h1>

          <div class="article-meta">
            <div class="author-area" @click="goToUser(article.userId)">
              <el-avatar :size="36" :src="article.userAvatarUrl || ''" icon="UserFilled" />
              <div class="author-info">
                <span class="nickname">{{ article.userNickName }}</span>
                <span class="publish-time">{{ formatTime(article.createtime) }}</span>
              </div>
            </div>

            <div class="stats-area">
              <span><el-icon><View /></el-icon> {{ article.viewCount || 0 }} 阅读</span>
            </div>
          </div>

          <div class="article-html-body" v-html="article.content"></div>

          <div class="article-actions">
            <button
              class="action-btn like-btn"
              :class="{ active: article.likedByCurrentUser }"
              @click="handleLike"
            >
              <el-icon><Pointer /></el-icon>
              <span>{{ article.likeCount || 0 }} 点赞</span>
            </button>
            <button class="action-btn collect-btn" :class="{ active: article.collectedByCurrentUser }">
              <el-icon><Star /></el-icon>
              <span>收藏</span>
            </button>
            <button v-if="canReportUser(article.userId)" class="action-btn report-btn" @click="openReportDialog('ARTICLE', article.id, article.title)">
              <el-icon><Warning /></el-icon>
              <span>举报</span>
            </button>
          </div>
        </div>
      </template>

      <div v-else-if="!loading" class="empty-state">
        <el-empty description="文章不存在或暂不可见" />
        <el-button type="primary" @click="router.push('/articles')">返回专栏列表</el-button>
      </div>
    </div>

    <div v-if="article" class="article-comments-card">
      <h3 class="comment-title">全部评论（{{ comments.length }}）</h3>

      <div class="comment-input-area">
        <el-avatar :size="32" :src="authStore.user?.avatarUrl || ''" icon="UserFilled" />
        <div class="input-wrapper">
          <el-input
            v-model="newComment"
            type="textarea"
            :rows="3"
            placeholder="写下你的评论"
            resize="none"
          />
          <div class="input-actions">
            <el-button type="primary" :disabled="!newComment.trim()" @click="submitComment">发布</el-button>
          </div>
        </div>
      </div>

      <div class="comments-list" v-loading="commentsLoading">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-avatar" @click="goToUser(comment.userId)">
            <el-avatar :size="32" :src="comment.userAvatarUrl || ''" icon="UserFilled" />
          </div>
          <div class="comment-body">
            <div class="comment-header">
              <span class="comment-nickname">{{ comment.userNickName }}</span>
              <span class="comment-time">{{ formatTime(comment.createtime) }}</span>
              <el-button
                v-if="canReportUser(comment.userId)"
                link
                type="danger"
                size="small"
                @click="openReportDialog('ARTICLE_COMMENT', comment.id, '文章评论')"
              >
                举报
              </el-button>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
          </div>
        </div>
      </div>
    </div>

    <ReportDialog
      v-model="reportDialogVisible"
      :target-type="reportTargetType"
      :target-id="reportTargetId"
      :target-label="reportTargetLabel"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Pointer, Star, View, Warning } from '@element-plus/icons-vue'
import { addArticleComment, getArticleComments, getArticleDetail } from '@/api/article.js'
import ReportDialog from '@/components/common/ReportDialog.vue'
import { useAuthStore } from '@/stores/auth.js'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const articleId = route.params.id
const loading = ref(true)
const commentsLoading = ref(false)
const article = ref(null)
const comments = ref([])
const newComment = ref('')

const reportDialogVisible = ref(false)
const reportTargetType = ref('')
const reportTargetId = ref(null)
const reportTargetLabel = ref('')

const isLoggedIn = computed(() => !!authStore.user?.id)

function formatTime(time) {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : ''
}

function goToUser(uid) {
  if (uid) router.push(`/user/${uid}`)
}

function canReportUser(userId) {
  return isLoggedIn.value && userId && userId !== authStore.user?.id
}

function openReportDialog(targetType, targetId, targetLabel) {
  reportTargetType.value = targetType
  reportTargetId.value = targetId
  reportTargetLabel.value = targetLabel
  reportDialogVisible.value = true
}

async function loadData() {
  loading.value = true
  try {
    const res = await getArticleDetail(articleId)
    article.value = res.data?.data || res.data
  } catch (error) {
    console.error('Failed to load article detail', error)
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  commentsLoading.value = true
  try {
    const res = await getArticleComments(articleId)
    comments.value = res.data?.data || res.data || []
  } catch (error) {
    console.error('Failed to load comments', error)
  } finally {
    commentsLoading.value = false
  }
}

async function submitComment() {
  if (!newComment.value.trim()) return
  try {
    const res = await addArticleComment(articleId, newComment.value)
    if (res.data && res.data.code === '200') {
      ElMessage.success('评论发布成功')
      newComment.value = ''
      loadComments()
    } else {
      ElMessage.error(res.data?.msg || '评论发布失败')
    }
  } catch (error) {
    ElMessage.error('网络请求失败')
  }
}

function handleLike() {
  ElMessage.info('文章点赞功能开发中')
}

onMounted(() => {
  if (articleId) {
    loadData()
    loadComments()
  }
})
</script>

<style scoped>
.article-detail-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 0 60px 0;
}

.breadcrumb {
  margin-bottom: 20px;
}

.article-main-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  margin-bottom: 24px;
}

.article-hero {
  width: 100%;
  max-height: 450px;
  overflow: hidden;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-img {
  width: 100%;
  object-fit: contain;
}

.article-content-wrapper {
  padding: 32px 40px;
}

.article-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.4;
  margin: 0 0 20px 0;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.author-area {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-info .nickname {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.author-info .publish-time {
  font-size: 13px;
  color: #999;
  margin-top: 2px;
}

.stats-area {
  color: #8590a6;
  font-size: 14px;
}

.article-html-body {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  word-break: break-word;
}

.article-html-body :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 16px 0;
}

.article-html-body :deep(h1),
.article-html-body :deep(h2) {
  margin-top: 1.5em;
  margin-bottom: 0.8em;
  font-weight: 600;
}

.article-html-body :deep(pre) {
  background-color: #f6f8fa;
  border-radius: 6px;
  padding: 16px;
  overflow: auto;
}

.article-actions {
  margin-top: 60px;
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 24px;
  height: 40px;
  border-radius: 20px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  border: none;
  transition: all 0.2s;
}

.like-btn {
  background: rgba(0, 102, 255, 0.1);
  color: #0066ff;
}

.like-btn:hover {
  background: rgba(0, 102, 255, 0.15);
}

.like-btn.active {
  background: #0066ff;
  color: #fff;
}

.collect-btn {
  background: #f6f6f6;
  color: #666;
}

.collect-btn:hover {
  background: #ebebeb;
}

.report-btn {
  background: rgba(217, 83, 79, 0.12);
  color: #b42318;
}

.report-btn:hover {
  background: rgba(217, 83, 79, 0.18);
}

.empty-state {
  padding: 100px 0;
  text-align: center;
}

.article-comments-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px 40px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
}

.comment-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 24px 0;
}

.comment-input-area {
  display: flex;
  gap: 16px;
  margin-bottom: 40px;
}

.input-wrapper {
  flex: 1;
  background: #f8f9fa;
  border-radius: 8px;
  padding: 12px;
  border: 1px solid transparent;
  transition: background 0.2s, border 0.2s;
}

.input-wrapper:focus-within {
  background: #fff;
  border-color: var(--el-color-primary);
}

.input-wrapper :deep(.el-textarea__inner) {
  background: transparent;
  border: none;
  box-shadow: none;
  padding: 0;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.comment-item {
  display: flex;
  gap: 16px;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  cursor: pointer;
}

.comment-body {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-nickname {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.comment-time {
  font-size: 13px;
  color: #999;
}

.comment-content {
  font-size: 15px;
  line-height: 1.6;
  color: #1a1a1a;
  white-space: pre-wrap;
}
</style>
