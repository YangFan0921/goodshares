<template>
  <div class="admin-page">
    <AdminPageNav />

    <div class="page-header">
      <div>
        <h2>内容管理</h2>
        <p>按内容类型查看平台内容，老师只读，管理员可隐藏或恢复内容。</p>
      </div>
      <el-button :loading="loading" @click="loadList">刷新</el-button>
    </div>

    <div class="card filter-bar">
      <el-radio-group v-model="activeType" @change="handleTypeChange">
        <el-radio-button label="questions">问题</el-radio-button>
        <el-radio-button label="answers">回答</el-radio-button>
        <el-radio-button label="comments">评论</el-radio-button>
        <el-radio-button label="articles">文章</el-radio-button>
        <el-radio-button label="article-comments">文章评论</el-radio-button>
      </el-radio-group>
      <el-input v-model="filters.keyword" clearable placeholder="搜索标题或内容" class="filter-control" />
      <el-input v-model="filters.ownerKeyword" clearable placeholder="搜索作者昵称" class="filter-control" />
      <el-select v-model="filters.visibility" class="filter-control">
        <el-option label="全部" value="ALL" />
        <el-option label="仅可见" value="VISIBLE" />
        <el-option label="仅隐藏" value="HIDDEN" />
      </el-select>
      <el-button type="primary" @click="handleFilter">筛选</el-button>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <div class="card table-card" v-loading="loading">
      <el-table :data="rows" empty-text="暂无内容数据">
        <el-table-column label="ID" min-width="90">
          <template #default="{ row }">{{ row.id }}</template>
        </el-table-column>

        <el-table-column v-if="activeType === 'questions' || activeType === 'articles'" label="标题" min-width="220">
          <template #default="{ row }">{{ row.title }}</template>
        </el-table-column>

        <el-table-column v-if="activeType === 'answers'" label="所属问题" min-width="220">
          <template #default="{ row }">{{ row.questionTitle }}</template>
        </el-table-column>

        <el-table-column v-if="activeType === 'comments'" label="所属问题" min-width="220">
          <template #default="{ row }">{{ row.questionTitle }}</template>
        </el-table-column>

        <el-table-column v-if="activeType === 'article-comments'" label="所属文章" min-width="220">
          <template #default="{ row }">{{ row.articleTitle }}</template>
        </el-table-column>

        <el-table-column label="作者" min-width="140">
          <template #default="{ row }">{{ row.userNickName }}</template>
        </el-table-column>

        <el-table-column label="内容" min-width="320">
          <template #default="{ row }">
            <RichHtmlPreview :html="row.content || ''" :max-height="180" />
          </template>
        </el-table-column>

        <el-table-column label="可见性" min-width="120">
          <template #default="{ row }">
            <el-tag :type="rowVisible(row) ? 'success' : 'info'">
              {{ rowVisible(row) ? '可见' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" min-width="180">
          <template #default="{ row }">{{ formatTime(row.createtime) }}</template>
        </el-table-column>

        <el-table-column v-if="authStore.canManageAdminWrites" label="操作" min-width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="toggleVisibility(row)">
              {{ rowVisible(row) ? '隐藏' : '恢复' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminPageNav from '../../components/admin/AdminPageNav.vue'
import RichHtmlPreview from '../../components/common/RichHtmlPreview.vue'
import {
  getAdminAnswers,
  getAdminArticleComments,
  getAdminArticles,
  getAdminComments,
  getAdminQuestions,
  updateAdminAnswerVisibility,
  updateAdminArticleCommentVisibility,
  updateAdminArticleVisibility,
  updateAdminCommentVisibility,
  updateAdminQuestionVisibility
} from '../../api/admin'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()

const loading = ref(false)
const activeType = ref('questions')
const rows = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  keyword: '',
  ownerKeyword: '',
  visibility: 'ALL'
})

const fetchers = {
  questions: getAdminQuestions,
  answers: getAdminAnswers,
  comments: getAdminComments,
  articles: getAdminArticles,
  'article-comments': getAdminArticleComments
}

const visibilityUpdaters = {
  questions: updateAdminQuestionVisibility,
  answers: updateAdminAnswerVisibility,
  comments: updateAdminCommentVisibility,
  articles: updateAdminArticleVisibility,
  'article-comments': updateAdminArticleCommentVisibility
}

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function rowVisible(row) {
  if (activeType.value === 'questions') return row.deleteStatus === 0
  if (activeType.value === 'articles') return row.status === 0
  return row.visibleStatus === 1
}

async function loadList() {
  loading.value = true
  try {
    const fetcher = fetchers[activeType.value]
    const res = await fetcher({
      ...filters,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    const data = res.data?.data || {}
    rows.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载内容列表失败')
  } finally {
    loading.value = false
  }
}

function handleTypeChange() {
  pageNum.value = 1
  loadList()
}

function handleFilter() {
  pageNum.value = 1
  loadList()
}

function resetFilters() {
  filters.keyword = ''
  filters.ownerKeyword = ''
  filters.visibility = 'ALL'
  pageNum.value = 1
  loadList()
}

function handlePageChange(nextPage) {
  pageNum.value = nextPage
  loadList()
}

async function toggleVisibility(row) {
  try {
    const nextVisible = !rowVisible(row)
    const { value } = await ElMessageBox.prompt('可选填写备注', nextVisible ? '恢复内容' : '隐藏内容', {
      inputPlaceholder: '备注信息',
      inputValue: ''
    })
    await visibilityUpdaters[activeType.value](row.id, {
      visible: nextVisible,
      note: value || ''
    })
    ElMessage.success('内容可见性已更新')
    loadList()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 28px;
  color: #2f241b;
}

.page-header p {
  margin: 8px 0 0;
  color: #8b7e71;
}

.filter-bar,
.table-card {
  padding: 20px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
  margin-bottom: 20px;
}

.filter-control {
  width: 200px;
}

.pagination-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 900px) {
  .page-header {
    flex-direction: column;
  }

  .filter-control {
    width: 100%;
  }
}
</style>
