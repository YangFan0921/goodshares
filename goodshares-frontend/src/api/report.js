import request from '../utils/request'

export function createReport(data) {
  return request.post('/reports', data)
}

export function getAdminReports(params) {
  return request.get('/admin/reports', { params })
}

export function auditReport(id, data) {
  return request.post(`/admin/reports/${id}/audit`, data)
}
