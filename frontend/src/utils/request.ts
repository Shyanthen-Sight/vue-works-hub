import axios, { type AxiosError, type AxiosInstance } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { SUCCESS_CODE, UNAUTHORIZED_STATUS, type Result } from '@/types'

const request: AxiosInstance = axios.create({
  // 未配置 .env 时兜底为 /api
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 15000,
})

request.interceptors.request.use((config) => {
  const user = useUserStore()
  if (user.token) {
    config.headers.set('Authorization', `Bearer ${user.token}`)
  }
  // FormData 交给浏览器生成带 boundary 的 Content-Type，不要手动设置
  if (config.data instanceof FormData) {
    config.headers.delete('Content-Type')
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    // 文件下载不经过 Result 包装，直接返回 Blob
    if (response.config.responseType === 'blob') {
      return response.data
    }
    const body = response.data as Result<unknown>
    if (body && typeof body.code === 'number' && body.code !== SUCCESS_CODE) {
      ElMessage.error(body.msg || '请求失败')
      return Promise.reject(new Error(body.msg || `code ${body.code}`))
    }
    // 契约 1.3：拦截器解包，业务层直接拿到 data，而不是整个 Result 包装
    return body.data
  },
  (error: AxiosError<Result<unknown>>) => {
    if (error.response?.status === UNAUTHORIZED_STATUS) {
      useUserStore().clear()
      ElMessage.error('登录已过期，请重新登录')
      if (window.location.pathname !== '/login') {
        window.location.assign('/login')
      }
    } else {
      ElMessage.error(error.response?.data?.msg || error.message || '网络异常')
    }
    return Promise.reject(error)
  },
)

export default request
