import request from '../utils/request'

export function getAdminPrivateMessages(params) {
  return request.get('/admin/messages/private', { params })
}

export function updateAdminPrivateMessageVisibility(id, data) {
  return request.post(`/admin/messages/private/${id}/visibility`, data)
}

export function batchUpdateAdminPrivateMessageVisibility(data) {
  return request.post('/admin/messages/private/batch-visibility', data)
}

export function clearAdminConversation(data) {
  return request.post('/admin/messages/private/conversation/clear', data)
}

export function getAdminNotices(params) {
  return request.get('/admin/messages/notices', { params })
}

export function updateAdminNoticeVisibility(id, data) {
  return request.post(`/admin/messages/notices/${id}/visibility`, data)
}

export function batchUpdateAdminNoticeVisibility(data) {
  return request.post('/admin/messages/notices/batch-visibility', data)
}

export function batchMarkAdminNoticesRead(data) {
  return request.post('/admin/messages/notices/batch-read', data)
}

export function clearAdminUserNotices(userId, data) {
  return request.post(`/admin/messages/notices/user/${userId}/clear`, data)
}
