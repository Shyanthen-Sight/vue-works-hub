import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

//定义路由
const routes: RouteRecordRaw[] = [
  { 
    path: '/',
    name: 'home',
    component: () => import('@/views/HomeView.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true },
  },
  { path: '/:pathMatch(.*)*', redirect: '/' },
]

//注册路由
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

/*全局路由守卫
 * 1. 未登录且非公开页面，重定向到登录页
 * 2. 已登录且访问登录页，重定向到首页
 */
router.beforeEach((to) => {
  const user = useUserStore()
  if (!to.meta.public && !user.token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && user.token) {
    return { name: 'home' }
  }
  return true
})

export default router
