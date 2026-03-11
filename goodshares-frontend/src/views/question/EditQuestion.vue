<template>
  <div class="edit-question">
    <div class="card">
      <div class="page-header">
        <div>
          <h2>编辑问题</h2>
          <p>修改问题的标题、标签和内容。</p>
        </div>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" size="large">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入问题标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="标签" prop="tagNames">
          <el-select v-model="form.tagNames" multiple filterable placeholder="选择标签" style="width: 100%;">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <div class="editor-shell">
            <Toolbar class="editor-toolbar" :editor="editorRef" :default-config="toolbarConfig" />
            <div class="editor-body">
              <Editor class="editor-content" v-model="form.content" :default-config="editorConfig"
                @onCreated="handleCreated" />
            </div>
          </div>
        </el-form-item>
        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" :loading="loading" @click="handleSubmit">保存修改</el-button>
            <el-button @click="$router.back()">取消</el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, shallowRef, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { getQuestionById, updateQuestion } from '../../api/question'
import { getTags } from '../../api/tag'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const tags = ref([])
const editorRef = shallowRef()

const form = reactive({
  title: '',
  tagNames: [],
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入问题标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入问题内容', trigger: 'blur' }]
}

const token = localStorage.getItem('token')
const toolbarConfig = {}
const editorConfig = {
  placeholder: '请输入问题内容...',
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

function handleCreated(editor) {
  editorRef.value = editor
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
})

onMounted(async () => {
  const id = route.params.id
  try {
    const [qRes, tagRes] = await Promise.all([getQuestionById(id), getTags()])
    const question = qRes.data
    form.title = question.title
    form.content = question.content
    form.tagNames = question.tagNames ? question.tagNames.split(',').map(t => t.trim()) : []
    tags.value = tagRes.data || []
  } catch (e) {
    ElMessage.error('加载问题失败')
  }
})

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = {
      title: form.title,
      content: form.content,
      tagNames: form.tagNames
    }
    const res = await updateQuestion(route.params.id, data)
    if (res.data === '修改成功') {
      ElMessage.success('修改成功')
      router.push(`/question/detail/${route.params.id}`)
      return
    }
    if (res.data === '问题发布成功') {
      ElMessage.success('修改成功')
      router.push(`/question/detail/${route.params.id}`)
    } else {
      ElMessage.error(res.data || '修改失败')
    }
  } catch (e) {
    ElMessage.error('修改失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.edit-question {
  max-width: 900px;
  margin: 0 auto;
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
  height: 400px;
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
</style>
