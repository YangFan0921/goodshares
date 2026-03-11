import request from '../utils/request'

export function getCollections(pageNum, pageSize = 8) {
  return request.get('/collections', { params: { pageNum, pageSize } })
}

export function collectQuestion(questionId) {
  return request.post(`/collections/${questionId}`)
}

export function uncollectQuestion(questionId) {
  return request.delete(`/collections/${questionId}`)
}
