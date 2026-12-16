import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { SessionPayload } from '@/types'

const TOKEN_KEY = 'vwh_token'
const ROLE_KEY = 'vwh_role'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem(TOKEN_KEY) ?? '')
  const userId = ref<number | null>(null)
  const role = ref<string>(localStorage.getItem(ROLE_KEY) ?? '')

  // 保存登录持久会话信息
  function setSession(payload: SessionPayload): void {
    token.value = payload.token
    localStorage.setItem(TOKEN_KEY, payload.token)
    if (payload.userId !== undefined) userId.value = payload.userId
    if (payload.role !== undefined) {
      role.value = payload.role
      localStorage.setItem(ROLE_KEY, payload.role)
    }
  }

  /** 401 时调用：清登录态并移除本地 token */
  function clear(): void {
    token.value = ''
    userId.value = null
    role.value = ''
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(ROLE_KEY)
  }

  return { token, userId, role, setSession, clear }
})
