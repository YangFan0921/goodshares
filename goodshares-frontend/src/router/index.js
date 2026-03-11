import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/reset-password',
    name: 'ResetPassword',
    component: () => import('../views/auth/ResetPassword.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('../components/layout/AppLayout.vue'),
    children: [
      {
        path: '',
        name: 'Root',
        redirect: '/home'
      },
      {
        path: '/home',
        name: 'Home',
        component: () => import('../views/home/StudentHome.vue')
      },
      {
        path: '/question/create',
        name: 'CreateQuestion',
        component: () => import('../views/question/CreateQuestion.vue')
      },
      {
        path: '/question/edit/:id',
        name: 'EditQuestion',
        component: () => import('../views/question/EditQuestion.vue')
      },
      {
        path: '/question/detail/:id',
        name: 'QuestionDetail',
        component: () => import('../views/question/QuestionDetail.vue')
      },
      {
        path: '/status/:status',
        name: 'StatusQuestions',
        component: () => import('../views/question/StatusQuestions.vue')
      },
      {
        path: '/personal/info',
        name: 'UserInfo',
        component: () => import('../views/personal/UserInfo.vue')
      },
      {
        path: '/user/:id',
        name: 'UserProfile',
        component: () => import('../views/personal/UserProfile.vue')
      },
      {
        path: '/personal/questions',
        name: 'MyQuestions',
        component: () => import('../views/personal/MyQuestions.vue')
      },
      {
        path: '/personal/tasks',
        name: 'Tasks',
        component: () => import('../views/personal/Tasks.vue')
      },
      {
        path: '/personal/collections',
        name: 'Collections',
        component: () => import('../views/personal/Collections.vue')
      },
      {
        path: '/personal/follows',
        name: 'Follows',
        component: () => import('../views/personal/Follows.vue')
      },
      {
        path: '/personal/password',
        name: 'ChangePassword',
        component: () => import('../views/personal/ChangePassword.vue')
      },
      {
        path: '/notice',
        name: 'NoticeAll',
        component: () => import('../views/notice/NoticeAll.vue')
      },
      {
        path: '/articles',
        name: 'ArticleList',
        component: () => import('../views/article/ArticleList.vue')
      },
      {
        path: '/article/publish',
        name: 'ArticlePublish',
        component: () => import('../views/article/ArticlePublish.vue')
      },
      {
        path: '/article/detail/:id',
        name: 'ArticleDetail',
        component: () => import('../views/article/ArticleDetail.vue')
      },
      {
        path: '/search',
        name: 'SearchResult',
        component: () => import('../views/search/SearchResult.vue')
      },
      {
        path: '/zones',
        name: 'KnowledgeZones',
        component: () => import('../views/home/KnowledgeZones.vue')
      },
      {
        path: '/tag/:tagName',
        name: 'TagQuestions',
        component: () => import('../views/tag/TagQuestions.vue')
      },
      {
        path: '/messages',
        name: 'Messages',
        component: () => import('../views/personal/Messages.vue')
      },
      {
        path: '/dashboard',
        name: 'Dashboard',
        redirect: '/admin/overview'
      },
      {
        path: '/admin',
        redirect: '/admin/overview'
      },
      {
        path: '/admin/overview',
        name: 'AdminOverview',
        component: () => import('../views/admin/AdminOverview.vue'),
        meta: { requiresAdminPanel: true }
      },
      {
        path: '/admin/content',
        name: 'AdminContent',
        component: () => import('../views/admin/AdminContent.vue'),
        meta: { requiresAdminPanel: true }
      },
      {
        path: '/admin/users',
        name: 'AdminUsers',
        component: () => import('../views/admin/AdminUsers.vue'),
        meta: { requiresAdminPanel: true }
      },
      {
        path: '/admin/messages',
        name: 'AdminMessages',
        component: () => import('../views/admin/AdminMessages.vue'),
        meta: { requiresAdminPanel: true }
      },
      {
        path: '/admin/reports',
        name: 'ReportAudit',
        component: () => import('../views/admin/ReportAudit.vue'),
        meta: { requiresAdminPanel: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch (error) {
    return null
  }
}

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = readStoredUser()
  const roles = Array.isArray(user?.roles) ? user.roles : []
  const canAccessAdminPanel = roles.includes('ROLE_ADMIN') || roles.includes('ROLE_TEACHER')

  if (to.meta.public) {
    if (token && to.path === '/login') {
      next('/')
      return
    }
    next()
    return
  }

  if (!token) {
    next('/login')
    return
  }

  if (to.meta.requiresAdminPanel && !canAccessAdminPanel) {
    next('/home')
    return
  }

  next()
})

export default router
