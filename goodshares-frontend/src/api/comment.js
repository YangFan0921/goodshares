import request from '../utils/request'

export function postComment(data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => params.append(key, data[key]))
  return request.post('/comments', params)
}

export function deleteComment(id) {
  return request.delete(`/comments/${id}/delete`)
}

export function updateComment(id, data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => params.append(key, data[key]))
  return request.post(`/comments/${id}/update`, params)
}
