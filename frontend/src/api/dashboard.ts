import request from '@/utils/request'
import type { Dashboard } from '@/types'

/* 3.8 看板模块 */

// 3.8.1 看板统计（登录用户均可访问）
export function getDashboardStatistics(): Promise<Dashboard> {
  return request.get('/dashboard/statistics') as unknown as Promise<Dashboard>
}
