<template>
  <div class="zones-container">
    <div class="zones-header">
      <h1 class="zones-title">
        <el-icon class="mr-2"><Collection /></el-icon>
        知识库专区
      </h1>
      <p class="zones-subtitle">按照技术图谱分类，快速定位您感兴趣的技术社群。</p>
    </div>

    <div v-loading="loading" class="zones-layout">
      <div v-for="zone in knowledgeZones" :key="zone.zoneName" class="zone-card">
        <div class="zone-card-header">
          <div class="zone-icon flex-center">
            <el-icon :class="'icon-' + zone.icon.toLowerCase()"><component :is="zone.icon" /></el-icon>
          </div>
          <div>
            <h3 class="zone-name">{{ zone.zoneName }}</h3>
            <p class="zone-desc">{{ zone.description }}</p>
          </div>
        </div>
        
        <div class="zone-tags">
          <el-tag
            v-for="tag in zone.tags"
            :key="tag.id"
            class="zone-tag-item"
            :type="getTagType(tag.name)"
            effect="light"
            size="large"
            @click="goToTag(tag.name)"
          >
            # {{ tag.name }}
            <span class="tag-count" v-if="tag.count > 0">{{ tag.count }}</span>
          </el-tag>
          <div v-if="zone.tags.length === 0" class="empty-tag">
            该专区暂无标签
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getKnowledgeZones } from '../../api/tag'
import { ElMessage } from 'element-plus'
import { Collection, Monitor, Cpu, Cloudy, CoffeeCup } from '@element-plus/icons-vue'

const router = useRouter()
const knowledgeZones = ref([])
const loading = ref(false)

const loadZones = async () => {
  loading.value = true
  try {
    const res = await getKnowledgeZones()
    knowledgeZones.value = res.data || []
  } catch (error) {
    ElMessage.error('获取知识专区失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getTagType = (name) => {
  if (/前端|Vue|React|JS/i.test(name)) return 'success'
  if (/Java|Spring|后端|DB/i.test(name)) return 'warning'
  if (/服务器|Linux|运维|Docker/i.test(name)) return 'info'
  return ''
}

const goToTag = (tagName) => {
  router.push(`/tag/${encodeURIComponent(tagName)}`)
}

onMounted(() => {
  loadZones()
})
</script>

<style scoped>
.zones-container {
  padding: 32px 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.zones-header {
  text-align: center;
  margin-bottom: 40px;
}

.zones-title {
  font-size: 32px;
  font-weight: 800;
  color: #3b302c;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}

.mr-2 {
  margin-right: 12px;
  color: #c97b3a;
}

.zones-subtitle {
  color: #8c8c8c;
  font-size: 16px;
}

.zones-layout {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(500px, 1fr));
  gap: 24px;
}

.zone-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  border: 1px solid #efe3d2;
  box-shadow: 0 4px 12px rgba(181, 148, 110, 0.05);
  transition: all 0.3s ease;
}

.zone-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(181, 148, 110, 0.12);
  border-color: #dfcdb6;
}

.zone-card-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  gap: 16px;
}

.zone-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: #fbf7f1;
  color: #c97b3a;
  font-size: 28px;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.zone-name {
  font-size: 20px;
  font-weight: bold;
  color: #43352a;
  margin: 0 0 4px 0;
}

.zone-desc {
  font-size: 13px;
  color: #9d8d7a;
  margin: 0;
}

.zone-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.zone-tag-item {
  cursor: pointer;
  font-size: 14px;
  padding: 0 16px;
  border-radius: 8px;
  transition: all 0.2s;
  height: 36px;
  border: 1px solid transparent;
}

.zone-tag-item:hover {
  transform: scale(1.03);
  opacity: 0.9;
}

.empty-tag {
  color: #ccc;
  font-size: 14px;
  font-style: italic;
}

@media (max-width: 600px) {
  .zones-layout {
    grid-template-columns: 1fr;
  }
}
</style>
