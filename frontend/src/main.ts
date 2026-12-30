import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import router from './router'
import { getCurrentUser } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const app = createApp(App)

// pinia 必须先于 router 安装：路由守卫会读取登录态
app.use(createPinia())
app.use(router)
app.use(ElementPlus)

// 后端未启动时可临时开启，正式联调务必关闭；动态加载避免 mockjs 进入生产包
// 必须先注册 mock 再挂载应用，否则首屏请求可能早于 mock 注册完成而失败
async function bootstrap() {
  if (import.meta.env.VITE_USE_MOCK === 'true') {
    try {
      const { setupMock } = await import('./mock')
      setupMock()
    } catch (error) {
      console.error('[mock] 初始化失败', error)
    }
  }

  // 契约 1.2：SPA 刷新后必须调用 GET /api/auth/me 重新校验 token 并取回权威角色，
  // 不得仅依赖 localStorage 判断权限。放在 mount 前，确保路由守卫首轮即拿到正确角色。
  const user = useUserStore()
  if (user.token) {
    try {
      const me = await getCurrentUser()
      user.syncFromMe(me)
    } catch {
      // 401 已由 response 拦截器清登录态；其余失败（网络/服务不可用）时
      // 清掉缓存角色，避免 token 还在就误判为管理员
      if (user.token) user.invalidateRole()
    }
  }

  app.mount('#app')
}

bootstrap()
