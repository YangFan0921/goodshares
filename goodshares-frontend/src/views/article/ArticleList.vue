<template>
  <div class="article-list-container">
    <div class="header-section">
      <h2 class="title">技术专栏</h2>
      <el-button type="primary" size="large" @click="router.push('/article/publish')" round>
        <el-icon><EditPen /></el-icon>
        发布长文
      </el-button>
    </div>

    <!-- 瀑布流容器 -->
    <div class="waterfall" v-loading="loading">
      <div
        v-for="item in articles"
        :key="item.id"
        class="waterfall-item"
        @click="goToDetail(item.id)"
      >
        <div class="card">
          <!-- 封面图 -->
          <div v-if="item.coverImage" class="cover-wrapper">
            <img :src="item.coverImage" class="cover-img" alt="cover" loading="lazy" />
          </div>

          <!-- 内容主体 -->
          <div class="card-body">
            <h3 class="article-title">{{ item.title }}</h3>
            
            <div class="article-meta">
              <div class="author-info">
                <el-avatar :size="24" :src="item.userAvatarUrl || ''" icon="UserFilled" />
                <span class="nickname">{{ item.userNickName }}</span>
              </div>
              
              <div class="stats-info">
                <span><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
                <span><el-icon><Pointer /></el-icon> {{ item.likeCount || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!loading && articles.length === 0" class="empty-state">
      <el-empty description="暂无专栏文章，快来发布第一篇吧！" />
    </div>

    <div v-if="total > articles.length && !loading" class="load-more">
      <el-button @click="loadMore" round>加载更多</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArticles } from '@/api/article.js'

const router = useRouter()
const articles = ref([])
const loading = ref(false)
const pageNum = ref(1)
const total = ref(0)

const loadData = async (page = 1) => {
  if (loading.value) return
  loading.value = true
  try {
    const res = await getArticles(page)
    const data = res.data?.data || res.data // 处理可能的包装
    
    if (page === 1) {
      articles.value = data.records || []
    } else {
      articles.value = [...articles.value, ...(data.records || [])]
    }
    total.value = data.total || 0
    pageNum.value = page
  } catch (error) {
    console.error('Failed to load articles:', error)
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  loadData(pageNum.value + 1)
}

const goToDetail = (id) => {
  router.push(`/article/detail/${id}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.article-list-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0;
}

/* CSS Column 驱动的瀑布流 */
.waterfall {
  /* 定义列数 */
  column-count: 4;
  column-gap: 20px;
  width: 100%;
}

@media (max-width: 1024px) {
  .waterfall { column-count: 3; }
}

@media (max-width: 768px) {
  .waterfall { column-count: 2; }
}

@media (max-width: 480px) {
  .waterfall { column-count: 1; }
}

.waterfall-item {
  /* 防倾倒断裂 */
  break-inside: avoid;
  page-break-inside: avoid;
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.waterfall-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05); /* 默认微阴影 */
  display: flex;
  flex-direction: column;
}

.cover-wrapper {
  width: 100%;
  max-height: 400px; /* 限制过高的情况 */
  overflow: hidden;
  background-color: #f5f5f5;
}

.cover-img {
  width: 100%;
  height: auto;
  display: block; /* 解决 image 底部的几个像素间隙 */
}

.card-body {
  padding: 16px;
}

.article-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0 0 12px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nickname {
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stats-info {
  display: flex;
  gap: 12px;
}

.stats-info span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.empty-state {
  padding: 60px 0;
  text-align: center;
}

.load-more {
  text-align: center;
  margin-top: 20px;
  padding-bottom: 40px;
}
</style>
