<template>
  <div class="admin-page">
    <AdminPageNav />

    <div class="page-header">
      <div>
        <h2>消息中心管理</h2>
        <p>查看和治理站内私信与系统通知，老师只读，管理员可执行归档、清空和批量处理。</p>
      </div>
      <el-button :loading="activeState.loading" @click="loadActiveTab">刷新</el-button>
    </div>

    <div class="card tabs-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="私信管理" name="private" />
        <el-tab-pane label="通知管理" name="notice" />
      </el-tabs>
    </div>

    <div v-if="activeTab === 'private'" class="tab-panel">
      <div class="card filter-bar">
        <el-input v-model="privateState.filters.keyword" clearable placeholder="搜索消息内容" class="filter-control" />
        <el-input v-model="privateState.filters.senderKeyword" clearable placeholder="发送人昵称" class="filter-control" />
        <el-input v-model="privateState.filters.receiverKeyword" clearable placeholder="接收人昵称" class="filter-control" />
        <el-select v-model="privateState.filters.readStatus" class="filter-control">
          <el-option label="全部已读状态" value="ALL" />
          <el-option label="已读" value="READ" />
          <el-option label="未读" value="UNREAD" />
        </el-select>
        <el-select v-model="privateState.filters.visibility" class="filter-control">
          <el-option label="全部可见性" value="ALL" />
          <el-option label="可见" value="VISIBLE" />
          <el-option label="已归档" value="ARCHIVED" />
        </el-select>
        <el-button type="primary" @click="applyPrivateFilters">筛选</el-button>
        <el-button @click="resetPrivateFilters">重置</el-button>
      </div>

      <div v-if="authStore.canManageAdminWrites" class="card bulk-bar">
        <el-button :disabled="!privateSelection.length" @click="batchTogglePrivateVisibility(false)">批量归档</el-button>
        <el-button :disabled="!privateSelection.length" @click="batchTogglePrivateVisibility(true)">批量恢复</el-button>
      </div>

      <div class="card table-card" v-loading="privateState.loading">
        <el-table :data="privateState.rows" @selection-change="privateSelection = $event">
          <el-table-column v-if="authStore.canManageAdminWrites" type="selection" width="48" />
          <el-table-column prop="id" label="ID" min-width="80" />
          <el-table-column prop="senderNickname" label="发送人" min-width="140" />
          <el-table-column prop="receiverNickname" label="接收人" min-width="140" />
          <el-table-column prop="content" label="内容" min-width="320" show-overflow-tooltip />
          <el-table-column label="已读状态" min-width="110">
            <template #default="{ row }">
              <el-tag :type="row.isRead === 1 ? 'success' : 'warning'">{{ row.isRead === 1 ? '已读' : '未读' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="可见状态" min-width="110">
            <template #default="{ row }">
              <el-tag :type="row.visibleStatus === 1 ? 'success' : 'info'">{{ row.visibleStatus === 1 ? '可见' : '已归档' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="时间" min-width="180">
            <template #default="{ row }">{{ formatTime(row.createtime) }}</template>
          </el-table-column>
          <el-table-column v-if="authStore.canManageAdminWrites" label="操作" min-width="220" fixed="right">
            <template #default="{ row }">
              <div class="action-wrap">
                <el-button size="small" @click="togglePrivateVisibility(row)">
                  {{ row.visibleStatus === 1 ? '归档' : '恢复' }}
                </el-button>
                <el-button size="small" type="danger" plain @click="clearConversation(row)">清空会话</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-bar">
          <el-pagination
            background
            layout="prev, pager, next, total"
            :current-page="privateState.pageNum"
            :page-size="privateState.pageSize"
            :total="privateState.total"
            @current-change="handlePrivatePageChange"
          />
        </div>
      </div>
    </div>

    <div v-else class="tab-panel">
      <div class="card filter-bar">
        <el-input v-model="noticeState.filters.keyword" clearable placeholder="搜索关联内容" class="filter-control" />
        <el-input v-model="noticeState.filters.actorKeyword" clearable placeholder="触发人昵称" class="filter-control" />
        <el-input v-model="noticeState.filters.receiverKeyword" clearable placeholder="接收人昵称" class="filter-control" />
        <el-select v-model="noticeState.filters.type" clearable placeholder="通知类型" class="filter-control">
          <el-option label="提问通知" :value="0" />
          <el-option label="回答通知" :value="1" />
          <el-option label="评论回答" :value="2" />
          <el-option label="评论问题" :value="3" />
          <el-option label="问题点赞" :value="4" />
          <el-option label="回答点赞" :value="5" />
        </el-select>
        <el-select v-model="noticeState.filters.readStatus" class="filter-control">
          <el-option label="全部已读状态" value="ALL" />
          <el-option label="已读" value="READ" />
          <el-option label="未读" value="UNREAD" />
        </el-select>
        <el-select v-model="noticeState.filters.visibility" class="filter-control">
          <el-option label="全部可见性" value="ALL" />
          <el-option label="可见" value="VISIBLE" />
          <el-option label="已归档" value="ARCHIVED" />
        </el-select>
        <el-button type="primary" @click="applyNoticeFilters">筛选</el-button>
        <el-button @click="resetNoticeFilters">重置</el-button>
      </div>

      <div v-if="authStore.canManageAdminWrites" class="card bulk-bar">
        <el-button :disabled="!noticeSelection.length" @click="batchToggleNoticeVisibility(false)">批量归档</el-button>
        <el-button :disabled="!noticeSelection.length" @click="batchToggleNoticeVisibility(true)">批量恢复</el-button>
        <el-button :disabled="!noticeSelection.length" type="primary" plain @click="batchMarkNoticeRead">批量标已读</el-button>
      </div>

      <div class="card table-card" v-loading="noticeState.loading">
        <el-table :data="noticeState.rows" @selection-change="noticeSelection = $event">
          <el-table-column v-if="authStore.canManageAdminWrites" type="selection" width="48" />
          <el-table-column prop="id" label="ID" min-width="80" />
          <el-table-column label="类型" min-width="140">
            <template #default="{ row }">{{ noticeTypeLabel(row.type) }}</template>
          </el-table-column>
          <el-table-column prop="actorNickname" label="触发人" min-width="130" />
          <el-table-column prop="replyNickname" label="接收人" min-width="130" />
          <el-table-column label="关联内容" min-width="320" show-overflow-tooltip>
            <template #default="{ row }">{{ noticeSummary(row) }}</template>
          </el-table-column>
          <el-table-column label="已读状态" min-width="110">
            <template #default="{ row }">
              <el-tag :type="row.readStatus === 1 ? 'success' : 'warning'">{{ row.readStatus === 1 ? '已读' : '未读' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="可见状态" min-width="110">
            <template #default="{ row }">
              <el-tag :type="row.visibleStatus === 1 ? 'success' : 'info'">{{ row.visibleStatus === 1 ? '可见' : '已归档' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="时间" min-width="180">
            <template #default="{ row }">{{ formatTime(row.createtime) }}</template>
          </el-table-column>
          <el-table-column v-if="authStore.canManageAdminWrites" label="操作" min-width="220" fixed="right">
            <template #default="{ row }">
              <div class="action-wrap">
                <el-button size="small" @click="toggleNoticeVisibility(row)">
                  {{ row.visibleStatus === 1 ? '归档' : '恢复' }}
                </el-button>
                <el-button size="small" type="danger" plain @click="clearUserNotices(row)">清空用户通知</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-bar">
          <el-pagination
            background
            layout="prev, pager, next, total"
            :current-page="noticeState.pageNum"
            :page-size="noticeState.pageSize"
            :total="noticeState.total"
            @current-change="handleNoticePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminPageNav from '../../components/admin/AdminPageNav.vue'
import { useAuthStore } from '../../stores/auth'
import {
  batchMarkAdminNoticesRead,
  batchUpdateAdminNoticeVisibility,
  batchUpdateAdminPrivateMessageVisibility,
  clearAdminConversation,
  clearAdminUserNotices,
  getAdminNotices,
  getAdminPrivateMessages,
  updateAdminNoticeVisibility,
  updateAdminPrivateMessageVisibility
} from '../../api/adminMessage'

const authStore = useAuthStore()
const activeTab = ref('private')
const privateSelection = ref([])
const noticeSelection = ref([])

const privateState = reactive({
  loading: false,
  rows: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  filters: {
    keyword: '',
    senderKeyword: '',
    receiverKeyword: '',
    readStatus: 'ALL',
    visibility: 'ALL'
  }
})

const noticeState = reactive({
  loading: false,
  rows: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  filters: {
    keyword: '',
    actorKeyword: '',
    receiverKeyword: '',
    type: null,
    readStatus: 'ALL',
    visibility: 'ALL'
  }
})

const activeState = new Proxy({}, {
  get(_, key) {
    return activeTab.value === 'private' ? privateState[key] : noticeState[key]
  }
})

loadPrivateMessages()

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function noticeTypeLabel(type) {
  const map = {
    0: '提问通知',
    1: '回答通知',
    2: '评论回答',
    3: '评论问题',
    4: '问题点赞',
    5: '回答点赞'
  }
  return map[type] || `类型 ${type}`
}

function noticeSummary(row) {
  return row.questionTitle || row.answerContent || row.commentContent || '-'
}

async function handleTabChange() {
  if (activeTab.value === 'private') {
    await loadPrivateMessages()
  } else {
    await loadNotices()
  }
}

async function loadActiveTab() {
  if (activeTab.value === 'private') {
    await loadPrivateMessages()
  } else {
    await loadNotices()
  }
}

async function loadPrivateMessages() {
  privateState.loading = true
  try {
    const res = await getAdminPrivateMessages({
      ...privateState.filters,
      pageNum: privateState.pageNum,
      pageSize: privateState.pageSize
    })
    const data = res.data?.data || {}
    privateState.rows = data.list || []
    privateState.total = data.total || 0
  } catch (error) {
    ElMessage.error('加载私信列表失败')
  } finally {
    privateState.loading = false
  }
}

async function loadNotices() {
  noticeState.loading = true
  try {
    const res = await getAdminNotices({
      ...noticeState.filters,
      pageNum: noticeState.pageNum,
      pageSize: noticeState.pageSize
    })
    const data = res.data?.data || {}
    noticeState.rows = data.list || []
    noticeState.total = data.total || 0
  } catch (error) {
    ElMessage.error('加载通知列表失败')
  } finally {
    noticeState.loading = false
  }
}

function applyPrivateFilters() {
  privateState.pageNum = 1
  loadPrivateMessages()
}

function resetPrivateFilters() {
  Object.assign(privateState.filters, {
    keyword: '',
    senderKeyword: '',
    receiverKeyword: '',
    readStatus: 'ALL',
    visibility: 'ALL'
  })
  privateState.pageNum = 1
  loadPrivateMessages()
}

function handlePrivatePageChange(page) {
  privateState.pageNum = page
  loadPrivateMessages()
}

function applyNoticeFilters() {
  noticeState.pageNum = 1
  loadNotices()
}

function resetNoticeFilters() {
  Object.assign(noticeState.filters, {
    keyword: '',
    actorKeyword: '',
    receiverKeyword: '',
    type: null,
    readStatus: 'ALL',
    visibility: 'ALL'
  })
  noticeState.pageNum = 1
  loadNotices()
}

function handleNoticePageChange(page) {
  noticeState.pageNum = page
  loadNotices()
}

async function togglePrivateVisibility(row) {
  await promptAndRun(row.visibleStatus === 1 ? '归档私信' : '恢复私信', async note => {
    await updateAdminPrivateMessageVisibility(row.id, {
      visible: row.visibleStatus !== 1,
      note
    })
    ElMessage.success('私信状态已更新')
    loadPrivateMessages()
  })
}

async function batchTogglePrivateVisibility(visible) {
  const ids = privateSelection.value.map(item => item.id)
  await promptAndRun(visible ? '批量恢复私信' : '批量归档私信', async note => {
    await batchUpdateAdminPrivateMessageVisibility({ ids, visible, note })
    ElMessage.success('批量操作已完成')
    privateSelection.value = []
    loadPrivateMessages()
  }, false)
}

async function clearConversation(row) {
  try {
    await ElMessageBox.confirm(
      `确认清空 ${row.senderNickname} 与 ${row.receiverNickname} 的会话吗？`,
      '清空会话',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const { value } = await ElMessageBox.prompt('可选填写备注', '清空会话', {
      inputPlaceholder: '备注信息',
      inputValue: ''
    })
    await clearAdminConversation({
      userAId: row.senderId,
      userBId: row.receiverId,
      note: value || ''
    })
    ElMessage.success('会话已清空')
    loadPrivateMessages()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

async function toggleNoticeVisibility(row) {
  await promptAndRun(row.visibleStatus === 1 ? '归档通知' : '恢复通知', async note => {
    await updateAdminNoticeVisibility(row.id, {
      visible: row.visibleStatus !== 1,
      note
    })
    ElMessage.success('通知状态已更新')
    loadNotices()
  })
}

async function batchToggleNoticeVisibility(visible) {
  const ids = noticeSelection.value.map(item => item.id)
  await promptAndRun(visible ? '批量恢复通知' : '批量归档通知', async note => {
    await batchUpdateAdminNoticeVisibility({ ids, visible, note })
    ElMessage.success('批量操作已完成')
    noticeSelection.value = []
    loadNotices()
  }, false)
}

async function batchMarkNoticeRead() {
  const ids = noticeSelection.value.map(item => item.id)
  try {
    await ElMessageBox.confirm('确认将所选通知标记为已读吗？', '批量标已读', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await batchMarkAdminNoticesRead({ ids })
    ElMessage.success('通知已批量标记为已读')
    noticeSelection.value = []
    loadNotices()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

async function clearUserNotices(row) {
  try {
    await ElMessageBox.confirm(`确认清空 ${row.replyNickname} 的通知吗？`, '清空用户通知', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const { value } = await ElMessageBox.prompt('可选填写备注', '清空用户通知', {
      inputPlaceholder: '备注信息',
      inputValue: ''
    })
    await clearAdminUserNotices(row.replyUserId, { note: value || '' })
    ElMessage.success('用户通知已清空')
    loadNotices()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

async function promptAndRun(title, handler, confirmFirst = true) {
  try {
    if (confirmFirst) {
      await ElMessageBox.confirm(`确认执行“${title}”吗？`, title, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
    }
    const { value } = await ElMessageBox.prompt('可选填写备注', title, {
      inputPlaceholder: '备注信息',
      inputValue: ''
    })
    await handler(value || '')
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}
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

.tabs-card,
.filter-bar,
.bulk-bar,
.table-card {
  padding: 20px;
}

.tabs-card,
.filter-bar,
.bulk-bar {
  margin-bottom: 20px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.bulk-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-control {
  width: 180px;
}

.action-wrap {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.pagination-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 960px) {
  .page-header {
    flex-direction: column;
  }

  .filter-control {
    width: 100%;
  }
}
</style>
