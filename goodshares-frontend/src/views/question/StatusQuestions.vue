<template>
  <div class="status-questions">
    <div class="status-main">
      <div class="card">
        <h2>
          <el-tag size="large" effect="plain">{{ statusLabel }}</el-tag>
          相关问题
        </h2>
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
    <div class="status-sidebar">
      <TagNav />
      <HotQuestions />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import QuestionList from '../../components/common/QuestionList.vue'
import TagNav from '../../components/common/TagNav.vue'
import HotQuestions from '../../components/common/HotQuestions.vue'
import { useAuthStore } from '../../stores/auth'
import { fetchVisibleQuestions } from '../../utils/fetchVisibleQuestions'

const route = useRoute()
const authStore = useAuthStore()
const allQuestions = ref([])
const loading = ref(true)

const statusMap = {
  0: '待解决',
  1: '解决中',
  2: '已解决'
}

const statusValue = computed(() => Number(route.params.status))
const statusLabel = computed(() => statusMap[statusValue.value] || '未知状态')
const filteredQuestions = computed(() => {
  if (!(statusValue.value in statusMap)) return []
  return allQuestions.value.filter(question => question.status === statusValue.value)
})

async function loadData() {
  if (!(statusValue.value in statusMap)) {
    allQuestions.value = []
    loading.value = false
    return
  }

  loading.value = true
  try {
    allQuestions.value = await fetchVisibleQuestions(authStore.isTeacher)
  } catch (error) {
    allQuestions.value = []
  } finally {
    loading.value = false
  }
}

watch(() => route.params.status, loadData)
onMounted(loadData)
</script>

<style scoped>
.status-questions {
  display: flex;
  gap: 24px;
}

.status-main {
  flex: 1;
  min-width: 0;
}

h2 {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

@media (max-width: 768px) {
  .status-questions {
    flex-direction: column;
  }

  .status-sidebar {
    width: 100%;
  }
}
</style>
