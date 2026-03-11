<template>
  <div class="profile-page">
    <div class="profile-main">
      <div class="card profile-card" v-loading="profileLoading">
        <template v-if="profile">
          <div class="profile-header">
            <el-avatar :size="92" :src="profileAvatar" icon="UserFilled" />
            <div class="profile-summary">
              <div class="summary-top">
                <div>
                  <h2>{{ profile.nickname }}</h2>
                  <div class="profile-role">{{ profile.type === 1 ? '老师' : '学生' }}</div>
                </div>
                <el-button
                  v-if="!isSelf"
                  :type="profile.followedByCurrentUser ? 'default' : 'primary'"
                  :plain="!!profile.followedByCurrentUser"
                  @click="toggleFollow"
                >
                  {{ profile.followedByCurrentUser ? '取消关注' : '关注 TA' }}
                </el-button>
                <el-button v-if="!isSelf" type="success" plain @click="startChat(profile)">
                  私信
                </el-button>
              </div>

              <p v-if="profile.selfIntroduction" class="profile-intro">{{ profile.selfIntroduction }}</p>
              <p v-else class="profile-intro empty-intro">这个用户还没有填写个人介绍。</p>
            </div>
          </div>

          <div class="profile-stats">
            <button class="stat-item" disabled>
              <div class="stat-value">{{ profile.questions ?? 0 }}</div>
              <div class="stat-label">提问数</div>
            </button>
            <button class="stat-item" disabled>
              <div class="stat-value">{{ profile.collections ?? 0 }}</div>
              <div class="stat-label">收藏数</div>
            </button>
            <button class="stat-item" :disabled="!isSelf" @click="goToFollows('following')">
              <div class="stat-value">{{ userInfo.followingCount || 0 }}</div>
              <div class="stat-label">关注了</div>
            </button>
            <button class="stat-item" :disabled="!isSelf" @click="router.push('/personal/follows?tab=followers')">
              <div class="stat-value">{{ userInfo.followerCount || 0 }}</div>
              <div class="stat-label">粉丝</div>
            </button>
          </div>
        </template>

        <el-empty v-else description="未找到该用户" />
      </div>

      <!-- Ta 的创作 -->
      <div class="user-content shadow-sm">
        <el-tabs v-model="activeTab" class="creation-tabs">
          <el-tab-pane label="Ta 的提问" name="questions">
            <template v-if="pageInfo.list?.length">
              <QuestionList 
                :questions="pageInfo.list" 
                :total="pageInfo.total" 
                :page-size="pageInfo.pageSize"
                :current-page="pageInfo.pageNum" 
                :total-pages="pageInfo.pages" 
                :loading="loading"
                @page-change="handlePageChange" 
              />
            </template>
            <el-empty v-else description="该用户暂无提问" />
          </el-tab-pane>
          
          <el-tab-pane label="Ta 的技术专栏" name="articles">
            <div class="article-tab-content" v-loading="articleLoading">
              <div 
                v-for="article in articles" 
                :key="article.id" 
                class="article-card"
                @click="router.push(`/article/detail/${article.id}`)"
              >
                <div class="article-info">
                  <h3>{{ article.title }}</h3>
                  <div class="article-meta">
                    <span>{{ formatTime(article.createtime) }}</span>
                    <span><el-icon><View /></el-icon> {{ article.viewCount || 0 }}</span>
                    <span><el-icon><Pointer /></el-icon> {{ article.likeCount || 0 }}</span>
                  </div>
                </div>
              </div>
              
              <el-empty v-if="articles.length === 0 && !articleLoading" description="该用户暂未发布技术专栏" />
              
              <div class="pagination-wrapper" v-if="articleTotal > 0">
                <el-pagination
                  background
                  layout="prev, pager, next"
                  :current-page="articlePage"
                  :page-size="10"
                  :total="articleTotal"
                  @current-change="handleArticlePageChange"
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <div class="profile-sidebar">
      <HotQuestions />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import QuestionList from '../../components/common/QuestionList.vue'
import HotQuestions from '../../components/common/HotQuestions.vue'
import { getUserInfoById } from '../../api/user.js'
import { getQuestionsByUserId } from '../../api/question.js'
import { followUser, unfollowUser, checkFollowStatus } from '@/api/follow.js'
import { getArticlesByUserId } from '../../api/article.js'
import { useAuthStore } from '../../stores/auth.js'
import { View, Pointer } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const userId = computed(() => Number(route.params.id))
const isSelf = computed(() => authStore.user?.id === userId.value)

const userInfoLoading = ref(true)
const userInfo = ref({})
const isFollowing = ref(false)

const activeTab = ref('questions')

// 问题状态
const loading = ref(true)
const pageInfo = ref({
  list: [],
  total: 0,
  pageSize: 10,
  pageNum: 1,
  pages: 1
})

// 文章专栏状态
const articles = ref([])
const articlePage = ref(1)
const articleTotal = ref(0)
const articleLoading = ref(false)

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : ''

// ============== 提问区 ==============
async function loadQuestions(page = 1) {
  loading.value = true
  try {
    const res = await getQuestionsByUserId(userId.value, page)
    if (res.code === '200') {
      pageInfo.value = res.data
    } else {
      pageInfo.value = { list: [], total: 0, pageSize: 10, pageNum: 1, pages: 1 }
    }
  } catch (error) {
    console.error('Failed to load questions:', error)
    pageInfo.value = { list: [], total: 0, pageSize: 10, pageNum: 1, pages: 1 }
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  loadQuestions(page)
}

// ============== 文章区 ==============
async function loadArticles(page = 1) {
  articleLoading.value = true
  try {
    const res = await getArticlesByUserId(userId.value, page)
    const data = res.data?.data || res.data || {}
    articles.value = data.records || []
    articleTotal.value = data.total || 0
    articlePage.value = page
  } catch (error) {
    console.error('Failed to load articles:', error)
    articles.value = []
    articleTotal.value = 0
  } finally {
    articleLoading.value = false
  }
}

function handleArticlePageChange(page) {
  loadArticles(page)
}

watch(activeTab, (newTab) => {
  if (newTab === 'articles' && articles.value.length === 0) {
    loadArticles()
  }
})

// ============== 初始化与关注 ==============
async function initUser() {
  userInfoLoading.value = true
  try {
    const res = await getUserInfoById(userId.value)
    if (res.code === '200') {
      userInfo.value = res.data
    } else {
      ElMessage.error(res.msg || '获取用户失败')
      router.replace('/')
    }
  } catch (error) {
    console.error('initUser failed:', error)
    ElMessage.error('加载用户资料失败')
  } finally {
    userInfoLoading.value = false
  }

  if (authStore.user && !isSelf.value) {
    try {
      const followRes = await checkFollowStatus(userId.value)
      if (followRes.code === '200') {
        isFollowing.value = followRes.data
      }
    } catch (e) { /* ignore */ }
  }
}

const toggleFollow = async () => {
  if (!authStore.user) {
    ElMessage.warning('请登录后再操作')
    router.push('/login')
    return
  }
  try {
    if (isFollowing.value) {
      await unfollowUser(userId.value)
      isFollowing.value = false
      userInfo.value.followerCount = Math.max(0, (userInfo.value.followerCount || 0) - 1)
      ElMessage.success('已取消关注')
    } else {
      await followUser(userId.value)
      isFollowing.value = true
      userInfo.value.followerCount = (userInfo.value.followerCount || 0) + 1
      ElMessage.success('关注成功')
    }
  } catch (e) {
    ElMessage.error(isFollowing.value ? '取消关注失败' : '关注失败')
  }
}

const goToPrivateMessage = () => {
  if (!authStore.user) {
    ElMessage.warning('请登录后再发私信')
    return router.push('/login')
  }
  router.push({
    path: '/messages',
    query: { targetUserId: userId.value, nickname: userInfo.value.nickname }
  })
}

watch(() => route.params.id, () => {
  initUser()
  loadQuestions(1)
  articles.value = [] // Clear articles when user changes
  articleTotal.value = 0
  articlePage.value = 1
  activeTab.value = 'questions' // Reset tab
})

onMounted(() => {
  initUser()
  loadQuestions(1)
})
</script>

<style scoped>
.profile-page {
  display: flex;
  gap: 24px;
}

.profile-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-sidebar {
  width: 300px;
  flex-shrink: 0;
}

.profile-card {
  min-height: 260px;
}

.profile-header {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.profile-summary {
  flex: 1;
}

.summary-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.profile-summary h2 {
  margin: 0;
  font-size: 28px;
  color: #30241b;
}

.profile-role {
  margin-top: 10px;
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(204, 149, 89, 0.12);
  color: #a45f24;
  font-size: 13px;
}

.profile-intro {
  margin: 16px 0 0;
  line-height: 1.8;
  color: #665548;
}

.empty-intro {
  color: #9a8b7c;
}

.profile-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-top: 24px;
}

.stat-item {
  border: none;
  padding: 18px 16px;
  border-radius: var(--radius-md);
  background: var(--color-bg-warm);
  text-align: left;
  cursor: pointer;
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.stat-item:not(:disabled):hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.stat-item:disabled {
  cursor: default;
  opacity: 0.9;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-primary-dark);
}

.stat-label {
  margin-top: 6px;
  color: var(--color-text-secondary);
}

h3 {
  margin: 0 0 16px;
}

@media (max-width: 768px) {
  .profile-page {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }

  .profile-header,
  .summary-top {
    flex-direction: column;
  }

  .profile-stats {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
