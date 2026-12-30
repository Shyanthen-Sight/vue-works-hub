import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { LoginUser, SessionPayload } from '@/types'

const TOKEN_KEY = 'vwh_token'
const ROLE_KEY = 'vwh_role'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem(TOKEN_KEY) ?? '')
  const userId = ref<number | null>(null)
  const username = ref<string>('')
  const realName = ref<string>('')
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

  /** 契约 1.2：刷新后用 /api/auth/me 的权威结果同步用户态，不覆盖本地 token */
  function syncFromMe(info: LoginUser): void {
    userId.value = info.userId
    username.value = info.username
    realName.value = info.realName
    role.value = info.role
    localStorage.setItem(ROLE_KEY, info.role)
  }

  /** 服务端身份无法确认时清掉缓存角色，避免仅凭 localStorage 判断权限 */
  function invalidateRole(): void {
    role.value = ''
    localStorage.removeItem(ROLE_KEY)
  }

  /** 401 时调用：清登录态并移除本地 token */
  function clear(): void {
    token.value = ''
    userId.value = null
    username.value = ''
    realName.value = ''
    role.value = ''
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(ROLE_KEY)
  }

  return {
    token,
    userId,
    username,
    realName,
    role,
    setSession,
    syncFromMe,
    invalidateRole,
    clear,
  }
})
