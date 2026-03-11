<template>
  <div class="user-info-page">
    <div class="card info-card" v-loading="loading">
      <div class="page-header">
        <div>
          <h2>个人信息</h2>
          <p>完善你的头像、昵称和个人介绍，同时查看自己的提问、回答与互动概览。</p>
        </div>
      </div>

      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-value">{{ profile.questionCount || 0 }}</div>
          <div class="stat-label">提问数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ profile.answerCount || 0 }}</div>
          <div class="stat-label">回答数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ profile.commentCount || 0 }}</div>
          <div class="stat-label">评论数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ profile.collectionCount || 0 }}</div>
          <div class="stat-label">收藏数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ profile.followingCount || 0 }}</div>
          <div class="stat-label">关注数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ profile.followerCount || 0 }}</div>
          <div class="stat-label">粉丝数</div>
        </div>
      </div>

      <div class="profile-layout">
        <div class="form-panel">
          <el-form ref="formRef" :model="form" :rules="rules" label-width="96px" size="large">
            <el-form-item label="头像">
              <el-upload
                class="avatar-uploader"
                action="/api/upload/avatar"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :on-error="handleAvatarError"
                name="file"
              >
                <div class="avatar-wrap">
                  <el-avatar :size="88" :src="form.avatarUrl || ''" icon="UserFilled" />
                  <div class="avatar-copy">
                    <strong>更换头像</strong>
                    <span>支持常见图片格式，上传后可直接预览。</span>
                  </div>
                </div>
              </el-upload>
            </el-form-item>

            <el-form-item label="账号">
              <el-input :model-value="userInfo.username || '-'" disabled />
            </el-form-item>

            <el-form-item label="手机号">
              <el-input :model-value="userInfo.phone || userInfo.username || '-'" disabled />
            </el-form-item>

            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" maxlength="20" show-word-limit placeholder="输入你的昵称" />
            </el-form-item>

            <el-form-item label="性别">
              <el-radio-group v-model="form.sex">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
                <el-radio label="保密">保密</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="生日">
              <el-date-picker
                v-model="form.birthday"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%;"
              />
            </el-form-item>

            <el-form-item label="个人介绍">
              <el-input
                v-model="form.selfIntroduction"
                type="textarea"
                :rows="5"
                maxlength="200"
                show-word-limit
                placeholder="简单介绍一下自己"
              />
            </el-form-item>

            <el-form-item>
              <div class="form-actions">
                <el-button type="primary" :loading="saving" :disabled="!isDirty" @click="handleSave">
                  保存修改
                </el-button>
                <el-button :disabled="!isDirty" @click="resetForm">重置</el-button>
              </div>
            </el-form-item>
          </el-form>
        </div>

        <div class="summary-panel">
          <div class="summary-card">
            <el-avatar :size="84" :src="form.avatarUrl || authStore.user?.avatarUrl || ''" icon="UserFilled" />
            <div class="summary-name">{{ form.nickname || '未设置昵称' }}</div>
            <div class="summary-role">{{ authStore.primaryRoleLabel }}</div>
            <p class="summary-intro">
              {{ form.selfIntroduction || '还没有填写个人介绍。' }}
            </p>
          </div>
        </div>
      </div>

      <div class="recent-grid">
        <div class="recent-card">
          <div class="section-title">最近提问</div>
          <button
            v-for="item in profile.recentQuestions"
            :key="item.id"
            type="button"
            class="recent-item"
            @click="goToQuestion(item.id)"
          >
            <div class="recent-main">
              <div class="recent-title">{{ item.title }}</div>
              <div class="recent-time">{{ formatTime(item.createtime) }}</div>
            </div>
            <div class="recent-meta">{{ statusText(item.status) }}</div>
          </button>
          <el-empty v-if="!profile.recentQuestions.length" description="暂无最近提问" />
        </div>

        <div class="recent-card">
          <div class="section-title">最近回答</div>
          <button
            v-for="item in profile.recentAnswers"
            :key="item.id"
            type="button"
            class="recent-item answer-item"
            @click="goToAnswer(item)"
          >
            <div class="recent-main">
              <div class="recent-title">{{ item.questionTitle }}</div>
              <div class="recent-snippet">{{ item.snippet || '查看回答详情' }}</div>
              <div class="recent-time">{{ formatTime(item.createtime) }}</div>
            </div>
            <div class="recent-meta">{{ item.acceptStatus === 1 ? '已采纳' : `点赞 ${item.likeCount || 0}` }}</div>
          </button>
          <el-empty v-if="!profile.recentAnswers.length" description="暂无最近回答" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { onBeforeRouteLeave, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getMyInfo, getMyProfile, updateMyInfo } from '../../api/user'
import { emitUserStatsChanged } from '../../utils/userEvents'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref(null)
const loading = ref(true)
const saving = ref(false)
const userInfo = ref({})
const initialSnapshot = ref('')
const profile = ref(createEmptyProfile())

const form = reactive({
  nickname: '',
  sex: '保密',
  birthday: '',
  selfIntroduction: '',
  avatarUrl: ''
})

const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度需为 2-20 个字符', trigger: 'blur' }
  ]
}

const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const isDirty = computed(() => JSON.stringify(form) !== initialSnapshot.value)

function createEmptyProfile() {
  return {
    type: 0,
    questionCount: 0,
    answerCount: 0,
    commentCount: 0,
    collectionCount: 0,
    followingCount: 0,
    followerCount: 0,
    recentQuestions: [],
    recentAnswers: []
  }
}

function syncSnapshot() {
  initialSnapshot.value = JSON.stringify({
    nickname: form.nickname,
    sex: form.sex,
    birthday: form.birthday,
    selfIntroduction: form.selfIntroduction,
    avatarUrl: form.avatarUrl
  })
}

function assignForm(data) {
  userInfo.value = data || {}
  form.nickname = data?.nickname || ''
  form.sex = data?.sex || '保密'
  form.birthday = data?.birthday || ''
  form.selfIntroduction = data?.selfIntroduction || ''
  form.avatarUrl = data?.avatarUrl || ''
  syncSnapshot()
}

async function loadUserInfo() {
  const res = await getMyInfo()
  assignForm(res.data || {})
}

async function loadProfile() {
  const res = await getMyProfile()
  const data = { ...createEmptyProfile(), ...(res.data || {}) }
  data.recentQuestions = Array.isArray(data.recentQuestions) ? data.recentQuestions : []
  data.recentAnswers = Array.isArray(data.recentAnswers) ? data.recentAnswers : []
  profile.value = data
}

async function loadPageData() {
  loading.value = true
  try {
    await Promise.all([loadUserInfo(), loadProfile()])
  } catch (error) {
    ElMessage.error('加载个人信息失败')
  } finally {
    loading.value = false
  }
}

function handleAvatarSuccess(response) {
  const avatarUrl =
    typeof response === 'string'
      ? response
      : response?.data || response?.url || response?.result || ''

  if (!avatarUrl) {
    ElMessage.error('头像上传失败')
    return
  }

  form.avatarUrl = avatarUrl
  ElMessage.success('头像上传成功')
}

function handleAvatarError() {
  ElMessage.error('头像上传失败')
}

function resetForm() {
  assignForm(userInfo.value)
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid || !isDirty.value) return

  saving.value = true
  try {
    const res = await updateMyInfo(form)
    if (res.data === '修改成功') {
      userInfo.value = { ...userInfo.value, ...form }
      authStore.updateUser({ nickname: form.nickname, avatarUrl: form.avatarUrl })
      emitUserStatsChanged()
      syncSnapshot()
      await loadProfile()
      ElMessage.success('保存成功')
      return
    }
    ElMessage.error(res.data || '保存失败')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function statusText(status) {
  const map = {
    0: '待解决',
    1: '处理中',
    2: '已解决'
  }
  return map[status] || '未知状态'
}

function goToQuestion(id) {
  router.push(`/question/detail/${id}`)
}

function goToAnswer(item) {
  router.push({
    path: `/question/detail/${item.questionId}`,
    query: { answerId: String(item.id) }
  })
}

function handleBeforeUnload(event) {
  if (!isDirty.value) return
  event.preventDefault()
  event.returnValue = ''
}

onBeforeRouteLeave(async () => {
  if (!isDirty.value) return true
  try {
    await ElMessageBox.confirm('你有未保存的修改，确定离开当前页面吗？', '未保存提示', {
      confirmButtonText: '离开',
      cancelButtonText: '继续编辑',
      type: 'warning'
    })
    return true
  } catch (error) {
    return false
  }
})

onMounted(() => {
  loadPageData()
  window.addEventListener('beforeunload', handleBeforeUnload)
})

onBeforeUnmount(() => {
  window.removeEventListener('beforeunload', handleBeforeUnload)
})
</script>

<style scoped>
.user-info-page {
  max-width: 1080px;
  margin: 0 auto;
}

.info-card {
  padding: 28px;
}

.page-header {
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 24px;
}

.stat-card {
  padding: 18px 14px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, rgba(255, 249, 241, 0.94), rgba(250, 242, 233, 0.96));
  border: 1px solid var(--color-border);
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.stat-card:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-primary-dark);
}

.stat-label {
  margin-top: 6px;
  color: var(--color-text-secondary);
  font-size: 13px;
}

.profile-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 260px;
  gap: 24px;
  align-items: start;
}

.form-panel {
  min-width: 0;
}

.summary-panel {
  min-width: 0;
}

.summary-card {
  position: sticky;
  top: 92px;
  padding: 24px 20px;
  border-radius: 20px;
  background: #fbf7f1;
  border: 1px solid #efe3d2;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.summary-name {
  margin-top: 14px;
  font-size: 22px;
  font-weight: 700;
  color: #34271e;
}

.summary-role {
  margin-top: 8px;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(204, 149, 89, 0.12);
  color: #a45f24;
  font-size: 13px;
}

.summary-intro {
  margin: 14px 0 0;
  color: #7d6754;
  line-height: 1.7;
}

.avatar-uploader {
  display: inline-flex;
  cursor: pointer;
}

.avatar-wrap {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 18px;
  border-radius: 18px;
  background: #fbf7f1;
  border: 1px dashed rgba(180, 118, 58, 0.34);
}

.avatar-copy {
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: #7f6956;
}

.form-actions {
  display: flex;
  gap: 12px;
}

.recent-grid {
  margin-top: 28px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.recent-card {
  padding: 22px;
  border-radius: 20px;
  background: #fffdfa;
  border: 1px solid #efe3d2;
}

.section-title {
  margin-bottom: 14px;
  font-size: 18px;
  font-weight: 700;
  color: #34271e;
}

.recent-item {
  width: 100%;
  border: none;
  background: #fbf7f1;
  border-radius: 14px;
  padding: 14px 16px;
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  gap: 16px;
  text-align: left;
  cursor: pointer;
}

.recent-item:last-of-type {
  margin-bottom: 0;
}

.recent-item:hover {
  background: #fff4e7;
}

.recent-main {
  min-width: 0;
}

.recent-title {
  font-weight: 600;
  color: #34271e;
}

.recent-snippet {
  margin-top: 8px;
  color: #7d6754;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.recent-time {
  margin-top: 8px;
  font-size: 12px;
  color: #9a8b7c;
}

.recent-meta {
  color: #a45f24;
  font-size: 13px;
  flex-shrink: 0;
}

@media (max-width: 960px) {
  .stats-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .profile-layout {
    grid-template-columns: 1fr;
  }

  .summary-card {
    position: static;
  }

  .recent-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .info-card {
    padding: 20px;
  }

  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .avatar-wrap {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
