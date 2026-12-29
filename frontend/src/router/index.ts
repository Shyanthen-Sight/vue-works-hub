import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

//定义路由
// 首页作为布局父路由，7 个导航模块作为子路由渲染进 HomeView 的 <router-view>
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/views/HomeView.vue'),
    meta: { requiresAuth: true },
    children: [
      // 访问根路径时默认进入看板；
      // name 必须挂在空路径子路由上：若挂在父路由上，router.push({ name: 'home' })
      // 只会匹配父级布局、不会触发重定向，导致主内容区空白
      { path: '', name: 'home', redirect: '/dashboard' },
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/components/HomeMain.vue'),
        meta: { title: '首页看板' },
      },
      {
        path: 'task',
        name: 'task',
        component: () => import('@/views/TaskView.vue'),
        meta: { title: '任务管理' },
      },
      {
        path: 'work',
        name: 'work',
        component: () => import('@/views/WorkView.vue'),
        meta: { title: '作品管理' },
      },
      {
        path: 'work/:id',
        name: 'work-detail',
        component: () => import('@/views/ModulePlaceholder.vue'),
        props: { title: '作品详情' },
        meta: { title: '作品详情' },
      },
      {
        path: 'category',
        name: 'category',
        component: () => import('@/views/CategoryView.vue'),
        meta: { title: '分类 / 标签' },
      },
      {
        path: 'score',
        name: 'score',
        component: () => import('@/views/ModulePlaceholder.vue'),
        props: { title: '评分管理' },
        meta: { title: '评分管理' },
      },
      {
        path: 'comment',
        name: 'comment',
        component: () => import('@/views/ModulePlaceholder.vue'),
        props: { title: '评论管理' },
        meta: { title: '评论管理' },
      },
      {
        path: 'resource',
        name: 'resource',
        component: () => import('@/views/ModulePlaceholder.vue'),
        props: { title: '资源管理' },
        meta: { title: '资源管理' },
      },
      {
        path: 'notice',
        name: 'notice',
        component: () => import('@/views/NoticeView.vue'),
        meta: { title: '公告管理' },
      },
      {
        path: 'role',
        name: 'role',
        component: () => import('@/views/RoleView.vue'),
        meta: { title: '角色管理', requiresAdmin: true },
      },
      {
        path: 'log',
        name: 'log',
        redirect: '/log/login',
        meta: { requiresAdmin: true },
        children: [
          {
            path: 'login',
            name: 'login-log',
            component: () => import('@/views/LoginLogView.vue'),
            meta: { title: '登录日志', requiresAdmin: true },
          },
          {
            path: 'operation',
            name: 'operation-log',
            component: () => import('@/views/OperationLogView.vue'),
            meta: { title: '操作日志', requiresAdmin: true },
          },
        ],
      },

    ],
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
  // 仅管理员页面：非 admin 送回首页（真正鉴权在后端 @RequireRole / @RequireRole("admin")）
  if (to.meta.requiresAdmin && user.role !== 'admin') {
    return { name: 'home' }
  }
  return true
})

export default router
