import request from '../utils/request'

export function getContacts() {
    return request.get('/messages/contacts')
}

export function getMessageHistory(contactId, pageNum = 1) {
    return request.get(`/messages/history/${contactId}`, { params: { pageNum } })
}

export function sendMessage(receiverId, content) {
    return request.post('/messages', { receiverId, content })
}

export function getUnreadCount() {
    return request.get('/messages/unread')
}
