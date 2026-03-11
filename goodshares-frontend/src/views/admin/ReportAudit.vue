<template>
  <div class="report-audit-page">
    <AdminPageNav />

    <div class="page-header">
      <div>
        <h2>举报审核</h2>
        <p>老师可查看举报记录，管理员可执行通过、驳回和封禁操作。</p>
      </div>
      <el-button :loading="loading" @click="loadReports">刷新</el-button>
    </div>

    <div class="filter-bar card">
      <el-select v-model="filters.status" clearable placeholder="审核状态" class="filter-control">
        <el-option label="待审核" value="PENDING" />
        <el-option label="已通过" value="APPROVED" />
        <el-option label="已驳回" value="REJECTED" />
      </el-select>
      <el-select v-model="filters.targetType" clearable placeholder="内容类型" class="filter-control">
        <el-option label="问题" value="QUESTION" />
        <el-option label="回答" value="ANSWER" />
        <el-option label="评论" value="COMMENT" />
        <el-option label="文章" value="ARTICLE" />
        <el-option label="文章评论" value="ARTICLE_COMMENT" />
      </el-select>
      <el-button type="primary" @click="handleFilter">筛选</el-button>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <div class="card table-card" v-loading="loading">
      <el-table :data="reports" empty-text="暂无举报记录">
        <el-table-column prop="createtime" label="举报时间" min-width="160">
          <template #default="{ row }">{{ formatTime(row.createtime) }}</template>
        </el-table-column>
        <el-table-column prop="reporterNickname" label="举报人" min-width="120" />
        <el-table-column prop="targetType" label="类型" min-width="140" />
        <el-table-column label="内容摘要" min-width="260">
          <template #default="{ row }">
            <div class="target-summary">
              <strong>{{ row.targetSummary?.ownerNickname || row.targetOwnerNickname || '未知用户' }}</strong>
              <span>{{ row.targetSummary?.text || '暂无预览' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="举报原因" min-width="220" />
        <el-table-column prop="status" label="状态" min-width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="240">
          <template #default="{ row }">
            <div v-if="row.status === 'PENDING' && authStore.canManageAdminWrites" class="action-group">
              <el-button size="small" type="success" @click="handleAudit(row, 'APPROVED', false)">通过</el-button>
              <el-button size="small" @click="handleAudit(row, 'REJECTED', false)">驳回</el-button>
              <el-button size="small" type="danger" plain @click="handleAudit(row, 'APPROVED', true)">
                通过并封禁
              </el-button>
            </div>
            <span v-else class="audit-meta">
              {{ row.auditedByNickname || (row.status === 'PENDING' ? '只读查看' : '已处理') }}
            </span>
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
import { auditReport, getAdminReports } from '../../api/report'
import { useAuthStore } from '../../stores/auth'
import AdminPageNav from '../../components/admin/AdminPageNav.vue'

const authStore = useAuthStore()

const loading = ref(false)
const reports = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  status: '',
  targetType: ''
})

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function statusTagType(status) {
  if (status === 'APPROVED') return 'success'
  if (status === 'REJECTED') return 'info'
  return 'warning'
}

function statusText(status) {
  if (status === 'APPROVED') return '已通过'
  if (status === 'REJECTED') return '已驳回'
  return '待审核'
}

async function loadReports() {
  loading.value = true
  try {
    const res = await getAdminReports({
      status: filters.status || undefined,
      targetType: filters.targetType || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    const data = res.data?.data || {}
    reports.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载举报列表失败')
  } finally {
    loading.value = false
  }
}

async function handleAudit(row, status, lockUser) {
  try {
    const { value } = await ElMessageBox.prompt('可选填写审核备注', lockUser ? '通过并封禁' : status === 'APPROVED' ? '通过举报' : '驳回举报', {
      inputPlaceholder: '请输入审核备注',
      inputValue: ''
    })
    await auditReport(row.id, {
      status,
      lockUser,
      auditNote: value || ''
    })
    ElMessage.success('审核结果已更新')
    await loadReports()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

function handleFilter() {
  pageNum.value = 1
  loadReports()
}

function resetFilters() {
  filters.status = ''
  filters.targetType = ''
  pageNum.value = 1
  loadReports()
}

function handlePageChange(nextPage) {
  pageNum.value = nextPage
  loadReports()
}

onMounted(() => {
  loadReports()
})
</script>

<style scoped>
.report-audit-page {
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
  width: 180px;
}

.target-summary {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.target-summary strong {
  color: #3f2f23;
}

.target-summary span,
.audit-meta {
  color: #8b7e71;
}

.action-group {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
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
