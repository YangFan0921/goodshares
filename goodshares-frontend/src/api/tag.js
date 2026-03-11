import request from '../utils/request'

export function getTags() {
  return request.get('/tags')
}

export function getKnowledgeZones() {
  return request.get('/tags/zones')
}
