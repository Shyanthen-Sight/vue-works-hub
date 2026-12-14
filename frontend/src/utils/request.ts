import axios, { type AxiosError, type AxiosInstance } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { SUCCESS_CODE, UNAUTHORIZED_STATUS, type Result } from '@/types'

/** 契约 1.4：HTTP 层错误的默认提示；后端 msg 更具体时优先用 msg */
const HTTP_ERROR_MESSAGES: Record<number, string> = {
  403: '无权限访问',
  404: '请求的资源不存在',
  413: '文件过大，请压缩后重试',
  500: '服务异常，请稍后重试',
}

//创建Axios实例
const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 15000,
})

//Axios的请求拦截器
request.interceptors.request.use(
  (config) => {
    const user = useUserStore()
    if (user.token) {
      config.headers.set('Authorization', `Bearer ${user.token}`)
    }
    if (config.data instanceof FormData) {
      config.headers.delete('Content-Type')
    }
    return config
  },
  (error: unknown) => {
    ElMessage.error('请求发起失败，请稍后重试')
    return Promise.reject(error)
  },
)

//Axios的响应拦截器
request.interceptors.response.use(
  //on success
  (response) => {
    if (response.config.responseType === 'blob') {
      return response.data
    }
    const body = response.data as Result<unknown>
    if (body && typeof body.code === 'number' && body.code !== SUCCESS_CODE) {
      ElMessage.error(body.msg || '请求失败')
      return Promise.reject(new Error(body.msg || `code ${body.code}`))
    }
    return body.data
  },
  //on failure
  (error: AxiosError<Result<unknown>>) => {
    if (error.response?.status === UNAUTHORIZED_STATUS) {
      useUserStore().clear()
      ElMessage.error('登录已过期，请重新登录')
      if (window.location.pathname !== '/login') {
        window.location.assign('/login')
      }
    } else {
      const status = error.response?.status
      const message =
        error.response?.data?.msg ||
        (status !== undefined ? HTTP_ERROR_MESSAGES[status] : undefined) ||
        (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : undefined) ||
        (!error.response ? '网络连接失败，请检查网络' : undefined) ||
        error.message ||
        '请求失败'
      ElMessage.error(message)
    }
    return Promise.reject(error)
  },
)

export default request
