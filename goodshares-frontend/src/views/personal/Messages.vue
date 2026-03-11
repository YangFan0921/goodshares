<template>
  <div class="messages-page">
    <div class="card messages-container">
      <!-- 左栏：联系人列表 -->
      <div class="contacts-sidebar">
        <div class="sidebar-header">
          <h3>消息中心</h3>
        </div>
        <div class="sidebar-search">
          <el-autocomplete
            v-model="searchKeyword"
            :fetch-suggestions="querySearchAsync"
            placeholder="搜索要私信的人..."
            value-key="nickname"
            @select="handleSelect"
            clearable
            style="width: 100%"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #default="{ item }">
              <div class="search-user-item">
                <el-avatar :size="24" :src="item.avatarUrl || ''" icon="UserFilled" />
                <span>{{ item.nickname }}</span>
              </div>
            </template>
          </el-autocomplete>
        </div>
        <div class="contacts-list" v-loading="contactsLoading">
          <div
            v-for="contact in contacts"
            :key="contact.contactId"
            class="contact-item"
            :class="{ active: currentContact?.contactId === contact.contactId }"
            @click="selectContact(contact)"
          >
            <el-badge :value="contact.unreadCount > 0 ? contact.unreadCount : ''" class="contact-badge">
              <el-avatar :size="48" :src="contact.avatarUrl || ''" icon="UserFilled" />
            </el-badge>
            <div class="contact-info">
              <div class="contact-top">
                <span class="contact-name">{{ contact.nickname || '未知用户' }}</span>
                <span class="contact-time" v-if="contact.lastTime">{{ formatDistanceToNow(contact.lastTime) }}</span>
              </div>
              <div class="contact-msg text-ellipsis">{{ contact.lastMessage || '...' }}</div>
            </div>
          </div>
          <el-empty v-if="contacts.length === 0 && !contactsLoading" description="暂无联系人" />
        </div>
      </div>

      <!-- 右栏：聊天面板 -->
      <div class="chat-panel" v-loading="messagesLoading">
        <template v-if="currentContact">
          <div class="chat-header">
            <h4>{{ currentContact.nickname || '对方' }}</h4>
            <el-tag size="small" :type="currentContact.userType === 1 ? 'warning' : 'success'" v-if="currentContact.userType !== undefined">
              {{ currentContact.userType === 1 ? '老师' : '学生' }}
            </el-tag>
          </div>
          
          <div class="chat-body" ref="chatBody">
            <div
              v-for="msg in messages"
              :key="msg.id"
              class="message-wrapper"
              :class="{ 'is-mine': msg.senderId === currentUser.id }"
            >
              <el-avatar
                v-if="msg.senderId !== currentUser.id"
                :size="40"
                :src="currentContact.avatarUrl || ''"
                icon="UserFilled"
                class="msg-avatar"
              />
              <div class="message-bubble">
                <div class="bubble-content">{{ msg.content }}</div>
                <div class="bubble-time">{{ formatTime(msg.createtime) }}</div>
              </div>
              <el-avatar
                v-if="msg.senderId === currentUser.id"
                :size="40"
                :src="currentUser.avatarUrl || ''"
                icon="UserFilled"
                class="msg-avatar"
              />
            </div>
          </div>

          <div class="chat-footer">
            <el-input
              v-model="inputMsg"
              type="textarea"
              :rows="3"
              resize="none"
              placeholder="输入你想说的话...(Enter 发送，Shift+Enter 换行)"
              @keydown.enter.exact.prevent="send"
            />
            <div class="footer-actions">
              <el-button type="primary" :disabled="!inputMsg.trim()" @click="send" :loading="sending">发送</el-button>
            </div>
          </div>
        </template>
        
        <el-empty v-else description="请选择左侧联系人开始聊天" style="margin-top: 100px;" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getContacts, getMessageHistory, sendMessage } from '../../api/message'
import { searchUsers } from '../../api/user'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const contacts = ref([])
const currentContact = ref(null)
const messages = ref([])
const inputMsg = ref('')

const contactsLoading = ref(true)
const messagesLoading = ref(false)
const sending = ref(false)
const chatBody = ref(null)

const searchKeyword = ref('')
const currentUser = computed(() => authStore.user || {})

let pollTimer = null

async function querySearchAsync(queryString, cb) {
  if (!queryString.trim()) {
    cb([])
    return
  }
  try {
    const res = await searchUsers(queryString)
    // 排除自己
    const list = (res.data?.data || res.data || []).filter(u => u.id !== currentUser.value.id)
    cb(list)
  } catch (e) {
    cb([])
  }
}

function handleSelect(item) {
  let existing = contacts.value.find(c => c.contactId === item.id)
  if (!existing) {
    existing = {
      contactId: item.id,
      nickname: item.nickname,
      avatarUrl: item.avatarUrl,
      userType: item.type,
      unreadCount: 0,
      lastMessage: ''
    }
    contacts.value.unshift(existing)
  }
  selectContact(existing)
  searchKeyword.value = ''
}

onMounted(async () => {
  await loadContacts()
  // 如果带有 contactId 的 query 参数，就直接打开那个联系人
  const queryContactId = Number(route.query.contactId)
  if (queryContactId) {
    let focusContact = contacts.value.find(c => c.contactId === queryContactId)
    // 如果不在现有列表里，则构造一个临时联系人占位（真实名字需要后端单独查，这里偷懒用默认）
    if (!focusContact) {
      focusContact = {
        contactId: queryContactId,
        nickname: route.query.nickname || '新联系人',
        avatarUrl: '',
        unreadCount: 0
      }
      contacts.value.unshift(focusContact)
    }
    selectContact(focusContact)
  }

  // 开启短轮询，每 3 秒刷新一次联系人与消息
  pollTimer = setInterval(() => {
    loadContacts(true)
    if (currentContact.value) {
      loadMessages(true)
    }
  }, 3000)
})

onUnmounted(() => {
  if (pollTimer) {
    clearInterval(pollTimer)
  }
})

async function loadContacts(silent = false) {
  if (!silent) contactsLoading.value = true
  try {
    const res = await getContacts()
    contacts.value = res.data?.data || res.data || []
  } catch (e) {
    if (!silent) ElMessage.error('获取最近联系人失败')
  } finally {
    if (!silent) contactsLoading.value = false
  }
}

async function selectContact(contact) {
  currentContact.value = contact
  // 未读数清零，因为马上拉出来设为已读了
  contact.unreadCount = 0
  await loadMessages()
}

async function loadMessages(silent = false) {
  if (!currentContact.value) return
  if (!silent) messagesLoading.value = true
  try {
    const res = await getMessageHistory(currentContact.value.contactId, 1) // 目前仅取最近一页(最多20条)，实际可用上拉加载更多
    const historyData = res.data?.data || res.data
    const newList = (historyData?.list || []).reverse() // 后端查出来按时间降序，界面展示需要升序
    
    // 检查是否有新消息，如果有则滚动到底部
    const hasNewMsg = messages.value.length !== newList.length || 
      (messages.value.length > 0 && newList.length > 0 && messages.value[messages.value.length - 1].id !== newList[newList.length - 1].id)
      
    messages.value = newList
    
    if (hasNewMsg || !silent) {
      scrollToBottom()
    }
  } catch (e) {
    if (!silent) ElMessage.error('无法获取历史消息')
  } finally {
    if (!silent) messagesLoading.value = false
  }
}

async function send() {
  const content = inputMsg.value.trim()
  if (!content) return
  sending.value = true
  try {
    await sendMessage(currentContact.value.contactId, content)
    inputMsg.value = ''
    await loadMessages() // 重新拉取以获取最新消息及服务器时间
    await loadContacts() // 重新拉联系人以刷新最后一条消息和时间
  } catch (e) {
    ElMessage.error('发送消息失败')
  } finally {
    sending.value = false
  }
}

function scrollToBottom() {
  nextTick(() => {
    if (chatBody.value) {
      chatBody.value.scrollTop = chatBody.value.scrollHeight
    }
  })
}

function formatDistanceToNow(dateString) {
  if (!dateString) return ''
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return date.toLocaleDateString()
}

function formatTime(dateString) {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getMonth() + 1}-${date.getDate()} ${date.getHours().toString().padStart(2,'0')}:${date.getMinutes().toString().padStart(2,'0')}`
}
</script>

<style scoped>
.messages-page {
  max-width: 1100px;
  margin: 0 auto;
  height: calc(100vh - 120px);
}

.messages-container {
  display: flex;
  height: 100%;
  padding: 0;
  overflow: hidden;
}

/* 左侧边栏 */
.contacts-sidebar {
  width: 280px;
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  background: #fdfaf7;
}

.sidebar-header {
  height: 60px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid var(--color-border);
}

.sidebar-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.sidebar-search {
  padding: 12px 20px;
  border-bottom: 1px solid var(--color-border);
}

.search-user-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.contacts-list {
  flex: 1;
  overflow-y: auto;
}

.contact-item {
  display: flex;
  align-items: center;
  padding: 14px 20px;
  cursor: pointer;
  transition: background 0.2s;
  gap: 12px;
}

.contact-item:hover {
  background: var(--color-bg-muted);
}

.contact-item.active {
  background: #fff3e0;
}

.contact-info {
  flex: 1;
  min-width: 0;
}

.contact-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.contact-name {
  font-weight: 500;
  color: #333;
}

.contact-time {
  font-size: 12px;
  color: #aaa;
}

.contact-msg {
  font-size: 13px;
  color: #777;
}

/* 右侧聊天区 */
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
}

.chat-header {
  height: 60px;
  padding: 0 24px;
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-header h4 {
  margin: 0;
  font-size: 18px;
}

.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: #f7f3f0;
}

.message-wrapper {
  display: flex;
  margin-bottom: 24px;
  align-items: flex-start;
  gap: 12px;
}

.message-wrapper.is-mine {
  justify-content: flex-end;
}

.msg-avatar {
  flex-shrink: 0;
  margin-top: 2px;
}

.message-bubble {
  max-width: 60%;
  display: flex;
  flex-direction: column;
}

.message-wrapper.is-mine .message-bubble {
  align-items: flex-end;
}

.bubble-content {
  background: #fff;
  padding: 12px 16px;
  border-radius: 12px 12px 12px 0;
  font-size: 15px;
  color: #333;
  line-height: 1.5;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
  word-break: break-all;
  white-space: pre-wrap;
}

.message-wrapper.is-mine .bubble-content {
  background: var(--color-primary);
  color: #fff;
  border-radius: 12px 12px 0 12px;
}

.bubble-time {
  font-size: 11px;
  color: #aaa;
  margin-top: 6px;
  padding: 0 4px;
}

.chat-footer {
  padding: 20px 24px;
  border-top: 1px solid var(--color-border);
  background: #fff;
}

.footer-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
