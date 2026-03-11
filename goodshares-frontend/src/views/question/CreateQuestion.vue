<template>
  <div class="create-question">
    <div class="create-grid">
      <div class="card main-card">
        <div class="page-header">
          <div>
            <h2>发布问题</h2>
            <p>描述越清楚，越容易得到高质量回答。</p>
          </div>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="88px" size="large">
          <el-form-item label="标题" prop="title">
            <el-input
              v-model="form.title"
              maxlength="50"
              show-word-limit
              placeholder="用一句话概括你的问题"
            />
          </el-form-item>

          <el-form-item label="标签" prop="tagNames">
            <el-select
              v-model="form.tagNames"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              placeholder="至少选择一个标签，建议不超过三个"
              style="width: 100%;"
            >
              <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.name" />
            </el-select>
          </el-form-item>

          <el-form-item label="指定老师">
            <el-select
              v-model="form.teacherNickNames"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              placeholder="可选，不指定则发布到班级问题流"
              style="width: 100%;"
            >
              <el-option v-for="teacher in teachers" :key="teacher.id" :label="teacher.nickname" :value="teacher.nickname" />
            </el-select>
          </el-form-item>

          <el-form-item label="内容" prop="content">
            <div class="editor-shell">
              <Toolbar class="editor-toolbar" :editor="editorRef" :default-config="toolbarConfig" />
              <div class="editor-body">
                <Editor
                  class="editor-content"
                  v-model="form.content"
                  :default-config="editorConfig"
                  @onCreated="handleCreated"
                />
              </div>
            </div>
          </el-form-item>

          <el-form-item>
            <div class="form-actions">
              <el-button type="primary" :loading="loading" @click="handleSubmit">发布问题</el-button>
              <el-button @click="$router.back()">取消</el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <div class="card aside-card">
        <h3>发布说明</h3>
        <ul class="tips-list">
          <li>标题建议控制在 3-50 个字符。</li>
          <li>标签至少 1 个，建议不超过 3 个。</li>
          <li>指定老师是可选项，不选也能正常发布。</li>
          <li>内容不要只输入空行或空白字符。</li>
        </ul>

        <div class="summary-panel">
          <div class="summary-row">
            <span>标题长度</span>
            <strong>{{ form.title.trim().length }}/50</strong>
          </div>
          <div class="summary-row">
            <span>标签数量</span>
            <strong>{{ form.tagNames.length }}</strong>
          </div>
          <div class="summary-row">
            <span>指定老师</span>
            <strong>{{ form.teacherNickNames.length || '未指定' }}</strong>
          </div>
          <div class="summary-row">
            <span>内容状态</span>
            <strong>{{ contentPlainText ? '已填写' : '待完善' }}</strong>
          </div>
        </div>

        <div class="selected-group">
          <div class="selected-title">已选标签</div>
          <div v-if="form.tagNames.length" class="chip-wrap">
            <el-tag v-for="tag in form.tagNames" :key="tag" effect="plain">{{ tag }}</el-tag>
          </div>
          <div v-else class="selected-empty">还没有选择标签</div>
        </div>

        <div class="selected-group">
          <div class="selected-title">已选老师</div>
          <div v-if="form.teacherNickNames.length" class="chip-wrap">
            <el-tag v-for="teacher in form.teacherNickNames" :key="teacher" type="warning" effect="plain">
              {{ teacher }}
            </el-tag>
          </div>
          <div v-else class="selected-empty">未指定老师，将发布到班级问题流</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, shallowRef } from 'vue'
import { onBeforeRouteLeave, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { createQuestion } from '../../api/question'
import { getTags } from '../../api/tag'
import { getTeachers } from '../../api/user'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const tags = ref([])
const teachers = ref([])
const editorRef = shallowRef()
const initialSnapshot = ref('')

const form = reactive({
  title: '',
  tagNames: [],
  teacherNickNames: [],
  content: ''
})

const contentPlainText = computed(() =>
  form.content.replace(/<[^>]+>/g, ' ').replace(/&nbsp;/g, ' ').replace(/\s+/g, ' ').trim()
)

const isDirty = computed(() => JSON.stringify(form) !== initialSnapshot.value)

const rules = {
  title: [
    { required: true, message: '请输入问题标题', trigger: 'blur' },
    { min: 3, max: 50, message: '标题要求 3-50 个字符', trigger: 'blur' }
  ],
  tagNames: [
    {
      validator: (_, value, callback) => {
        if (!Array.isArray(value) || value.length < 1) {
          callback(new Error('至少选择一个标签'))
          return
        }
        if (value.length > 3) {
          callback(new Error('标签建议不超过三个'))
          return
        }
        callback()
      },
      trigger: 'change'
    }
  ],
  content: [
    {
      validator: (_, value, callback) => {
        const plain = (value || '').replace(/<[^>]+>/g, ' ').replace(/&nbsp;/g, ' ').replace(/\s+/g, ' ').trim()
        if (!plain) {
          callback(new Error('请输入问题内容'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

const token = localStorage.getItem('token')
const toolbarConfig = {}
const editorConfig = {
  placeholder: '补充背景、现象、你已经尝试过的方法，以及你期望得到的结果。',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('imageFile', file)
        try {
          const res = await fetch('/api/upload/file', {
            method: 'POST',
            headers: { Authorization: `Bearer ${token}` },
            body: formData
          })
          const url = await res.text()
          if (url && url.startsWith('http')) {
            insertFn(url, '', '')
          } else {
            ElMessage.error('图片上传失败')
          }
        } catch {
          ElMessage.error('图片上传失败')
        }
      }
    }
  }
}

function syncSnapshot() {
  initialSnapshot.value = JSON.stringify({
    title: form.title,
    tagNames: [...form.tagNames],
    teacherNickNames: [...form.teacherNickNames],
    content: form.content
  })
}

function handleCreated(editor) {
  editorRef.value = editor
}

async function loadOptions() {
  try {
    const [tagRes, teacherRes] = await Promise.all([getTags(), getTeachers()])
    tags.value = tagRes.data || []
    teachers.value = teacherRes.data || []
  } catch (error) {
    ElMessage.error('加载提问配置失败')
  }
}

async function handleSubmit() {
  if (loading.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await createQuestion({
      title: form.title.trim(),
      content: form.content,
      tagNames: form.tagNames,
      teacherNickNames: form.teacherNickNames
    })
    if (res.data === '问题发布成功') {
      ElMessage.success('问题发布成功')
      syncSnapshot()
      router.push('/home')
    } else {
      ElMessage.error(res.data || '发布失败')
    }
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    loading.value = false
  }
}

function handleBeforeUnload(event) {
  if (!isDirty.value) return
  event.preventDefault()
  event.returnValue = ''
}

onBeforeRouteLeave(async () => {
  if (!isDirty.value) return true
  try {
    await ElMessageBox.confirm('当前问题还没有发布，确定离开吗？', '未保存提示', {
      confirmButtonText: '离开',
      cancelButtonText: '继续编辑',
      type: 'warning'
    })
    return true
  } catch (error) {
    return false
  }
})

onMounted(async () => {
  await loadOptions()
  syncSnapshot()
  window.addEventListener('beforeunload', handleBeforeUnload)
})

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
  window.removeEventListener('beforeunload', handleBeforeUnload)
})
</script>

<style scoped>
.create-question {
  max-width: 1160px;
  margin: 0 auto;
}

.create-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.8fr) minmax(280px, 0.9fr);
  gap: 24px;
}

.main-card,
.aside-card {
  padding: 28px;
}

.page-header {
  margin-bottom: 22px;
}

.page-header h2 {
  margin: 0;
  font-size: 28px;
  color: #34271e;
}

.page-header p {
  margin: 8px 0 0;
  color: #8c7a66;
}

.editor-shell {
  width: 100%;
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.editor-toolbar {
  border-bottom: 1px solid var(--color-border-light);
}

.editor-body {
  height: 500px;
  overflow: hidden;
  min-height: 0;
}

.editor-body :deep(.editor-content) {
  height: 100%;
}

.editor-body :deep([data-w-e-textarea]) {
  height: 100%;
}

.editor-body :deep(.w-e-text-container) {
  height: 100%;
}

.editor-body :deep(.w-e-scroll) {
  height: 100%;
}

.form-actions {
  display: flex;
  gap: 12px;
}

.aside-card h3 {
  margin: 0 0 14px;
  color: #34271e;
}

.tips-list {
  padding-left: 18px;
  margin: 0;
  color: #7d6754;
  line-height: 1.8;
}

.summary-panel {
  margin-top: 18px;
  padding: 18px;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(255, 248, 239, 0.95), rgba(249, 240, 227, 0.98));
}

.summary-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #634f3f;
}

.summary-row + .summary-row {
  margin-top: 10px;
}

.selected-group {
  margin-top: 20px;
}

.selected-title {
  margin-bottom: 10px;
  font-weight: 700;
  color: #4f3d2f;
}

.chip-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.selected-empty {
  color: #9a8b7c;
  line-height: 1.6;
}

@media (max-width: 900px) {
  .create-grid {
    grid-template-columns: 1fr;
  }
}
</style>
