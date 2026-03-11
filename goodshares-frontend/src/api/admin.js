import request from '../utils/request'

export function getAdminOverview() {
  return request.get('/admin/overview')
}

export function getAdminUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateAdminUserState(id, data) {
  return request.post(`/admin/users/${id}/state`, data)
}

export function updateAdminUserRole(id, data) {
  return request.post(`/admin/users/${id}/role`, data)
}

export function getAdminQuestions(params) {
  return request.get('/admin/questions', { params })
}

export function getAdminAnswers(params) {
  return request.get('/admin/answers', { params })
}

export function getAdminComments(params) {
  return request.get('/admin/comments', { params })
}

export function getAdminArticles(params) {
  return request.get('/admin/articles', { params })
}

export function getAdminArticleComments(params) {
  return request.get('/admin/article-comments', { params })
}

export function updateAdminQuestionVisibility(id, data) {
  return request.post(`/admin/questions/${id}/visibility`, data)
}

export function updateAdminAnswerVisibility(id, data) {
  return request.post(`/admin/answers/${id}/visibility`, data)
}

export function updateAdminCommentVisibility(id, data) {
  return request.post(`/admin/comments/${id}/visibility`, data)
}

export function updateAdminArticleVisibility(id, data) {
  return request.post(`/admin/articles/${id}/visibility`, data)
}

export function updateAdminArticleCommentVisibility(id, data) {
  return request.post(`/admin/article-comments/${id}/visibility`, data)
}
