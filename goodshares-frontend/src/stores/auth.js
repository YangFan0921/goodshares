import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(normalizeUser(JSON.parse(localStorage.getItem('user') || 'null')))

  const isLoggedIn = computed(() => !!token.value)
  const roles = computed(() => user.value?.roles || [])
  const isAdmin = computed(() => roles.value.includes('ROLE_ADMIN'))
  const isTeacher = computed(() => roles.value.includes('ROLE_TEACHER'))
  const isStudent = computed(() => !isAdmin.value && !isTeacher.value)
  const canAccessAdminPanel = computed(() => isAdmin.value || isTeacher.value)
  const canManageAdminWrites = computed(() => isAdmin.value)
  const primaryRoleLabel = computed(() => {
    if (isAdmin.value) return '管理员'
    if (isTeacher.value) return '老师'
    return '学生'
  })
  const primaryRoleTagType = computed(() => {
    if (isAdmin.value) return 'danger'
    if (isTeacher.value) return 'warning'
    return 'success'
  })

  function setAuth(tokenVal, userVal) {
    token.value = tokenVal
    user.value = normalizeUser(userVal)
    localStorage.setItem('token', tokenVal)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  function updateUser(userVal) {
    user.value = normalizeUser({ ...user.value, ...userVal })
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  function normalizeUser(userVal) {
    if (!userVal) return null
    return {
      ...userVal,
      roles: Array.isArray(userVal.roles) ? userVal.roles : []
    }
  }

  return {
    token,
    user,
    roles,
    isLoggedIn,
    isTeacher,
    isStudent,
    isAdmin,
    canAccessAdminPanel,
    canManageAdminWrites,
    primaryRoleLabel,
    primaryRoleTagType,
    setAuth,
    logout,
    updateUser
  }
})
