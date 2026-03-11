<template>
  <div class="search-page">
    <div class="search-main">
      <div class="card">
        <div class="search-bar">
          <el-input
            v-model="keyword"
            placeholder="搜索问题、内容、标签、用户..."
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>
        <div v-if="searched">
          <div class="search-summary">
            共找到<strong>{{ filteredQuestions.length }}</strong>条结果
            <span v-if="keyword" class="search-keyword">关键词 "{{ keyword }}"</span>
          </div>
          <QuestionList
            :questions="filteredQuestions"
            :total="filteredQuestions.length"
            :page-size="100"
            :current-page="1"
            :total-pages="1"
            :loading="loading"
          />
        </div>
      </div>
    </div>
    <div class="search-sidebar">
      <HotQuestions />
      <TagNav />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import QuestionList from '../../components/common/QuestionList.vue'
import HotQuestions from '../../components/common/HotQuestions.vue'
import TagNav from '../../components/common/TagNav.vue'
import { useAuthStore } from '../../stores/auth'
import { fetchVisibleQuestions } from '../../utils/fetchVisibleQuestions'

const route = useRoute()
const authStore = useAuthStore()
const keyword = ref(route.query.q || '')
const allQuestions = ref([])
const loading = ref(false)
const searched = ref(false)

function stripHtml(html) {
  if (!html) return ''
  return html.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()
}

const filteredQuestions = computed(() => {
  if (!keyword.value) return allQuestions.value
  const kw = keyword.value.toLowerCase()
  return allQuestions.value.filter(question =>
    (question.title && question.title.toLowerCase().includes(kw)) ||
    (question.content && stripHtml(question.content).toLowerCase().includes(kw)) ||
    (question.tagNames && question.tagNames.toLowerCase().includes(kw)) ||
    (question.userNickName && question.userNickName.toLowerCase().includes(kw))
  )
})

async function handleSearch() {
  if (!keyword.value.trim()) return
  loading.value = true
  searched.value = true
  allQuestions.value = []

  try {
    allQuestions.value = await fetchVisibleQuestions(authStore.isTeacher)
  } catch (error) {
    console.error('搜索失败', error)
  } finally {
    loading.value = false
  }
}

watch(() => route.query.q, newKeyword => {
  if (newKeyword) {
    keyword.value = newKeyword
    handleSearch()
  }
})

onMounted(() => {
  if (keyword.value) handleSearch()
})
</script>

<style scoped>
.search-page {
  display: flex;
  gap: 24px;
}

.search-main {
  flex: 1;
  min-width: 0;
}

.search-bar {
  margin-bottom: 20px;
}

.search-summary {
  margin-bottom: 16px;
  color: #666;
  font-size: 15px;
}

.search-keyword {
  margin-left: 8px;
  color: #999;
  font-size: 13px;
}

.search-sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

@media (max-width: 768px) {
  .search-page {
    flex-direction: column;
  }

  .search-sidebar {
    width: 100%;
  }
}
</style>
