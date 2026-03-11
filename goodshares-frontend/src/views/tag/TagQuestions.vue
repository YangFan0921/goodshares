<template>
  <div class="tag-questions">
    <div class="tag-main">
      <div class="card">
        <h2>
          <el-tag size="large" effect="plain">{{ tagName }}</el-tag>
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
    <div class="tag-sidebar">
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
const tagName = computed(() => route.params.tagName || '')
const allQuestions = ref([])
const loading = ref(true)

const filteredQuestions = computed(() => {
  if (!tagName.value) return allQuestions.value
  return allQuestions.value.filter(question =>
    question.tagNames
      && question.tagNames.split(',').map(tag => tag.trim()).includes(tagName.value)
  )
})

async function loadData() {
  loading.value = true
  try {
    allQuestions.value = await fetchVisibleQuestions(authStore.isTeacher)
  } catch (error) {
    allQuestions.value = []
  } finally {
    loading.value = false
  }
}

watch(() => route.params.tagName, loadData)
onMounted(loadData)
</script>

<style scoped>
.tag-questions {
  display: flex;
  gap: 24px;
}

.tag-main {
  flex: 1;
  min-width: 0;
}

h2 {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.tag-sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

@media (max-width: 768px) {
  .tag-questions {
    flex-direction: column;
  }

  .tag-sidebar {
    width: 100%;
  }
}
</style>
