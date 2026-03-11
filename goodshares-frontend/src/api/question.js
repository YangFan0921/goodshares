import request from '../utils/request'

export function getAllQuestions(pageNum) {
  return request.get('/questions', { params: { pageNum } })
}

// 保留向后兼容，实际后端已统一查询全部问题
export function getTeacherQuestions(pageNum) {
  return request.get('/questions/teacher', { params: { pageNum } })
}

export function getMyQuestions(pageNum) {
  return request.get('/questions/my', { params: { pageNum } })
}

export function getQuestionById(id) {
  return request.get(`/questions/${id}`)
}

export function getHotQuestions() {
  return request.get('/questions/hotQuestions')
}

export function getRecommendedQuestions(pageNum) {
  return request.get('/questions/recommended', { params: { pageNum } })
}

export function getFilteredQuestions({ statuses, keyword, tags, pageNum }) {
  return request.get('/questions/filter', { params: { statuses, keyword, tags, pageNum } })
}

export function getFollowingQuestions(pageNum) {
  return request.get('/questions/following', { params: { pageNum } })
}

export function getDashboardData() {
  return request.get('/questions/dashboard')
}

export function createQuestion(data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => {
    const val = data[key]
    if (Array.isArray(val)) {
      val.forEach(v => params.append(key, v))
    } else if (val !== undefined && val !== null) {
      params.append(key, val)
    }
  })
  return request.post('/questions', params)
}

export function updateQuestion(id, data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => {
    const val = data[key]
    if (Array.isArray(val)) {
      val.forEach(v => params.append(key, v))
    } else if (val !== undefined && val !== null) {
      params.append(key, val)
    }
  })
  return request.post(`/questions/${id}/update`, params)
}

export function deleteQuestion(id) {
  return request.get(`/questions/delete/${id}`)
}

export function likeQuestion(id) {
  return request.post(`/questions/${id}/like`)
}

export function unlikeQuestion(id) {
  return request.delete(`/questions/${id}/like`)
}

// 根据用户 ID 查询问题列表（通过 filter + userId 参数查询）
export function getQuestionsByUserId(userId, pageNum = 1) {
  return request.get('/questions/filter', { params: { userId, pageNum } })
}
