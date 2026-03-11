<template>
  <div v-if="questionLoadFailed" class="detail-failed">
    <div class="card detail-error-card">
      <el-empty description="问题详情加载失败" />
      <el-button type="primary" @click="loadData">重新加载</el-button>
    </div>
  </div>

  <div v-else class="detail-container">
    <div class="detail-main">
      <div v-if="question" class="card question-card">
        <div class="question-header">
          <div class="question-top">
            <div class="title-block">
              <h2 class="question-title">{{ question.title }}</h2>
              <div class="question-meta">
                <button v-if="question.userId" type="button" class="meta-button" @click="goToUser(question.userId)">
                  {{ question.userNickName }}
                </button>
                <span class="meta-divider">·</span>
                <span>{{ formatTime(question.createtime) }}</span>
              </div>
            </div>

            <div class="question-status-col">
              <button type="button" class="status-button" @click="goToStatus(question.status)">
                <span class="status-tag" :class="statusClass(question.status)">{{ statusText(question.status) }}</span>
              </button>
              <div class="question-views">
                <el-icon><View /></el-icon>
                <span>{{ question.pageViews || 0 }} 浏览</span>
              </div>
            </div>
          </div>

          <div class="question-tags">
            <el-tag
              v-for="tag in question.tags || []"
              :key="tag.id"
              class="tag-chip"
              effect="plain"
              round
              @click="goToTag(tag.name)"
            >
              {{ tag.name }}
            </el-tag>
          </div>
        </div>

        <div class="question-content" @click="handleContentImageZoom" v-html="question.content"></div>

        <div class="question-toolbar">
          <div class="toolbar-left">
            <button
              class="action-pill"
              :class="{ active: question.likedByCurrentUser }"
              @click="toggleQuestionLike"
            >
              <el-icon><Pointer /></el-icon>
              <span>点赞 {{ question.likeCount || 0 }}</span>
            </button>

            <button
              class="action-pill"
              :class="{ active: question.collectedByCurrentUser }"
              @click="toggleCollection"
            >
              <el-icon><Star /></el-icon>
              <span>收藏 {{ question.collectCount || 0 }}</span>
            </button>

            <button
              v-if="canFollowAuthor"
              class="action-pill"
              :class="{ active: authorFollowed }"
              @click="toggleAuthorFollow"
            >
              <el-icon><Connection /></el-icon>
              <span>{{ authorFollowed ? '已关注' : '关注作者' }}</span>
            </button>
            <button
              v-if="canReportUser(question.userId)"
              class="action-pill"
              @click="openReportDialog('QUESTION', question.id, question.title)"
            >
              <el-icon><Warning /></el-icon>
              <span>举报</span>
            </button>
          </div>

          <div v-if="isOwner" class="toolbar-right">
            <el-button size="small" round @click="router.push(`/question/edit/${question.id}`)">
              <el-icon><EditPen /></el-icon> 编辑
            </el-button>
            <el-popconfirm title="确定要删除这个问题吗？" @confirm="handleDeleteQuestion">
              <template #reference>
                <el-button size="small" round type="danger" plain>
                  <el-icon><Delete /></el-icon> 删除
                </el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </div>

      <div v-else class="card detail-loading-card" v-loading="questionLoading"></div>

      <template v-if="question">
        <div class="card answers-section" v-loading="answersLoading && answers.length > 0">
          <div class="section-head">
            <h3>回答 <span class="answer-count">{{ answers.length }}</span></h3>
          </div>

          <div v-if="answersLoadFailed" class="answers-error">
            <span>回答列表加载失败，请稍后重试。</span>
            <el-button link type="primary" @click="loadAnswers(question.id)">重新加载</el-button>
          </div>

          <template v-else-if="answers.length">
            <div
              v-for="answer in answers"
              :id="`answer-${answer.id}`"
              :key="answer.id"
              class="answer-item"
              :class="{ highlighted: highlightedAnswerId === String(answer.id), accepted: answer.acceptStatus === 1 }"
            >
              <div class="answer-header">
                <div class="answer-author">
                  <div class="author-avatar">
                    <el-avatar v-if="answer.userAvatarUrl" :src="answer.userAvatarUrl" :size="32" icon="UserFilled" />
                    <el-avatar v-else :size="32">{{ (answer.userNickName || '?').charAt(0) }}</el-avatar>
                  </div>
                  <div class="author-info">
                    <button class="author-button" @click="goToUser(answer.userId)">
                      {{ answer.userNickName }}
                    </button>
                    <span class="text-muted">{{ formatTime(answer.createtime) }}</span>
                  </div>
                </div>

                <div v-if="answer.acceptStatus === 1" class="accepted-badge">
                  <el-icon><Select /></el-icon> 已采纳
                </div>
              </div>

              <div class="answer-content" @click="handleContentImageZoom" v-html="answer.content"></div>

              <div class="answer-toolbar">
                <div class="answer-toolbar-left">
                  <button
                    class="action-pill sm"
                    :class="{ active: answer.likedByCurrentUser }"
                    @click="toggleAnswerLike(answer)"
                  >
                    <el-icon><Pointer /></el-icon>
                    <span>{{ answer.likeCount || 0 }}</span>
                  </button>
                  <button class="action-pill sm" @click="toggleCommentForm(answer.id)">
                    <el-icon><ChatDotRound /></el-icon>
                    <span>评论</span>
                  </button>
                </div>
                <div class="answer-toolbar-right">
                  <el-button
                    v-if="canReportUser(answer.userId)"
                    size="small"
                    type="danger"
                    plain
                    round
                    @click="openReportDialog('ANSWER', answer.id, 'Answer')"
                  >
                    <el-icon><Warning /></el-icon> 举报
                  </el-button>
                  <el-button
                    v-if="isOwner && answer.acceptStatus !== 1 && question.status !== 2"
                    size="small"
                    type="success"
                    round
                    @click="handleAccept(answer.id)"
                  >
                    <el-icon><Select /></el-icon> 采纳
                  </el-button>
                </div>
              </div>

              <div class="comments-section">
                <div v-if="answer.comments?.length" class="comments-list">
                  <div
                    v-for="comment in answer.comments"
                    :id="`comment-${comment.id}`"
                    :key="comment.id"
                    class="comment-item"
                    :class="{ highlighted: highlightedCommentId === String(comment.id) }"
                  >
                    <div class="comment-header">
                      <button class="author-button" @click="goToUser(comment.userId)">
                        {{ comment.userNickName }}
                      </button>
                      <span class="text-muted">{{ formatTime(comment.createtime) }}</span>
                      <el-button
                        v-if="canReportUser(comment.userId)"
                        link
                        type="danger"
                          size="small"
                          @click="openReportDialog('COMMENT', comment.id, 'Comment')"
                        >
                          举报
                        </el-button>
                      <span v-if="comment.userId === authStore.user?.id" class="comment-actions-inline">
                        <el-button link type="primary" size="small" @click="startEditComment(comment)">编辑</el-button>
                        <el-popconfirm title="确定要删除这条评论吗？" @confirm="handleDeleteComment(comment.id)">
                          <template #reference>
                            <el-button link type="danger" size="small">删除</el-button>
                          </template>
                        </el-popconfirm>
                      </span>
                    </div>

                    <div v-if="editingCommentId !== comment.id" class="comment-text">{{ comment.content }}</div>
                    <div v-else class="edit-comment-form">
                      <el-input v-model="editCommentContent" type="textarea" :rows="2" size="small" />
                      <div class="edit-comment-actions">
                        <el-button size="small" @click="cancelEditComment">取消</el-button>
                        <el-button size="small" type="primary" @click="handleUpdateComment(comment.id, answer.id)">
                          保存
                        </el-button>
                      </div>
                    </div>
                  </div>
                </div>

                <div v-if="showCommentForm[answer.id]" class="add-comment">
                  <el-input
                    v-model="commentForms[answer.id]"
                    type="textarea"
                    :rows="2"
                    placeholder="写下你的评论"
                    size="small"
                  />
                  <div class="add-comment-actions">
                    <el-button size="small" round @click="showCommentForm[answer.id] = false">取消</el-button>
                    <el-button size="small" round type="primary" @click="handleAddComment(answer.id)">提交评论</el-button>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <div v-else-if="answersLoading" class="empty-text">正在加载回答...</div>
          <div v-else class="empty-text">暂时还没有回答</div>
        </div>

        <div class="card add-answer-section">
          <h3>写回答</h3>
          <div class="editor-wrap">
            <Toolbar class="editor-toolbar" :editor="editorRef" :default-config="toolbarConfig" />
            <div class="editor-body">
              <Editor
                class="editor-content"
                v-model="answerContent"
                :default-config="editorConfig"
                @onCreated="handleCreated"
              />
            </div>
          </div>
          <el-button type="primary" class="submit-answer" :loading="submitting" @click="handleAddAnswer">
            提交回答
          </el-button>
        </div>
      </template>
    </div>

    <div v-if="question" class="detail-sidebar">
      <UserInfoCard />
      <HotQuestions />
    </div>

    <ReportDialog
      v-model="reportDialogVisible"
      :target-type="reportTargetType"
      :target-id="reportTargetId"
      :target-label="reportTargetLabel"
    />
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, shallowRef, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Connection, Delete, EditPen, Pointer, Select, Star, View, Warning } from '@element-plus/icons-vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { useAuthStore } from '../../stores/auth'
import { collectQuestion, uncollectQuestion } from '../../api/collection'
import { getFollowStats, followUser, unfollowUser } from '../../api/follow'
import { getQuestionById, deleteQuestion, likeQuestion, unlikeQuestion } from '../../api/question'
import { getQuestionAnswers, addAnswer, acceptAnswer, likeAnswer, unlikeAnswer } from '../../api/answer'
import { postComment, deleteComment, updateComment } from '../../api/comment'
import { markNoticeRead } from '../../api/notice'
import { useNoticeStore } from '../../stores/notice'
import { emitUserStatsChanged } from '../../utils/userEvents'
import { openImageViewer } from '../../utils/useImageViewer'
import UserInfoCard from '../../components/common/UserInfoCard.vue'
import HotQuestions from '../../components/common/HotQuestions.vue'
import ReportDialog from '../../components/common/ReportDialog.vue'

const route = useRoute()
const router = useRouter()
const noticeStore = useNoticeStore()
const authStore = useAuthStore()

const question = ref(null)
const answers = ref([])
const questionLoading = ref(false)
const answersLoading = ref(false)
const questionLoadFailed = ref(false)
const answersLoadFailed = ref(false)
const submitting = ref(false)
const answerContent = ref('')
const commentForms = reactive({})
const showCommentForm = reactive({})
const editingCommentId = ref(null)
const editCommentContent = ref('')
const isOwner = ref(false)
const authorFollowed = ref(false)
const highlightedAnswerId = ref('')
const highlightedCommentId = ref('')
const editorRef = shallowRef()
const reportDialogVisible = ref(false)
const reportTargetType = ref('')
const reportTargetId = ref(null)
const reportTargetLabel = ref('')

const canFollowAuthor = computed(() => question.value?.userId && question.value.userId !== authStore.user?.id)
const isLoggedIn = computed(() => !!authStore.user?.id)

const token = localStorage.getItem('token')
const toolbarConfig = {}
const editorConfig = {
  placeholder: '写下你的回答...',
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

function formatTime(time) {
  if (!time) return ''
  return String(time).replace('T', ' ').slice(0, 16)
}

function goToUser(userId) {
  if (!userId) return
  router.push(`/user/${userId}`)
}

function goToTag(tagName) {
  router.push(`/tag/${encodeURIComponent(tagName)}`)
}

function goToStatus(status) {
  router.push(`/status/${status}`)
}

function canReportUser(userId) {
  return isLoggedIn.value && userId && userId !== authStore.user?.id
}

function openReportDialog(targetType, targetId, targetLabel) {
  reportTargetType.value = targetType
  reportTargetId.value = targetId
  reportTargetLabel.value = targetLabel
  reportDialogVisible.value = true
}

function statusText(status) {
  const map = { 0: '待解决', 1: '处理中', 2: '已解决' }
  return map[status] || '未知'
}

function statusClass(status) {
  const map = { 0: 'status-posted', 1: 'status-solving', 2: 'status-solved' }
  return map[status] || ''
}

function handleContentImageZoom(event) {
  const target = event.target
  if (!(target instanceof HTMLImageElement) || !target.src) return

  const container = event.currentTarget
  if (!(container instanceof HTMLElement)) return

  const images = Array.from(container.querySelectorAll('img'))
    .map(img => img.getAttribute('src') || '')
    .filter(Boolean)
  const currentIndex = images.findIndex(src => src === target.currentSrc || src === target.src)
  openImageViewer(images, currentIndex >= 0 ? currentIndex : 0)
}

function handleImageZoom(event) {
  const target = event.target
  if (!(target instanceof HTMLImageElement) || !target.src) return

  // 收集当前容器内所有图片
  const container = event.currentTarget
  const allImages = Array.from(container.querySelectorAll('img')).filter(i => i.src)
  let currentIndex = allImages.indexOf(target)
  if (currentIndex < 0) currentIndex = 0

  let scale = 1, translateX = 0, translateY = 0
  let isDragging = false, dragStartX = 0, dragStartY = 0
  let lastTranslateX = 0, lastTranslateY = 0

  // --- 构建 overlay ---
  const overlay = document.createElement('div')
  overlay.style.cssText = `
    position: fixed; inset: 0; z-index: 9999;
    background: rgba(0,0,0,0.82);
    display: flex; align-items: center; justify-content: center;
    cursor: grab; animation: fadeIn 0.2s ease; overflow: hidden;
  `

  const img = document.createElement('img')
  img.draggable = false
  img.style.cssText = `
    max-width: 90vw; max-height: 88vh; border-radius: 10px;
    box-shadow: 0 16px 48px rgba(0,0,0,0.5); object-fit: contain;
    transition: transform 0.15s ease, opacity 0.2s ease;
    user-select: none; -webkit-user-drag: none;
  `

  // 底部信息条
  const bottomBar = document.createElement('div')
  bottomBar.style.cssText = `
    position: absolute; bottom: 20px; left: 50%; transform: translateX(-50%);
    display: flex; align-items: center; gap: 16px;
    padding: 6px 18px; border-radius: 24px;
    background: rgba(0,0,0,0.55); color: #fff; font-size: 13px;
    pointer-events: none; user-select: none;
  `
  const counterEl = document.createElement('span')
  const scaleEl = document.createElement('span')
  scaleEl.style.opacity = '0.7'
  bottomBar.appendChild(counterEl)
  bottomBar.appendChild(scaleEl)

  // 导航按钮样式
  const btnCss = `
    position: absolute; top: 50%; transform: translateY(-50%);
    width: 44px; height: 44px; border-radius: 50%;
    border: none; background: rgba(255,255,255,0.15);
    color: #fff; font-size: 22px; cursor: pointer;
    display: flex; align-items: center; justify-content: center;
    backdrop-filter: blur(8px); transition: background 0.2s;
  `
  const prevBtn = document.createElement('button')
  prevBtn.innerHTML = '&#8249;'
  prevBtn.style.cssText = btnCss + 'left: 16px;'
  const nextBtn = document.createElement('button')
  nextBtn.innerHTML = '&#8250;'
  nextBtn.style.cssText = btnCss + 'right: 16px;'

  // 关闭按钮
  const closeBtn = document.createElement('button')
  closeBtn.innerHTML = '&times;'
  closeBtn.style.cssText = `
    position: absolute; top: 16px; right: 16px;
    width: 36px; height: 36px; border-radius: 50%;
    border: none; background: rgba(255,255,255,0.15);
    color: #fff; font-size: 20px; cursor: pointer;
    display: flex; align-items: center; justify-content: center;
    backdrop-filter: blur(8px); transition: background 0.2s;
  `

  overlay.appendChild(img)
  overlay.appendChild(bottomBar)
  overlay.appendChild(closeBtn)
  if (allImages.length > 1) {
    overlay.appendChild(prevBtn)
    overlay.appendChild(nextBtn)
  }

  function resetTransform() {
    scale = 1; translateX = 0; translateY = 0
    img.style.transform = 'translate(0,0) scale(1)'
  }

  function showImage(index) {
    currentIndex = (index + allImages.length) % allImages.length
    resetTransform()
    img.style.opacity = '0'
    img.src = allImages[currentIndex].src
    requestAnimationFrame(() => { img.style.opacity = '1' })
    updateInfo()
  }

  function updateInfo() {
    counterEl.textContent = allImages.length > 1
      ? `${currentIndex + 1} / ${allImages.length}`
      : ''
    scaleEl.textContent = scale !== 1 ? `${Math.round(scale * 100)}%` : ''
  }

  function applyTransform(smooth) {
    img.style.transition = smooth ? 'transform 0.15s ease, opacity 0.2s ease' : 'none'
    img.style.transform = `translate(${translateX}px, ${translateY}px) scale(${scale})`
    updateInfo()
  }

  // --- 事件绑定 ---

  // 上一张 / 下一张
  prevBtn.addEventListener('click', (e) => { e.stopPropagation(); showImage(currentIndex - 1) })
  nextBtn.addEventListener('click', (e) => { e.stopPropagation(); showImage(currentIndex + 1) })
  prevBtn.addEventListener('mouseenter', () => { prevBtn.style.background = 'rgba(255,255,255,0.3)' })
  prevBtn.addEventListener('mouseleave', () => { prevBtn.style.background = 'rgba(255,255,255,0.15)' })
  nextBtn.addEventListener('mouseenter', () => { nextBtn.style.background = 'rgba(255,255,255,0.3)' })
  nextBtn.addEventListener('mouseleave', () => { nextBtn.style.background = 'rgba(255,255,255,0.15)' })
  closeBtn.addEventListener('mouseenter', () => { closeBtn.style.background = 'rgba(255,255,255,0.3)' })
  closeBtn.addEventListener('mouseleave', () => { closeBtn.style.background = 'rgba(255,255,255,0.15)' })
  closeBtn.addEventListener('click', (e) => { e.stopPropagation(); closeOverlay() })

  // 滚轮缩放
  overlay.addEventListener('wheel', (e) => {
    e.preventDefault()
    const delta = e.deltaY > 0 ? 0.9 : 1.1
    const newScale = Math.min(5, Math.max(0.5, scale * delta))
    const ratio = newScale / scale
    const cx = window.innerWidth / 2
    const cy = window.innerHeight / 2
    translateX = e.clientX - (e.clientX - cx - translateX) * ratio - cx
    translateY = e.clientY - (e.clientY - cy - translateY) * ratio - cy
    scale = newScale
    applyTransform(true)
  }, { passive: false })

  // 拖拽平移
  overlay.addEventListener('mousedown', (e) => {
    if (e.button !== 0 || e.target === prevBtn || e.target === nextBtn || e.target === closeBtn) return
    isDragging = true
    dragStartX = e.clientX; dragStartY = e.clientY
    lastTranslateX = translateX; lastTranslateY = translateY
    overlay.style.cursor = 'grabbing'
    e.preventDefault()
  })
  overlay.addEventListener('mousemove', (e) => {
    if (!isDragging) return
    translateX = lastTranslateX + (e.clientX - dragStartX)
    translateY = lastTranslateY + (e.clientY - dragStartY)
    applyTransform(false)
  })
  overlay.addEventListener('mouseup', (e) => {
    if (!isDragging) return
    isDragging = false
    overlay.style.cursor = 'grab'
    const dist = Math.abs(e.clientX - dragStartX) + Math.abs(e.clientY - dragStartY)
    if (dist < 5 && Math.abs(scale - 1) < 0.01 && translateX === 0 && translateY === 0) {
      closeOverlay()
    }
  })

  // 双击重置
  overlay.addEventListener('dblclick', (e) => {
    e.preventDefault()
    resetTransform()
    img.style.transition = 'transform 0.2s ease'
    updateInfo()
  })

  function closeOverlay() {
    overlay.style.opacity = '0'
    overlay.style.transition = 'opacity 0.2s ease'
    document.removeEventListener('keydown', onKey)
    setTimeout(() => overlay.remove(), 200)
  }

  const onKey = (e) => {
    if (e.key === 'Escape') closeOverlay()
    if (e.key === 'ArrowLeft' && allImages.length > 1) showImage(currentIndex - 1)
    if (e.key === 'ArrowRight' && allImages.length > 1) showImage(currentIndex + 1)
  }
  document.addEventListener('keydown', onKey)

  showImage(currentIndex)
  document.body.appendChild(overlay)
}

function toggleCommentForm(answerId) {
  showCommentForm[answerId] = !showCommentForm[answerId]
}

function startEditComment(comment) {
  editingCommentId.value = comment.id
  editCommentContent.value = comment.content
}

function cancelEditComment() {
  editingCommentId.value = null
  editCommentContent.value = ''
}

async function loadAuthorFollowState() {
  if (!canFollowAuthor.value) {
    authorFollowed.value = false
    return
  }
  try {
    const res = await getFollowStats(question.value.userId)
    authorFollowed.value = !!res.data?.followedByCurrentUser
  } catch (error) {
    authorFollowed.value = false
  }
}

async function ensureNoticeRead() {
  const noticeId = route.query.noticeId
  if (!noticeId) return
  try {
    await markNoticeRead(noticeId)
    noticeStore.applyNoticeRead(Number(noticeId))
  } catch (error) {
    // Ignore notice mark failures.
  }
}

function resetPageState() {
  question.value = null
  answers.value = []
  questionLoadFailed.value = false
  answersLoadFailed.value = false
  isOwner.value = false
  authorFollowed.value = false
  highlightedAnswerId.value = ''
  highlightedCommentId.value = ''
}

async function loadQuestionDetail(id) {
  questionLoading.value = true
  questionLoadFailed.value = false
  try {
    const res = await getQuestionById(id)
    const data = res.data || null
    if (!data?.id) {
      throw new Error('invalid question')
    }
    question.value = data
    isOwner.value = question.value.userId === authStore.user?.id
    await loadAuthorFollowState()
    await ensureNoticeRead()
  } catch (error) {
    question.value = null
    questionLoadFailed.value = true
    ElMessage.error('加载问题详情失败')
  } finally {
    questionLoading.value = false
  }
}

async function loadAnswers(id = route.params.id) {
  answersLoading.value = true
  answersLoadFailed.value = false
  try {
    const res = await getQuestionAnswers(id)
    answers.value = Array.isArray(res.data) ? res.data : []
    await nextTick()
    highlightTargets()
  } catch (error) {
    answers.value = []
    answersLoadFailed.value = true
    ElMessage.error('加载回答失败')
  } finally {
    answersLoading.value = false
  }
}

async function refreshQuestion() {
  if (!question.value?.id) return
  await loadQuestionDetail(question.value.id)
}

async function refreshAnswers() {
  if (!question.value?.id) return
  await loadAnswers(question.value.id)
}

async function loadData() {
  resetPageState()
  const id = route.params.id
  await loadQuestionDetail(id)
  if (question.value?.id) {
    await loadAnswers(question.value.id)
  }
}

function highlightTargets() {
  highlightedAnswerId.value = route.query.answerId ? String(route.query.answerId) : ''
  highlightedCommentId.value = route.query.commentId ? String(route.query.commentId) : ''
  const targetId = highlightedCommentId.value
    ? `comment-${highlightedCommentId.value}`
    : highlightedAnswerId.value
      ? `answer-${highlightedAnswerId.value}`
      : ''

  if (!targetId) return
  const target = document.getElementById(targetId)
  if (target) {
    target.scrollIntoView({ behavior: 'smooth', block: 'center' })
  }
}

async function handleDeleteQuestion() {
  try {
    await deleteQuestion(question.value.id)
    ElMessage.success('删除成功')
    router.push('/home')
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

async function handleAccept(answerId) {
  try {
    const res = await acceptAnswer(answerId)
    if (res.data === '采纳成功') {
      ElMessage.success('采纳成功')
      await refreshQuestion()
      await refreshAnswers()
    } else {
      ElMessage.error(res.data || '采纳失败')
    }
  } catch (error) {
    ElMessage.error('采纳失败')
  }
}

async function handleAddAnswer() {
  const plain = answerContent.value.replace(/<[^>]+>/g, ' ').replace(/&nbsp;/g, ' ').replace(/\s+/g, ' ').trim()
  if (!plain) {
    ElMessage.warning('请输入回答内容')
    return
  }

  submitting.value = true
  try {
    await addAnswer({
      content: answerContent.value,
      questionId: question.value.id
    })
    ElMessage.success('回答成功')
    answerContent.value = ''
    await refreshQuestion()
    await refreshAnswers()
  } catch (error) {
    ElMessage.error('回答失败')
  } finally {
    submitting.value = false
  }
}

async function handleAddComment(answerId) {
  const content = (commentForms[answerId] || '').trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }
  try {
    await postComment({ content, answerId })
    ElMessage.success('评论成功')
    commentForms[answerId] = ''
    showCommentForm[answerId] = false
    await refreshAnswers()
  } catch (error) {
    ElMessage.error('评论失败')
  }
}

async function handleDeleteComment(commentId) {
  try {
    const res = await deleteComment(commentId)
    if (res.data === '删除成功') {
      ElMessage.success('删除成功')
      await refreshAnswers()
    } else {
      ElMessage.error(res.data || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

async function handleUpdateComment(commentId, answerId) {
  const content = editCommentContent.value.trim()
  if (!content) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  try {
    await updateComment(commentId, { content, answerId })
    ElMessage.success('修改成功')
    cancelEditComment()
    await refreshAnswers()
  } catch (error) {
    ElMessage.error('修改失败')
  }
}

async function toggleQuestionLike() {
  try {
    if (question.value.likedByCurrentUser) {
      const res = await unlikeQuestion(question.value.id)
      question.value.likedByCurrentUser = false
      question.value.likeCount = res.data || 0
    } else {
      const res = await likeQuestion(question.value.id)
      question.value.likedByCurrentUser = true
      question.value.likeCount = res.data || 0
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function toggleCollection() {
  try {
    if (question.value.collectedByCurrentUser) {
      const res = await uncollectQuestion(question.value.id)
      question.value.collectedByCurrentUser = false
      question.value.collectCount = res.data || 0
      ElMessage.success('已取消收藏')
    } else {
      const res = await collectQuestion(question.value.id)
      question.value.collectedByCurrentUser = true
      question.value.collectCount = res.data || 0
      ElMessage.success('收藏成功')
    }
    emitUserStatsChanged()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function toggleAuthorFollow() {
  if (!canFollowAuthor.value) return
  try {
    if (authorFollowed.value) {
      await unfollowUser(question.value.userId)
      authorFollowed.value = false
      ElMessage.success('已取消关注')
    } else {
      await followUser(question.value.userId)
      authorFollowed.value = true
      ElMessage.success('关注成功')
    }
    emitUserStatsChanged()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function toggleAnswerLike(answer) {
  try {
    if (answer.likedByCurrentUser) {
      const res = await unlikeAnswer(answer.id)
      answer.likedByCurrentUser = false
      answer.likeCount = res.data || 0
    } else {
      const res = await likeAnswer(answer.id)
      answer.likedByCurrentUser = true
      answer.likeCount = res.data || 0
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

watch(() => route.params.id, loadData)
watch(
  () => [route.query.answerId, route.query.commentId],
  async () => {
    await nextTick()
    highlightTargets()
  }
)

onMounted(loadData)

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
})
</script>

<style scoped>
.detail-container {
  display: flex;
  gap: 24px;
}

.detail-failed {
  max-width: 720px;
  margin: 0 auto;
}

.detail-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-error-card,
.detail-loading-card,
.question-card,
.answers-section,
.add-answer-section {
  padding: 28px;
}

.detail-loading-card {
  min-height: 280px;
}

.question-top {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.title-block {
  min-width: 0;
  flex: 1;
}

.question-title {
  margin: 0;
  font-size: 28px;
  color: #2f241b;
}

.question-meta,
.answer-author,
.comment-header {
  display: flex;
  align-items: center;
}

.question-meta {
  display: flex;
  align-items: center;
  margin-top: 12px;
  gap: 8px;
  flex-wrap: wrap;
  color: var(--color-text-muted);
  font-size: 14px;
}

.meta-divider {
  color: var(--color-border-light);
  font-weight: 700;
}

.question-status-col {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  flex-shrink: 0;
}

.question-views {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--color-text-muted);
  font-size: 13px;
  white-space: nowrap;
}

.question-tags {
  margin-top: 16px;
  gap: 8px;
  flex-wrap: wrap;
  display: flex;
  align-items: center;
}

.tag-chip {
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.tag-chip:hover {
  transform: translateY(-1px);
}

.meta-button,
.status-button,
.author-button {
  border: none;
  background: transparent;
  padding: 0;
  cursor: pointer;
}

.meta-button,
.author-button {
  color: var(--color-text-link);
}

.meta-button:hover,
.author-button:hover {
  color: var(--color-primary-dark);
}
.question-content,
.answer-content {
  margin-top: 20px;
  line-height: 1.85;
  color: var(--color-text);
}

/* ---- Question Toolbar (below content) ---- */
.question-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px solid var(--color-border-light);
  flex-wrap: wrap;
}

.toolbar-left,
.toolbar-right,
.answer-toolbar-left,
.answer-toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

/* ---- Action Pill Buttons ---- */
.action-pill {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 12px;
  border-radius: var(--radius-full);
  border: 1px solid var(--color-border-light);
  background: var(--color-bg-card);
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-fast);
  font-family: inherit;
}

.action-pill:hover {
  background: var(--color-bg-warm);
  border-color: var(--color-primary-light);
  color: var(--color-primary);
}

.action-pill.active {
  background: rgba(182, 100, 35, 0.08);
  border-color: var(--color-primary);
  color: var(--color-primary);
  font-weight: 600;
}

.action-pill.sm {
  padding: 4px 10px;
  font-size: 12px;
  gap: 4px;
}

.question-content :deep(img),
.answer-content :deep(img) {
  max-width: 100%;
  height: auto;
  cursor: zoom-in;
  border-radius: var(--radius-sm);
  transition: opacity var(--transition-fast);
}

.question-content :deep(img:hover),
.answer-content :deep(img:hover) {
  opacity: 0.85;
}

/* 图片弹窗动画 */
@keyframes fadeIn {
  from { opacity: 0 }
  to { opacity: 1 }
}

@keyframes scaleIn {
  from { transform: scale(0.85); opacity: 0 }
  to { transform: scale(1); opacity: 1 }
}

.section-head {
  margin-bottom: 10px;
}

.section-head h3,
.add-answer-section h3 {
  margin: 0;
}

.answers-error {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #fff4e8;
  color: #7a5638;
}

.answer-item {
  padding: 22px 0;
  border-bottom: 1px solid var(--color-border-light);
  transition: background var(--transition-base);
}

.answer-item:last-child {
  border-bottom: none;
}

.answer-item.accepted {
  position: relative;
}

.answer-item.accepted::before {
  content: '';
  position: absolute;
  left: -28px;
  top: 22px;
  bottom: 22px;
  width: 3px;
  border-radius: var(--radius-full);
  background: linear-gradient(180deg, #52c41a, #3d9b16);
}

.answer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.answer-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary-light), var(--color-primary));
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.author-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  align-items: flex-start;
}

.accepted-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: var(--radius-full);
  background: linear-gradient(135deg, #f0fae5, #dff5d0);
  color: #3d9b16;
  font-size: 13px;
  font-weight: 600;
}

.answer-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px dashed var(--color-border);
}

.answer-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 24px;
  padding: 0 7px;
  border-radius: var(--radius-full);
  background: var(--color-primary-bg);
  color: var(--color-primary);
  font-size: 14px;
  font-weight: 600;
  margin-left: 6px;
}

.comments-section {
  margin-top: 16px;
}

.comments-list {
  padding: 14px 16px;
  border-radius: var(--radius-md);
  background: var(--color-bg-warm);
  border: 1px solid var(--color-border);
}

.comment-header {
  gap: 8px;
}

.comment-item {
  padding: 10px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-actions-inline {
  margin-left: auto;
}

.comment-text {
  margin-top: 6px;
  line-height: 1.7;
  color: #514335;
}

.add-comment {
  margin-top: 12px;
  padding: 14px;
  border-radius: var(--radius-md);
  background: var(--color-bg-warm);
  border: 1px solid var(--color-border);
}

.add-comment-actions,
.edit-comment-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

.editor-wrap {
  overflow: hidden;
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  display: flex;
  flex-direction: column;
}

.editor-toolbar {
  border-bottom: 1px solid var(--color-border-light);
}

.editor-body {
  height: 380px;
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

.submit-answer {
  margin-top: 14px;
}

.highlighted {
  border-radius: var(--radius-md);
  background: rgba(255, 242, 221, 0.9);
  box-shadow: 0 0 0 1px rgba(206, 151, 88, 0.24);
}

.empty-text {
  padding: 20px 0;
  text-align: center;
  color: var(--color-text-muted);
}

.text-muted {
  color: var(--color-text-muted);
  font-size: 13px;
}

@media (max-width: 900px) {
  .detail-container {
    flex-direction: column;
  }

  .detail-sidebar {
    width: 100%;
  }
}

@media (max-width: 640px) {
  .question-top,
  .answer-header {
    flex-direction: column;
  }

  .answers-error {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
