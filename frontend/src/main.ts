import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import router from './router'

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
  app.mount('#app')
}

bootstrap()
