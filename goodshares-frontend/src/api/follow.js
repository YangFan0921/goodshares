import request from '../utils/request'

export function getFollowStats(userId) {
  return request.get(`/users/${userId}/followStats`)
}

export function followUser(userId) {
  return request.post(`/users/${userId}/follow`)
}

export function unfollowUser(userId) {
  return request.delete(`/users/${userId}/follow`)
}

export function getFollowUsers(tab, pageNum = 1, pageSize = 10) {
  return request.get('/users/follows', { params: { tab, pageNum, pageSize } })
}

// 检查当前用户是否关注了目标用户，返回 { code: '200', data: true/false }
export async function checkFollowStatus(userId) {
  try {
    const stats = await getFollowStats(userId)
    return { code: '200', data: !!stats.followedByCurrentUser }
  } catch (e) {
    return { code: '200', data: false }
  }
}
