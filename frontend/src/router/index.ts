import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('../pages/LoginPage.vue') },

  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { role: 'admin' },
    children: [
      { path: '', redirect: '/admin/welcome' },
      { path: 'welcome', component: () => import('../pages/admin/AdminWelcomePage.vue') },
      { path: 'lends', component: () => import('../pages/admin/AdminLendsPage.vue') },
      { path: 'books', component: () => import('../pages/admin/AdminBooksPage.vue') },
      { path: 'readers', component: () => import('../pages/admin/AdminReadersPage.vue') },
      { path: 'types', component: () => import('../pages/admin/AdminTypesPage.vue') },
      { path: 'notices', component: () => import('../pages/admin/AdminNoticesPage.vue') },
      { path: 'admins', component: () => import('../pages/admin/AdminAdminsPage.vue') },
      { path: 'stats', component: () => import('../pages/admin/AdminStatsPage.vue') },
    ],
  },
  {
    path: '/reader',
    component: () => import('../layouts/ReaderLayout.vue'),
    meta: { role: 'reader' },
    children: [
      { path: '', redirect: '/reader/welcome' },
      { path: 'welcome', component: () => import('../pages/reader/ReaderWelcomePage.vue') },
      { path: 'notices', component: () => import('../pages/reader/ReaderNoticesPage.vue') },
      { path: 'lends/timeline', component: () => import('../pages/reader/ReaderTimelinePage.vue') },
    ],
  },

  { path: '/account/password', component: () => import('../pages/account/ChangePasswordPage.vue') },
]

export const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (!auth.loaded) {
    await auth.fetchMe()
  }

  if (to.path === '/login') {
    if (auth.loggedIn) return auth.role === 'admin' ? '/admin' : '/reader'
    return true
  }

  if (!auth.loggedIn) return '/login'

  const needRole = to.meta.role as string | undefined
  if (needRole && auth.role !== needRole) {
    return auth.role === 'admin' ? '/admin' : '/reader'
  }

  return true
})

