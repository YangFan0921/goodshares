<template>
  <div>
    <TagNav />
    <div class="home-container">
      <div class="home-main">
        <div class="home-header">
          <h2>问题列表</h2>
          <el-button v-if="authStore.isStudent" type="primary" @click="$router.push('/question/create')">
            <el-icon><Plus /></el-icon> 提问
          </el-button>
        </div>

        <!-- 三个 Tab -->
        <div class="tab-bar">
          <button
            v-for="t in tabs"
            :key="t.key"
            class="tab-item"
            :class="{ active: activeTab === t.key }"
            @click="switchTab(t.key)"
          >
            {{ t.label }}
          </button>
        </div>

        <!-- 全部 tab 下的筛选面板 -->
        <div v-if="activeTab === 'all'" class="filter-bar">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索关键词"
            clearable
            class="filter-item filter-keyword"
            @clear="applyFilter"
            @keyup.enter="applyFilter"
          />
          <el-select
            v-model="filters.statuses"
            placeholder="状态"
            multiple
            collapse-tags
            collapse-tags-tooltip
            clearable
            class="filter-item filter-status"
            @change="applyFilter"
          >
            <el-option label="待解决" :value="0" />
            <el-option label="解决中" :value="1" />
            <el-option label="已解决" :value="2" />
          </el-select>
          <el-select
            v-model="filters.tags"
            placeholder="标签"
            multiple
            collapse-tags
            collapse-tags-tooltip
            clearable
            class="filter-item filter-tags"
            @change="applyFilter"
          >
            <el-option
              v-for="tag in allTags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.name"
            />
          </el-select>
          <el-button type="primary" class="filter-btn" @click="applyFilter">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
        </div>

        <QuestionList
          :questions="pageInfo.list || []"
          :total="pageInfo.total || 0"
          :page-size="8"
          :current-page="currentPage"
          :total-pages="pageInfo.pages || 0"
          :loading="loading"
          @page-change="handlePageChange"
        />
      </div>
      <div class="home-sidebar">
        <UserInfoCard />
        <HotQuestions />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import QuestionList from '../../components/common/QuestionList.vue'
import UserInfoCard from '../../components/common/UserInfoCard.vue'
import HotQuestions from '../../components/common/HotQuestions.vue'
import TagNav from '../../components/common/TagNav.vue'
import { getAllQuestions, getRecommendedQuestions, getFilteredQuestions, getFollowingQuestions } from '../../api/question'
import { getTags } from '../../api/tag'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()
const pageInfo = ref({})
const currentPage = ref(1)
const loading = ref(true)
const allTags = ref([])

const tabs = [
  { key: 'recommended', label: '推荐' },
  { key: 'following', label: '已关注' },
  { key: 'latest', label: '最新' },
  { key: 'all', label: '全部' }
]
const activeTab = ref('recommended')

const filters = reactive({
  keyword: '',
  statuses: [],
  tags: []
})

async function loadData(page) {
  loading.value = true
  currentPage.value = page
  try {
    let res
    if (activeTab.value === 'recommended') {
      res = await getRecommendedQuestions(page)
    } else if (activeTab.value === 'following') {
      res = await getFollowingQuestions(page)
    } else if (activeTab.value === 'latest') {
      res = await getAllQuestions(page)
    } else {
      res = await getFilteredQuestions({
        statuses: filters.statuses.length ? filters.statuses.join(',') : undefined,
        keyword: filters.keyword || undefined,
        tags: filters.tags.length ? filters.tags.join(',') : undefined,
        pageNum: page
      })
    }
    pageInfo.value = res.data || {}
  } catch (e) {
    console.error('加载问题列表失败', e)
    ElMessage.error('加载问题列表失败')
  } finally {
    loading.value = false
  }
}

function switchTab(key) {
  if (activeTab.value === key) return
  activeTab.value = key
  currentPage.value = 1
  if (key !== 'all') {
    filters.keyword = ''
    filters.statuses = []
    filters.tags = []
  }
  loadData(1)
}

function applyFilter() {
  currentPage.value = 1
  loadData(1)
}

function handlePageChange(page) {
  loadData(page)
}

onMounted(async () => {
  loadData(1)
  try {
    const res = await getTags()
    allTags.value = res.data || []
  } catch {}
})
</script>

<style scoped>
.home-container {
  display: flex;
  gap: 24px;
}

.home-main {
  flex: 1;
  min-width: 0;
}

.home-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.home-header h2 {
  font-size: 22px;
  margin: 0;
}

/* Tab 栏 */
.tab-bar {
  display: flex;
  gap: 4px;
  margin-bottom: 16px;
  background: var(--color-bg-muted, #f5f0ea);
  border-radius: var(--radius-lg, 12px);
  padding: 4px;
}

.tab-item {
  flex: 1;
  padding: 8px 0;
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-muted, #999);
  border-radius: var(--radius-md, 8px);
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-item:hover {
  color: var(--color-text, #333);
}

.tab-item.active {
  background: #fff;
  color: var(--color-primary, #c97b3a);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  font-weight: 600;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}

.filter-item {
  flex: 1;
  min-width: 0;
}

.filter-btn {
  flex-shrink: 0;
}

.home-sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

@media (max-width: 768px) {
  .home-container {
    flex-direction: column;
  }
  .home-sidebar {
    width: 100%;
  }
  .filter-input {
    width: 100%;
  }
  .filter-select {
    flex: 1;
  }
}
</style>
