import request from '../utils/request'

export function addAnswer(data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => params.append(key, data[key]))
  return request.post('/answers', params)
}

export function getQuestionAnswers(questionId) {
  return request.get(`/answers/question/${questionId}`)
}

export function acceptAnswer(answerId) {
  return request.get(`/answers/${answerId}/solved`)
}

export function likeAnswer(answerId) {
  return request.post(`/answers/${answerId}/like`)
}

export function unlikeAnswer(answerId) {
  return request.delete(`/answers/${answerId}/like`)
}
