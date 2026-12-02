import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true, title: '登录' },
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { public: true, title: '注册' },
  },
  {
    path: '/',
    component: () => import('@/layouts/BasicLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '数据看板', icon: 'DataLine' },
      },
      {
        path: 'devices',
        name: 'devices',
        component: () => import('@/views/DeviceListView.vue'),
        meta: { title: '设备预约', icon: 'Monitor' },
      },
      {
        path: 'bookings',
        name: 'bookings',
        component: () => import('@/views/MyBookingView.vue'),
        meta: { title: '我的预约', icon: 'Tickets' },
      },
      {
        path: 'audit',
        name: 'audit',
        component: () => import('@/views/AuditView.vue'),
        meta: { title: '审批管理', icon: 'Checked', admin: true },
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('@/views/ProfileView.vue'),
        meta: { title: '个人中心', icon: 'User' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue'),
    meta: { public: true, title: '页面不存在' },
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

/**
 * 全局前置守卫，做两件事：
 * 1) 未登录访问受保护页面 -> 跳登录，并记住原地址；
 * 2) 非管理员访问 /audit -> 拦截回看板。
 * 这就是前端路由级权限控制，和后端 JWT 校验形成双重保险。
 */
router.beforeEach((to) => {
  const userStore = useUserStore()

  if (!to.meta.public && !userStore.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.admin && !userStore.isAdmin) {
    return { path: '/dashboard' }
  }
  if (to.meta.public && userStore.isLogin) {
    return { path: '/dashboard' }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 实验室设备预约系统` : '实验室设备预约系统'
})

export default router
