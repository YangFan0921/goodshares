import { defineStore } from 'pinia'
import { reactive, ref } from 'vue'
import { getNoticeSummary } from '../api/notice'
import { useAuthStore } from './auth'

const RECONNECT_DELAYS = [1000, 2000, 5000, 10000]

export const useNoticeStore = defineStore('notice', () => {
  const socket = ref(null)
  const connected = ref(false)
  const noticeCount = ref(0)
  const reconnectAttempts = ref(0)
  const summary = reactive({
    unreadCount: 0,
    hasMore: false,
    list: []
  })

  let reconnectTimer = null
  let snapshotFallbackTimer = null
  let manualClose = false
  let awaitingSnapshot = false

  function setSummary(data = {}) {
    summary.unreadCount = data.unreadCount || 0
    summary.hasMore = !!data.hasMore
    summary.list = Array.isArray(data.list) ? data.list.slice(0, 5) : []
    noticeCount.value = summary.unreadCount
  }

  async function loadSummary() {
    try {
      const res = await getNoticeSummary(5)
      setSummary(res.data || {})
    } catch (error) {
      setSummary({})
    }
  }

  function handleSocketEvent(payload) {
    if (!payload || !payload.eventType) return

    if (payload.eventType === 'NOTICE_SNAPSHOT') {
      awaitingSnapshot = false
      setSummary({
        unreadCount: payload.unreadCount,
        hasMore: payload.hasMore,
        list: payload.list
      })
      return
    }

    if (payload.eventType === 'NOTICE_CREATED') {
      summary.unreadCount = payload.unreadCount || 0
      summary.hasMore = summary.unreadCount > 5 || !!payload.hasMore
      noticeCount.value = summary.unreadCount
      if (payload.notice) {
        const nextList = [payload.notice, ...summary.list.filter(item => item.id !== payload.notice.id)]
        summary.list = nextList.slice(0, 5)
      }
      return
    }

    if (payload.eventType === 'NOTICE_READ') {
      applyNoticeRead(payload.noticeId, payload.unreadCount)
    }
  }

  function connect() {
    const authStore = useAuthStore()
    const token = authStore.token || localStorage.getItem('token')
    if (!token || typeof window === 'undefined') return
    if (socket.value && (socket.value.readyState === WebSocket.OPEN || socket.value.readyState === WebSocket.CONNECTING)) {
      return
    }

    clearTimers()
    manualClose = false
    awaitingSnapshot = true

    const ws = new WebSocket(buildWsUrl(token))
    socket.value = ws

    ws.onopen = () => {
      connected.value = true
      reconnectAttempts.value = 0
      awaitingSnapshot = true
      snapshotFallbackTimer = window.setTimeout(() => {
        if (awaitingSnapshot) {
          loadSummary()
        }
      }, 1500)
    }

    ws.onmessage = event => {
      if (event.data === 'PONG') return
      try {
        const payload = JSON.parse(event.data)
        handleSocketEvent(payload)
      } catch (error) {
        // Ignore non-JSON frames.
      }
    }

    ws.onerror = () => {
      connected.value = false
    }

    ws.onclose = () => {
      connected.value = false
      socket.value = null
      clearSnapshotFallback()
      if (!manualClose) {
        scheduleReconnect()
        loadSummary()
      }
    }
  }

  function disconnect() {
    manualClose = true
    clearTimers()
    connected.value = false
    reconnectAttempts.value = 0
    if (socket.value) {
      socket.value.close()
      socket.value = null
    }
  }

  function scheduleReconnect() {
    const authStore = useAuthStore()
    if (!authStore.isLoggedIn) return
    const delay = RECONNECT_DELAYS[Math.min(reconnectAttempts.value, RECONNECT_DELAYS.length - 1)]
    reconnectAttempts.value += 1
    reconnectTimer = window.setTimeout(() => {
      connect()
    }, delay)
  }

  function applyNoticeRead(noticeId, unreadCount = null) {
    if (!noticeId) return
    summary.list = summary.list.filter(item => item.id !== noticeId)
    if (typeof unreadCount === 'number') {
      summary.unreadCount = Math.max(0, unreadCount)
    } else {
      summary.unreadCount = Math.max(0, summary.unreadCount - 1)
    }
    summary.hasMore = summary.unreadCount > summary.list.length
    noticeCount.value = summary.unreadCount
  }

  function buildWsUrl(token) {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    return `${protocol}//${window.location.host}/ws/notice?token=${encodeURIComponent(token)}`
  }

  function clearSnapshotFallback() {
    if (snapshotFallbackTimer) {
      window.clearTimeout(snapshotFallbackTimer)
      snapshotFallbackTimer = null
    }
    awaitingSnapshot = false
  }

  function clearTimers() {
    if (reconnectTimer) {
      window.clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
    clearSnapshotFallback()
  }

  return {
    socket,
    connected,
    noticeCount,
    reconnectAttempts,
    summary,
    connect,
    disconnect,
    loadSummary,
    applyNoticeRead,
    handleSocketEvent
  }
})
