<template>
  <div class="admin-page">
    <AdminPageNav />

    <div class="page-header">
      <div>
        <h2>用户管理</h2>
        <p>老师可查看用户状态，管理员可执行锁定、启用和角色切换。</p>
      </div>
      <el-button :loading="loading" @click="loadUsers">刷新</el-button>
    </div>

    <div class="card filter-bar">
      <el-input v-model="filters.keyword" clearable placeholder="搜索账号或昵称" class="filter-control" />
      <el-select v-model="filters.role" clearable placeholder="角色" class="filter-control">
        <el-option label="管理员" value="ROLE_ADMIN" />
        <el-option label="老师" value="ROLE_TEACHER" />
        <el-option label="学生" value="ROLE_STUDENT" />
      </el-select>
      <el-select v-model="filters.enabled" clearable placeholder="启用状态" class="filter-control">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-select v-model="filters.locked" clearable placeholder="锁定状态" class="filter-control">
        <el-option label="正常" :value="0" />
        <el-option label="锁定" :value="1" />
      </el-select>
      <el-button type="primary" @click="handleFilter">筛选</el-button>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <div class="card table-card" v-loading="loading">
      <el-table :data="rows" empty-text="暂无用户数据">
        <el-table-column prop="username" label="账号" min-width="140" />
        <el-table-column prop="nickname" label="昵称" min-width="140" />
        <el-table-column label="角色" min-width="180">
          <template #default="{ row }">
            <div class="tag-wrap">
              <el-tag
                v-for="role in row.roles"
                :key="role"
                size="small"
                :type="roleTagType(role)"
              >
                {{ roleLabel(role) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" min-width="180">
          <template #default="{ row }">
            <div class="tag-wrap">
              <el-tag size="small" :type="row.enabled === 1 ? 'success' : 'danger'">
                {{ row.enabled === 1 ? '启用' : '禁用' }}
              </el-tag>
              <el-tag size="small" :type="row.locked === 1 ? 'danger' : 'info'">
                {{ row.locked === 1 ? '锁定' : '正常' }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createtime" label="创建时间" min-width="180">
          <template #default="{ row }">{{ formatTime(row.createtime) }}</template>
        </el-table-column>
        <el-table-column v-if="authStore.canManageAdminWrites" label="操作" min-width="280" fixed="right">
          <template #default="{ row }">
            <div class="action-wrap">
              <el-button size="small" @click="toggleEnabled(row)">
                {{ row.enabled === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button size="small" type="warning" @click="toggleLocked(row)">
                {{ row.locked === 1 ? '解锁' : '锁定' }}
              </el-button>
              <el-dropdown @command="role => changeRole(row, role)">
                <el-button size="small" type="primary">
                  切换角色
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="ROLE_STUDENT">设为学生</el-dropdown-item>
                    <el-dropdown-item command="ROLE_TEACHER">设为老师</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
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
import { getAdminUsers, updateAdminUserRole, updateAdminUserState } from '../../api/admin'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filters = reactive({
  keyword: '',
  role: '',
  enabled: null,
  locked: null
})

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function roleLabel(role) {
  if (role === 'ROLE_ADMIN') return '管理员'
  if (role === 'ROLE_TEACHER') return '老师'
  return '学生'
}

function roleTagType(role) {
  if (role === 'ROLE_ADMIN') return 'danger'
  if (role === 'ROLE_TEACHER') return 'warning'
  return 'success'
}

async function loadUsers() {
  loading.value = true
  try {
    const res = await getAdminUsers({
      ...filters,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    const data = res.data?.data || {}
    rows.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  pageNum.value = 1
  loadUsers()
}

function resetFilters() {
  filters.keyword = ''
  filters.role = ''
  filters.enabled = null
  filters.locked = null
  pageNum.value = 1
  loadUsers()
}

function handlePageChange(nextPage) {
  pageNum.value = nextPage
  loadUsers()
}

async function toggleEnabled(row) {
  await confirmStateChange(row, {
    enabled: row.enabled !== 1,
    locked: row.locked === 1
  }, row.enabled === 1 ? '禁用用户' : '启用用户')
}

async function toggleLocked(row) {
  await confirmStateChange(row, {
    enabled: row.enabled === 1,
    locked: row.locked !== 1
  }, row.locked === 1 ? '解锁用户' : '锁定用户')
}

async function confirmStateChange(row, payload, title) {
  try {
    const { value } = await ElMessageBox.prompt('可选填写备注', title, {
      inputPlaceholder: '备注信息',
      inputValue: ''
    })
    await updateAdminUserState(row.id, { ...payload, note: value || '' })
    ElMessage.success('用户状态已更新')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

async function changeRole(row, role) {
  try {
    await ElMessageBox.confirm(`确认将 ${row.nickname || row.username} 设置为${roleLabel(role)}吗？`, '切换角色', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateAdminUserRole(row.id, { role })
    ElMessage.success('角色已更新')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      throw error
    }
  }
}

onMounted(() => {
  loadUsers()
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
  width: 180px;
}

.tag-wrap,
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

@media (max-width: 900px) {
  .page-header {
    flex-direction: column;
  }

  .filter-control {
    width: 100%;
  }
}
</style>
