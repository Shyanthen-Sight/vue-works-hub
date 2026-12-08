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
if (import.meta.env.VITE_USE_MOCK === 'true') {
  import('./mock').then(({ setupMock }) => setupMock())
}

app.mount('#app')
