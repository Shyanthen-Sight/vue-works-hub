import Mock from 'mockjs'
import type { Dashboard } from '@/types'
import { mockResult } from './shared'

// 看板演示数据（字段与 4.9 Dashboard 一致）
const mockDashboard: Dashboard = {
  workTotal: 120,
  pendingCount: 18,
  passedCount: 76,
  excellentCount: 26,
  monthlyTrend: [
    { month: '2026-07', count: 8 },
    { month: '2026-08', count: 12 },
    { month: '2026-09', count: 15 },
    { month: '2026-10', count: 19 },
    { month: '2026-11', count: 28 },
    { month: '2026-12', count: 38 },
  ],
  categoryDistribution: [
    { name: '前端开发', value: 42 },
    { name: '后端开发', value: 28 },
    { name: '数据可视化', value: 20 },
    { name: '移动应用', value: 18 },
    { name: '工具脚本', value: 12 },
  ],
  hotRanking: [
    { workId: 5, title: '统一请求层封装', viewCount: 410, likeCount: 35 },
    { workId: 1, title: '校园二手交易平台', viewCount: 320, likeCount: 26 },
    { workId: 6, title: '销售数据大屏', viewCount: 255, likeCount: 19 },
    { workId: 2, title: '在线博客系统', viewCount: 180, likeCount: 12 },
    { workId: 9, title: '路由权限控制方案', viewCount: 140, likeCount: 11 },
  ],
  tagCloud: [
    { name: 'Vue', value: 36 },
    { name: 'Web', value: 29 },
    { name: 'Java', value: 24 },
    { name: 'ECharts', value: 18 },
    { name: '小程序', value: 12 },
    { name: 'Spring Boot', value: 10 },
  ],
}

export function setupDashboardMock(): void {
  // 3.8.1 GET /api/dashboard/statistics 看板统计（登录用户均可访问）
  Mock.mock(/\/api\/dashboard\/statistics(\?.*)?$/, 'get', () => mockResult(mockDashboard))
}
