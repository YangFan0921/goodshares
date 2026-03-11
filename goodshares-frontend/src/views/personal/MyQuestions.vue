<template>
  <div class="my-questions">
    <div class="card">
      <div class="page-header">
        <div>
          <h2>我的创作</h2>
          <p>管理您的提问、回答与技术专栏文章。</p>
        </div>
      </div>
      
      <el-tabs v-model="activeTab" class="creation-tabs">
        <el-tab-pane label="提问" name="questions">
          <QuestionList 
            :questions="pageInfo.list || []" 
            :total="pageInfo.total || 0" 
            :page-size="8"
            :current-page="currentPage" 
            :total-pages="pageInfo.pages || 0" 
            :loading="loading"
            @page-change="handlePageChange" 
          />
        </el-tab-pane>
        
        <el-tab-pane label="技术专栏" name="articles">
          <div class="article-tab-content" v-loading="articleLoading">
            <div 
              v-for="article in articles" 
              :key="article.id" 
              class="my-article-card"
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
              <div class="article-actions">
                <el-button 
                  type="danger" 
                  size="small" 
                  plain 
                  @click.stop="confirmDeleteArticle(article.id)"
                >删除</el-button>
              </div>
            </div>
            
            <el-empty v-if="articles.length === 0 && !articleLoading" description="您还没有发布过专栏文章" />
            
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
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import QuestionList from '../../components/common/QuestionList.vue'
import { getMyQuestions } from '../../api/question.js'
import { getArticlesByUserId, deleteArticle } from '../../api/article.js'
import { useAuthStore } from '../../stores/auth.js'

const router = useRouter()
const authStore = useAuthStore()

// Tab 状态
const activeTab = ref('questions')

// 问题数据
const pageInfo = ref({})
const currentPage = ref(1)
const loading = ref(true)

// 文章数据
const articles = ref([])
const articlePage = ref(1)
const articleTotal = ref(0)
const articleLoading = ref(false)

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : ''

// ===== 提问逻辑 =====
async function loadData(page) {
  loading.value = true
  try {
    const res = await getMyQuestions(page)
    pageInfo.value = res.data || {}
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

function handlePageChange(page) {
  currentPage.value = page
  loadData(page)
}

// ===== 文章逻辑 =====
async function loadArticles(page = 1) {
  if (!authStore.user?.id) return
  articleLoading.value = true
  try {
    const res = await getArticlesByUserId(authStore.user.id, page)
    const data = res.data?.data || res.data || {}
    articles.value = data.records || []
    articleTotal.value = data.total || 0
    articlePage.value = page
  } catch (e) {
    ElMessage.error('加载文章失败')
  } finally {
    articleLoading.value = false
  }
}

function handleArticlePageChange(page) {
  articlePage.value = page
  loadArticles(page)
}

const confirmDeleteArticle = (id) => {
  ElMessageBox.confirm('确定要删除这篇专栏文章吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteArticle(id)
      if (res.data && res.data.code === '200') {
        ElMessage.success('删除成功')
        loadArticles(articlePage.value)
      } else {
        ElMessage.error((res.data && res.data.msg) || '删除失败')
      }
    } catch (e) {
      ElMessage.error('删除请求失败')
    }
  }).catch(() => {})
}

watch(activeTab, (newTab) => {
  if (newTab === 'articles' && articles.value.length === 0) {
    loadArticles()
  }
})

onMounted(() => {
  loadData(1)
  // 若想初始同时加载文章也行，但改为 Tab 点击时懒加载性能更好
})
</script>

<style scoped>
.my-questions {
  max-width: 900px;
  margin: 0 auto;
}

.creation-tabs {
  margin-top: 20px;
}

.article-tab-content {
  min-height: 200px;
}

.my-article-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #fdfdfd;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.my-article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  border-color: #dcdfe6;
}

.article-info h3 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #303133;
}

.article-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.article-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}
</style>
