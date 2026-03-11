<template>
  <div class="card user-card">
    <div class="user-avatar-section">
      <el-avatar :size="68" :src="userVo.avatarUrl || authStore.user?.avatarUrl || ''" icon="UserFilled" />
      <div class="user-details">
        <div class="user-nickname">{{ authStore.user?.nickname || '用户' }}</div>
        <div class="user-role">
          <el-tag size="small" :type="authStore.primaryRoleTagType">
            {{ authStore.primaryRoleLabel }}
          </el-tag>
        </div>
      </div>
    </div>

    <div class="stats-grid">
      <button class="stat-item" @click="$router.push('/personal/questions')">
        <div class="stat-num">{{ userVo.questions || 0 }}</div>
        <div class="stat-label">提问</div>
      </button>
      <button class="stat-item" @click="$router.push('/personal/collections')">
        <div class="stat-num">{{ userVo.collections || 0 }}</div>
        <div class="stat-label">收藏</div>
      </button>
      <button class="stat-item" @click="$router.push('/personal/follows?tab=following')">
        <div class="stat-num">{{ userVo.followingCount || 0 }}</div>
        <div class="stat-label">关注</div>
      </button>
      <button class="stat-item" @click="$router.push('/personal/follows?tab=followers')">
        <div class="stat-num">{{ userVo.followerCount || 0 }}</div>
        <div class="stat-label">粉丝</div>
      </button>
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { getCurrentUser } from '../../api/user'
import { onUserStatsChanged } from '../../utils/userEvents'

const authStore = useAuthStore()
const userVo = ref({})

async function loadUserStats() {
  try {
    const res = await getCurrentUser()
    userVo.value = res.data || {}
    if (userVo.value.nickname || userVo.value.avatarUrl) {
      authStore.updateUser({
        nickname: userVo.value.nickname || authStore.user?.nickname,
        avatarUrl: userVo.value.avatarUrl || authStore.user?.avatarUrl
      })
    }
  } catch (error) {
    userVo.value = {}
  }
}

let cleanup = null

onMounted(() => {
  loadUserStats()
  cleanup = onUserStatsChanged(loadUserStats)
})

onBeforeUnmount(() => {
  if (cleanup) cleanup()
})
</script>

<style scoped>
.user-avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 22px;
}

.user-details {
  min-width: 0;
}

.user-nickname {
  font-size: 19px;
  font-weight: 700;
  color: var(--color-text);
}

.user-role {
  margin-top: 8px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.stat-item {
  border: none;
  cursor: pointer;
  padding: 16px 14px;
  border-radius: var(--radius-md);
  text-align: left;
  background: linear-gradient(135deg, rgba(255, 248, 239, 0.9), rgba(245, 237, 225, 0.92));
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-num {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-primary-dark);
}

.stat-label {
  margin-top: 6px;
  color: var(--color-text-secondary);
  font-size: 13px;
}
</style>
