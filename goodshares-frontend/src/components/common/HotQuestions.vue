<template>
  <div class="card hot-questions">
    <h4 class="sidebar-title">热门问题</h4>
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>
    <div v-else>
      <div v-for="(item, index) in questions" :key="item.id" class="hot-item"
        @click="$router.push(`/question/detail/${item.id}`)">
        <span class="hot-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
        <span class="hot-title">{{ item.title }}</span>
      </div>
      <div v-if="questions.length === 0" class="empty-text">暂无热门问题</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getHotQuestions } from '../../api/question'

const questions = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getHotQuestions()
    questions.value = Array.isArray(res.data) ? res.data : []
  } catch (e) {
    console.error('加载热门问题失败', e)
  } finally { loading.value = false }
})
</script>

<style scoped>
.hot-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 9px 4px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background var(--transition-fast);
}

.hot-item:hover {
  background: var(--color-primary-bg);
}

.hot-item:hover .hot-title {
  color: var(--color-primary);
}

.hot-rank {
  flex-shrink: 0;
  width: 22px;
  height: 22px;
  border-radius: 6px;
  background: var(--color-bg-warm);
  color: var(--color-text-muted);
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}

.hot-rank.top {
  background: var(--color-primary);
  color: #fff;
}

.hot-title {
  font-size: 14px;
  color: var(--color-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color var(--transition-fast);
}

.empty-text {
  text-align: center;
  color: var(--color-text-muted);
  padding: 20px 0;
}
</style>
