import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {   path: '/',
      name: 'Home',
      component: () => import('@/views/Home.vue'),
      meta: { title: '首页' }
  },
  {
    path: '/characters',
    name: 'CharacterList',
    component: () => import('@/views/CharacterList.vue'),
    meta: { title: '动漫人物' }
  },
  {
    path: '/characters/:id',
    name: 'CharacterDetail',
    component: () => import('@/views/CharacterDetail.vue'),
    meta: { title: '人物详情' }
  },
  {
    path: '/media',
    name: 'MediaCollection',
    component: () => import('@/views/MediaCollection.vue'),
    meta: { title: '动漫/漫画' }
  },

  {
    path: '/games',
    name: 'GameCenter',
    component: () => import('@/views/GameCenter.vue'),
    meta: { title: '游戏中心' }
  },
  {
    path: '/messages',
    name: 'MessageCenter',
    component: () => import('@/views/MessageCenter.vue'),
    meta: { title: '消息中心', requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'AdminPanel',
    component: () => import('@/views/AdminPanel.vue'),
    meta: { title: '管理员面板', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/messages',
    name: 'AdminMessages',
    component: () => import('@/views/AdminPanel.vue'),
    meta: { title: '信箱管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', hideNav: true }
  },
  {
    path: '/admin-login',
    name: 'AdminLogin',
    component: () => import('@/views/AdminLogin.vue'),
    meta: { title: '管理员登录', hideNav: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', hideNav: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const publicPages = ['Login', 'Register', 'AdminLogin']
  
  if (!userStore.isLoggedIn && !publicPages.includes(to.name)) {
    const redirectPath = to.fullPath && to.fullPath !== '/login' ? to.fullPath : undefined
    if (redirectPath) {
      next({ name: 'Login', query: { redirect: redirectPath } })
    } else {
      next({ name: 'Login' })
    }
  } else if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next({ name: 'AdminLogin', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router

