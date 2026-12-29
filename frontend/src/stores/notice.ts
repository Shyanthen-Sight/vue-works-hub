import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUnreadNoticeCount } from '@/api/notice'
import { useUserStore } from './user'

/** 侧栏公告未读红点的共享状态：公告页发生发布 / 删除 / 已读确认后调用 refreshUnreadCount 同步 */
export const useNoticeStore = defineStore('notice', () => {
  const user = useUserStore()
  const unreadCount = ref(0)

  async function refreshUnreadCount(): Promise<void> {
    if (!user.token) {
      unreadCount.value = 0
      return
    }
    try {
      unreadCount.value = await getUnreadNoticeCount()
    } catch {
      // 接口失败不阻塞页面，红点归零
      unreadCount.value = 0
    }
  }

  return { unreadCount, refreshUnreadCount }
})
