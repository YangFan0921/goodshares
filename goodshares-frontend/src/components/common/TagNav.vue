<template>
  <div class="card tag-nav">
    <h4 class="sidebar-title">标签分类</h4>
    <div class="tag-list">
      <el-tag v-for="tag in tags" :key="tag.id" class="tag-item" effect="plain" @click="$router.push(`/tag/${tag.name}`)">
        {{ tag.name }}
      </el-tag>
      <div v-if="tags.length === 0" class="empty-text">暂无标签</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getTags } from '../../api/tag'

const tags = ref([])

onMounted(async () => {
  try {
    const res = await getTags()
    tags.value = Array.isArray(res.data) ? res.data : []
  } catch (e) {
    console.error('加载标签失败', e)
  }
})
</script>

<style scoped>
.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  cursor: pointer;
  transition: all var(--transition-fast);
}

.tag-item:hover {
  color: var(--color-primary) !important;
  border-color: var(--color-primary) !important;
  transform: translateY(-1px);
}

.empty-text {
  text-align: center;
  color: var(--color-text-muted);
  padding: 20px 0;
  width: 100%;
}
</style>
