import request from '../utils/request'

export function getCurrentUser() {
  return request.get('/users/me')
}

export function getMyInfo() {
  return request.get('/users/myInfo')
}

export function getMyProfile() {
  return request.get('/users/myProfile')
}

export function getUserProfile(id) {
  return request.get(`/users/${id}/profile`)
}

export function updateMyInfo(data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => {
    if (data[key] !== null && data[key] !== undefined) {
      params.append(key, data[key])
    }
  })
  return request.post('/users/updateMyInfo', params)
}

export function getTeachers() {
  return request.get('/users/master')
}

export function resetPassword(data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => params.append(key, data[key]))
  return request.post('/users/resetPassword', params)
}

export function resetPasswordByPhone(data) {
  const params = new URLSearchParams()
  Object.keys(data).forEach(key => params.append(key, data[key]))
  return request.post('/users/resetPasswordByPhone', params)
}

export function searchUsers(keyword) {
  return request.get('/users/search', { params: { keyword } })
}

// 别名，用于 UserProfile.vue
export const getUserInfoById = getUserProfile
