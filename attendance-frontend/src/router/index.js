import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/login', name: 'login', component: () => import('@/views/Login.vue') },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '首页概览', icon: 'HomeFilled' } },
      { path: 'employees', name: 'employees', component: () => import('@/views/Employee.vue'), meta: { title: '员工管理', icon: 'User' } },
      { path: 'attendance', name: 'attendance', component: () => import('@/views/Attendance.vue'), meta: { title: '考勤打卡', icon: 'Clock' } },
      { path: 'schedule', name: 'schedule', component: () => import('@/views/Schedule.vue'), meta: { title: '排班管理', icon: 'Calendar' } },
      { path: 'leave', name: 'leave', component: () => import('@/views/Leave.vue'), meta: { title: '请假审批', icon: 'Document' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳登录页
router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (to.name !== 'login' && !store.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.name === 'login' && store.isLoggedIn) {
    next('/')
  } else {
    next()
  }
})

export default router
