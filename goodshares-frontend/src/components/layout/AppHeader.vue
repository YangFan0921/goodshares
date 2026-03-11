<template>
  <div class="header">
    <div class="header-inner">
      <div class="header-left">
        <router-link to="/" class="logo">好享问答</router-link>
      </div>

      <nav class="nav-links">
        <router-link to="/home" class="nav-link">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </router-link>
        <router-link to="/articles" class="nav-link">
          <el-icon><Notebook /></el-icon>
          <span>专栏</span>
        </router-link>
        <router-link to="/zones" class="nav-link">
          <el-icon><Collection /></el-icon>
          <span>知识专区</span>
        </router-link>
        <router-link v-if="authStore.isStudent" to="/question/create" class="nav-link">
          <el-icon><EditPen /></el-icon>
          <span>提问</span>
        </router-link>
        <router-link v-if="authStore.isTeacher" to="/personal/tasks" class="nav-link">
          <el-icon><List /></el-icon>
          <span>任务</span>
        </router-link>
        <router-link v-if="authStore.canAccessAdminPanel" to="/admin/overview" class="nav-link">
          <el-icon><Setting /></el-icon>
          <span>后台管理</span>
        </router-link>
        <router-link to="/personal/questions" class="nav-link">
          <el-icon><Document /></el-icon>
          <span>我的问题</span>
        </router-link>
        <router-link to="/personal/collections" class="nav-link">
          <el-icon><Star /></el-icon>
          <span>我的收藏</span>
        </router-link>
      </nav>

      <div class="header-right">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索问题"
            size="small"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <el-tooltip content="私信中心" placement="bottom">
          <el-badge :value="unreadMessageCount" :hidden="unreadMessageCount === 0" class="notice-badge">
            <el-button :icon="ChatDotRound" circle @click="router.push('/messages')" class="message-btn" />
          </el-badge>
        </el-tooltip>

        <el-popover placement="bottom" :width="380" trigger="click" @show="loadNoticeSummary">
          <template #reference>
            <el-badge :value="noticeCount" :hidden="noticeCount === 0" class="notice-badge">
              <el-button :icon="Bell" circle />
            </el-badge>
          </template>

          <div class="notice-popover">
            <div class="notice-header">
              <span>消息通知</span>
              <button class="notice-header-link" @click="router.push('/notice')">查看全部</button>
            </div>

            <div v-if="summary.list.length === 0" class="notice-empty">暂无通知</div>

            <div
              v-for="item in summary.list"
              :key="item.id"
              class="notice-item"
              :class="{ unread: !item.isRead }"
            >
              <div class="notice-line">
                <button class="inline-link actor" @click="goToUser(item.actorUser?.id)">
                  {{ item.actorUser?.nickname || '某用户' }}
                </button>
                <strong>{{ item.actionText }}</strong>
                <button v-if="item.comment" class="inline-link" @click="openNotice(item)">
                  {{ item.comment.text || '相关评论' }}
                </button>
                <button v-else-if="item.answer" class="inline-link" @click="openNotice(item)">
                  {{ item.answer.text || '相关回答' }}
                </button>
                <button v-else-if="item.question" class="inline-link" @click="openNotice(item)">
                  {{ item.question.text || '相关问题' }}
                </button>
              </div>
              <div class="notice-time text-muted">{{ formatTime(item.createtime) }}</div>
            </div>
          </div>
        </el-popover>

        <el-dropdown trigger="click">
          <div class="user-info">
            <el-avatar :size="32" :src="authStore.user?.avatarUrl || ''" :icon="UserFilled" />
            <span class="username">{{ authStore.user?.nickname || '用户' }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/personal/info')">
                <el-icon><User /></el-icon>
                <span>个人信息</span>
              </el-dropdown-item>
              <el-dropdown-item @click="router.push('/personal/follows?tab=following')">
                <el-icon><Connection /></el-icon>
                <span>我的关注</span>
              </el-dropdown-item>
              <el-dropdown-item @click="router.push('/personal/password')">
                <el-icon><Lock /></el-icon>
                <span>修改密码</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <el-tooltip content="退出登录" placement="bottom">
          <button class="logout-link" @click="handleLogout">
            <svg viewBox="0 0 24 24" width="20" height="20" stroke="currentColor" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
              <polyline points="16 17 21 12 16 7"></polyline>
              <line x1="21" y1="12" x2="9" y2="12"></line>
            </svg>
          </button>
        </el-tooltip>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell,
  ChatDotRound,
  Collection,
  Connection,
  Document,
  EditPen,
  House,
  List,
  Lock,
  Notebook,
  Search,
  Star,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'
import { useNoticeStore } from '../../stores/notice'
import { buildNoticeRoute } from '../../utils/notice'
import { getUnreadCount } from '../../api/message'
import { markNoticeRead } from '../../api/notice'

const router = useRouter()
const authStore = useAuthStore()
const noticeStore = useNoticeStore()
const { noticeCount, summary } = storeToRefs(noticeStore)

const searchKeyword = ref('')
const unreadMessageCount = ref(0)
let msgPollTimer = null

watch(
  () => authStore.token,
  token => {
    if (token) {
      noticeStore.connect()
    } else {
      noticeStore.disconnect()
    }
  },
  { immediate: true }
)

onMounted(() => {
  if (authStore.user) {
    loadUnreadMessageCount()
    msgPollTimer = setInterval(loadUnreadMessageCount, 5000)
  }
})

onUnmounted(() => {
  if (msgPollTimer) {
    clearInterval(msgPollTimer)
    msgPollTimer = null
  }
  noticeStore.disconnect()
})

async function loadUnreadMessageCount() {
  try {
    const res = await getUnreadCount()
    unreadMessageCount.value = res.data?.data ?? res.data ?? 0
  } catch (error) {
    // Ignore polling failures.
  }
}

async function loadNoticeSummary() {
  await noticeStore.loadSummary()
}

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function handleSearch() {
  const keyword = searchKeyword.value.trim()
  if (!keyword) return
  router.push({ path: '/search', query: { q: keyword } })
}

function goToUser(userId) {
  if (!userId) return
  router.push(`/user/${userId}`)
}

async function openNotice(item) {
  const route = buildNoticeRoute(item)
  if (!route) return
  if (item.id && !item.isRead) {
    try {
      await markNoticeRead(item.id)
      noticeStore.applyNoticeRead(item.id)
    } catch (error) {
      // Ignore mark-read failures and continue navigation.
    }
  }
  router.push(route)
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定退出当前账号吗？', '退出确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    noticeStore.disconnect()
    authStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (error) {
    // Ignore cancelled logout.
  }
}
</script>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  backdrop-filter: blur(20px) saturate(1.2);
  -webkit-backdrop-filter: blur(20px) saturate(1.2);
  background: rgba(255, 252, 247, 0.88);
  border-bottom: 1px solid rgba(226, 216, 204, 0.5);
  box-shadow: 0 4px 16px -8px rgba(140, 76, 30, 0.08);
  transition: all 0.3s ease;
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.header-left,
.header-right,
.nav-links,
.user-info,
.notice-line,
.notice-header {
  display: flex;
  align-items: center;
}

.header-left {
  flex: 1;
  min-width: 0;
  justify-content: flex-start;
}

.header-right {
  flex: 1;
  justify-content: flex-end;
  gap: 16px;
}

.logo {
  color: #8c4c1e;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 0.04em;
  white-space: nowrap;
  text-decoration: none;
  transition: opacity 0.2s;
}

.logo:hover {
  opacity: 0.85;
}

.nav-links {
  display: flex;
  justify-content: center;
  gap: 8px;
  flex-wrap: nowrap;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 12px;
  color: #6a5c4c;
  font-size: 15px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.nav-link:hover {
  color: #8c4c1e;
  background: rgba(140, 76, 30, 0.06);
}

.nav-link.router-link-exact-active {
  color: #8c4c1e;
  background: rgba(140, 76, 30, 0.1);
  font-weight: 600;
}

.search-box {
  width: 220px;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: var(--radius-full);
  box-shadow: none;
  background: rgba(255, 255, 255, 0.85);
  border: 1px solid transparent;
  transition: all var(--transition-fast);
}

.search-box :deep(.el-input__wrapper:hover),
.search-box :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  border-color: var(--color-border);
  box-shadow: var(--shadow-sm);
}

.notice-badge {
  cursor: pointer;
}

.user-info {
  gap: 8px;
  cursor: pointer;
}

.username {
  color: #43352a;
  font-size: 14px;
  white-space: nowrap;
}

.logout-link,
.notice-header-link {
  border: none;
  background: transparent;
  padding: 4px;
  border-radius: var(--radius-full);
  cursor: pointer;
  color: #9d8d7a;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}

.notice-header-link {
  padding: 4px 10px;
  color: var(--color-primary-dark);
  font-size: 14px;
}

.logout-link:hover {
  color: #d9534f;
  background: rgba(217, 83, 79, 0.1);
}

.notice-header-link:hover {
  color: var(--color-primary);
  background: var(--color-primary-bg);
}

.notice-popover {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.notice-header {
  justify-content: space-between;
  padding-bottom: 10px;
  border-bottom: 1px solid #efe3d2;
  color: #4e3e2f;
  font-weight: 700;
}

.notice-empty {
  padding: 20px 0;
  text-align: center;
  color: #9d8d7a;
}

.notice-item {
  padding: 10px 12px;
  border-radius: 12px;
  background: #fbf7f1;
  border: 1px solid transparent;
}

.notice-item.unread {
  border-color: rgba(202, 128, 64, 0.22);
  background: #fff8ef;
}

.notice-line {
  gap: 6px;
  align-items: baseline;
  flex-wrap: wrap;
  line-height: 1.6;
  color: #43352a;
}

.inline-link {
  border: none;
  background: transparent;
  padding: 0;
  cursor: pointer;
  color: #b66423;
  text-align: left;
}

.inline-link:hover {
  color: #8c4c1e;
}

.inline-link.actor {
  font-weight: 600;
}

.text-muted {
  color: #9d8d7a;
  font-size: 12px;
}

@media (max-width: 1200px) {
  .header-left {
    flex: none;
  }
  .header-right {
    flex: none;
  }
  .nav-links {
    flex: 1;
    overflow-x: auto;
    scrollbar-width: none; /* Firefox */
    -ms-overflow-style: none; /* IE 10+ */
    padding-bottom: 2px;
  }
  .nav-links::-webkit-scrollbar {
    display: none; /* WebKit */
  }
}

@media (max-width: 900px) {
  .header-inner {
    padding-top: 14px;
    padding-bottom: 14px;
    height: auto;
    flex-wrap: wrap;
    gap: 12px;
  }

  .header-left {
    flex: 1;
  }

  .header-right {
    flex: none;
  }

  .nav-links {
    order: 3;
    width: 100%;
    flex: 1 1 100%;
    justify-content: flex-start;
  }

  .search-box {
    width: 200px;
  }
}

@media (max-width: 640px) {
  .header-inner {
    gap: 12px;
  }
  
  .header-right {
    gap: 10px;
  }

  .search-box {
    width: 160px;
  }

  .username {
    display: none; /* 移动端隐藏昵称，只留头像 */
  }
}
</style>
