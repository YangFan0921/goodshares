<template>
  <div class="follows-page">
    <div class="card follows-card">
      <div class="page-header">
        <div>
          <h2>{{ currentTab === 'followers' ? '我的粉丝' : '我的关注' }}</h2>
          <p>管理你关注的人，也可以查看谁在关注你。</p>
        </div>
        <el-segmented v-model="currentTab" :options="tabOptions" />
      </div>

      <div v-loading="loading">
        <div v-if="pageInfo.list?.length" class="follow-list">
          <div v-for="item in pageInfo.list" :key="item.id" class="follow-row">
            <div class="follow-main" @click="goToUser(item.id)">
              <el-avatar :size="52" :src="item.avatarUrl || ''" icon="UserFilled" />
              <div class="follow-content">
                <div class="follow-top">
                  <strong>{{ item.nickname }}</strong>
                  <el-tag size="small" :type="item.type === 1 ? 'warning' : 'success'">
                    {{ item.type === 1 ? '老师' : '学生' }}
                  </el-tag>
                </div>
                <p>{{ item.selfIntroduction || '这个用户还没有填写个人介绍。' }}</p>
              </div>
            </div>

            <el-button
              v-if="item.id !== authStore.user?.id"
              :type="item.followedByCurrentUser ? 'default' : 'primary'"
              :plain="!!item.followedByCurrentUser"
              @click="toggleFollow(item)"
            >
              {{ item.followedByCurrentUser ? '取消关注' : currentTab === 'followers' ? '回关' : '关注' }}
            </el-button>
          </div>
        </div>

        <div v-else class="empty-state">
          <el-empty :description="currentTab === 'followers' ? '还没有粉丝' : '还没有关注任何人'" />
        </div>

        <div v-if="(pageInfo.pages || 0) > 1" class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="pageInfo.total || 0"
            :page-size="10"
            :current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { followUser, getFollowUsers, unfollowUser } from '../../api/follow'
import { emitUserStatsChanged } from '../../utils/userEvents'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const tabOptions = [
  { label: '我的关注', value: 'following' },
  { label: '我的粉丝', value: 'followers' }
]

const currentTab = ref(route.query.tab === 'followers' ? 'followers' : 'following')
const currentPage = ref(1)
const pageInfo = ref({})
const loading = ref(true)

async function loadData(page = 1) {
  loading.value = true
  try {
    const res = await getFollowUsers(currentTab.value, page, 10)
    pageInfo.value = res.data || {}
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  currentPage.value = page
  loadData(page)
}

function goToUser(userId) {
  router.push(`/user/${userId}`)
}

async function toggleFollow(item) {
  if (item.followedByCurrentUser) {
    await unfollowUser(item.id)
    item.followedByCurrentUser = false
    ElMessage.success('已取消关注')
  } else {
    await followUser(item.id)
    item.followedByCurrentUser = true
    ElMessage.success(currentTab.value === 'followers' ? '已回关' : '关注成功')
  }
  emitUserStatsChanged()
}

watch(currentTab, value => {
  router.replace({ path: '/personal/follows', query: { tab: value } })
  currentPage.value = 1
  loadData(1)
})

watch(() => route.query.tab, value => {
  currentTab.value = value === 'followers' ? 'followers' : 'following'
})

onMounted(() => loadData(1))
</script>

<style scoped>
.follows-page {
  max-width: 940px;
  margin: 0 auto;
}

.follows-card {
  padding: 28px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 22px;
}

.page-header h2 {
  margin: 0;
  font-size: 26px;
  color: #34271e;
}

.page-header p {
  margin: 8px 0 0;
  color: #8c7a66;
}

.follow-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.follow-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border-radius: var(--radius-md);
  background: var(--color-bg-warm);
  border: 1px solid var(--color-border);
  transition: background var(--transition-fast), transform var(--transition-fast);
}

.follow-row:hover {
  background: var(--color-bg-warm-hover);
  transform: translateY(-1px);
}

.follow-main {
  display: flex;
  align-items: center;
  gap: 14px;
  flex: 1;
  cursor: pointer;
}

.follow-content {
  min-width: 0;
}

.follow-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.follow-content p {
  margin: 8px 0 0;
  color: #8b7662;
  line-height: 1.6;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 640px) {
  .page-header,
  .follow-row {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
