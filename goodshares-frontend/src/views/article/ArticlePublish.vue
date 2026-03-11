<template>
  <div class="publish-article-container">
    <div class="publish-header">
      <h2>发布技术专栏</h2>
      <el-button type="primary" :loading="submitting" @click="handlePublish" round>
        <el-icon><Position /></el-icon> 确认发布
      </el-button>
    </div>

    <div class="publish-content">
      <!-- 基础信息表单 -->
      <div class="basic-info-card">
        <el-form :model="articleForm" :rules="rules" ref="formRef" label-position="top">
          <el-form-item label="文章标题" prop="title">
            <el-input 
              v-model="articleForm.title" 
              placeholder="请输入引人注目的标题 (5-100字)"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="封面海报 (可选)">
            <el-upload
              class="cover-uploader"
              action="/api/upload"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <img v-if="articleForm.coverImage" :src="articleForm.coverImage" class="cover-preview" />
              <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="upload-tip">建议尺寸比例 16:9 或 4:3，支持 jpg/png/webp，不超过 5MB</div>
          </el-form-item>
        </el-form>
      </div>

      <!-- 富文本编辑器 -->
      <div class="editor-wrap">
        <Toolbar
          class="editor-toolbar"
          :editor="editorRef"
          :default-config="toolbarConfig"
        />
        <div class="editor-body">
          <Editor
            class="editor-content"
            v-model="articleForm.content"
            :default-config="editorConfig"
            @onCreated="handleCreated"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { publishArticle } from '@/api/article.js'

const router = useRouter()
const submitting = ref(false)
const formRef = ref(null)

// 鉴权头部，供 el-upload 用
const token = localStorage.getItem('token') || ''
const uploadHeaders = { Authorization: token ? `Bearer ${token}` : '' }

const articleForm = reactive({
  title: '',
  coverImage: '',
  content: ''
})

const rules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 5, max: 100, message: '长度在 5 到 100 个字之间', trigger: 'blur' }
  ]
}

// =================== WangEditor 配置 ===================
const editorRef = shallowRef()
const toolbarConfig = {
  excludeKeys: ['group-video'] // 暂不考虑视频插入
}
const editorConfig = {
  placeholder: '在这里开始撰写您的技术干货...',
  MENU_CONF: {
    uploadImage: {
      server: '/api/upload',
      fieldName: 'file',
      maxFileSize: 5 * 1024 * 1024,
      headers: uploadHeaders,
      customInsert(res, insertFn) {
        // 与既有逻辑一致
        if (res.code === '200' && res.data) {
          insertFn(res.data)
        } else {
          ElMessage.error(res.msg || '图片上传失败')
        }
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) {
    editor.destroy()
  }
})

// =================== 封面图逻辑 ===================
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (res) => {
  if (res.code === '200' && res.data) {
    articleForm.coverImage = res.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(res.msg || '上传失败')
  }
}

// =================== 提交流程 ===================
const handlePublish = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!articleForm.content || articleForm.content.trim() === '<p><br></p>') {
        ElMessage.warning('文章内容不能为空')
        return
      }
      
      submitting.value = true
      try {
        const res = await publishArticle(articleForm)
        if (res.data && res.data.code === '200') {
          ElMessage.success('专栏发布成功！')
          router.replace('/articles')
        } else {
          ElMessage.error(res.data?.msg || '发布失败')
        }
      } catch (error) {
        ElMessage.error('网络请求失败')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.publish-article-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.publish-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.basic-info-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.cover-uploader {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 280px;
  height: 157.5px; /* 近似 16:9 */
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: var(--el-fill-color-light);
}

.cover-uploader:hover {
  border-color: var(--el-color-primary);
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.upload-tip {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
  margin-top: 8px;
}

.editor-wrap {
  border: 1px solid #ccc;
  z-index: 100;
  border-radius: 8px;
  overflow: hidden;
  background-color: #fff;
}

.editor-toolbar {
  border-bottom: 1px solid #ccc;
  background-color: #fafafa;
}

.editor-body {
  height: 600px;
}
.editor-content {
  height: 100%;
  overflow-y: hidden;
}
</style>
