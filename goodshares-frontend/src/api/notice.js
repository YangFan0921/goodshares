import request from '../utils/request'

export function getNoticeCounts() {
  return request.get('/notice/counts')
}

export function getNoticeSummary(limit = 5) {
  return request.get('/notice/summary', { params: { limit } })
}

export function getAllNotices(pageNum, pageSize = 10) {
  return request.get('/notice', { params: { pageNum, pageSize } })
}

export function markNoticeRead(noticeId) {
  return request.post(`/notice/${noticeId}/read`)
}

export function getNoAnswerTasks(pageNum) {
  return request.get('/notice/task/noAnswer', { params: { pageNum } })
}

export function getUnSolveTasks(pageNum) {
  return request.get('/notice/task/unSolve', { params: { pageNum } })
}

export function getSolvedTasks(pageNum) {
  return request.get('/notice/task/solved', { params: { pageNum } })
}
