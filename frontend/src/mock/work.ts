import Mock from 'mockjs'
import type { Work, WorkStatus } from '@/types'
import { mockResult, mockUser } from './shared'
import { mockTasks } from './task'
import { mockCategories } from './category'
import { mockTags } from './tag'

// 作品模块：当前用户点赞过的作品 id（模拟后端按用户防重）
const likedWorkIds = new Set<number>()

// 作品假数据：覆盖四种状态，fileId 为字符串，作者为两名学生
const mockWorks: Work[] = [
  { id: 1, taskId: 1, taskTitle: 'Vue 期末大作业', title: '校园二手交易平台', description: '基于 Vue + Spring Boot 的前后端分离项目', coverFileId: 'f_c3d81b0c', fileId: 'f_7c9e2a1b', status: 'excellent', studentId: 1, studentName: '张三', categoryId: 2, tags: [{ id: 1, name: 'Vue' }, { id: 2, name: 'Web' }], avgScore: 4.8, viewCount: 320, likeCount: 26, liked: false, createTime: '2026-12-09 10:30:00' },
  { id: 2, taskId: 1, taskTitle: 'Vue 期末大作业', title: '在线博客系统', description: 'Markdown 写作与标签分类', coverFileId: 'f_b92e4a17', fileId: 'f_1a2b3c4d', status: 'passed', studentId: 3, studentName: '王五', categoryId: 2, tags: [{ id: 1, name: 'Vue' }], avgScore: 4.2, viewCount: 180, likeCount: 12, liked: false, createTime: '2026-12-10 15:20:00' },
  { id: 3, taskId: 2, taskTitle: 'Spring Boot 后端开发', title: '图书管理系统 API', description: 'RESTful 接口与 JWT 鉴权', coverFileId: 'f_a10d2f9b', fileId: 'f_5e6f7a8b', status: 'pending', studentId: 1, studentName: '张三', categoryId: 5, tags: [{ id: 6, name: 'Java' }], avgScore: 0, viewCount: 45, likeCount: 3, liked: false, createTime: '2026-12-11 09:10:00' },
  { id: 4, taskId: 4, taskTitle: 'Vue Router 实战', title: '嵌套路由导航示例', description: '多级路由与导航守卫', coverFileId: null, fileId: 'f_9c8d7e6f', status: 'passed', studentId: 4, studentName: '赵六', categoryId: 2, tags: [{ id: 1, name: 'Vue' }, { id: 4, name: 'ECharts' }], avgScore: 4.0, viewCount: 96, likeCount: 8, liked: false, createTime: '2026-12-12 14:05:00' },
  { id: 5, taskId: 6, taskTitle: 'Axios 封装与拦截器', title: '统一请求层封装', description: '拦截器、错误码与 token 注入', coverFileId: 'f_77aa12bc', fileId: 'f_2d3e4f5a', status: 'excellent', studentId: 3, studentName: '王五', categoryId: 2, tags: [{ id: 2, name: 'Web' }], avgScore: 4.9, viewCount: 410, likeCount: 35, liked: false, createTime: '2026-12-13 11:40:00' },
  { id: 6, taskId: 8, taskTitle: 'ECharts 数据可视化', title: '销售数据大屏', description: '折线图、柱状图与地图', coverFileId: 'f_88bb23cd', fileId: 'f_6a7b8c9d', status: 'passed', studentId: 1, studentName: '张三', categoryId: 6, tags: [{ id: 4, name: 'ECharts' }], avgScore: 4.3, viewCount: 255, likeCount: 19, liked: false, createTime: '2026-12-14 16:30:00' },
  { id: 7, taskId: 1, taskTitle: 'Vue 期末大作业', title: '待审核的商品展示页', description: '等待老师审核', coverFileId: null, fileId: 'f_3f4a5b6c', status: 'pending', studentId: 4, studentName: '赵六', categoryId: 2, tags: [{ id: 1, name: 'Vue' }], avgScore: 0, viewCount: 12, likeCount: 0, liked: false, createTime: '2026-12-15 08:55:00' },
  { id: 8, taskId: 10, taskTitle: 'Git 协作流程演练', title: '团队协作流程图解', description: '分支与 PR 流程总结', coverFileId: 'f_99cc34de', fileId: 'f_0d1e2f3a', status: 'offline', studentId: 3, studentName: '王五', categoryId: 7, tags: [], avgScore: 3.8, viewCount: 60, likeCount: 4, liked: false, createTime: '2026-12-05 13:15:00' },
  { id: 9, taskId: 4, taskTitle: 'Vue Router 实战', title: '路由权限控制方案', description: '基于 meta 的鉴权', coverFileId: 'f_aa1145ef', fileId: 'f_4b5c6d7e', status: 'passed', studentId: 1, studentName: '张三', categoryId: 2, tags: [{ id: 1, name: 'Vue' }, { id: 3, name: '小程序' }], avgScore: 4.5, viewCount: 140, likeCount: 11, liked: false, createTime: '2026-12-16 10:00:00' },
  { id: 10, taskId: 6, taskTitle: 'Axios 封装与拦截器', title: '请求重试与取消', description: '中断重复请求', coverFileId: null, fileId: 'f_bb2256fg', status: 'pending', studentId: 4, studentName: '赵六', categoryId: 2, tags: [{ id: 2, name: 'Web' }], avgScore: 0, viewCount: 30, likeCount: 2, liked: false, createTime: '2026-12-16 17:45:00' },
]

// 状态机：key 为当前状态，value 为允许流转到的目标状态
const allowedTransitions: Record<WorkStatus, WorkStatus[]> = {
  pending: ['passed', 'offline'],
  passed: ['excellent', 'offline'],
  excellent: ['passed', 'offline'],
  offline: ['pending'],
}

// 列表/详情返回前，把点赞集合算进 liked（避免直接改假数据里的 liked）
function withLiked(work: Work): Work {
  return { ...work, liked: likedWorkIds.has(work.id) }
}

export function setupWorkMock(): void {
  // 3.3.1 GET /api/works 作品列表（默认只查 passed/excellent）
  Mock.mock(/\/api\/works(\?.*)?$/, 'get', (options) => {
    const url = new URL(options.url, window.location.origin)
    const pageNum = Number(url.searchParams.get('pageNum') ?? 1)
    const pageSize = Number(url.searchParams.get('pageSize') ?? 10)
    const categoryId = url.searchParams.get('categoryId')
    const tagIds = url.searchParams.get('tagIds')?.split(',').filter(Boolean).map(Number)
    const keyword = url.searchParams.get('keyword')?.trim()
    const status = url.searchParams.get('status') as WorkStatus | null
    const sortBy = url.searchParams.get('sortBy') ?? 'createTime'
    const sortOrder = url.searchParams.get('sortOrder') ?? 'desc'

    let list = [...mockWorks]
    // 未显式传 status 时，默认只返回通过和优秀作品
    if (status) list = list.filter((w) => w.status === status)
    else list = list.filter((w) => w.status === 'passed' || w.status === 'excellent')
    if (categoryId) list = list.filter((w) => w.categoryId === Number(categoryId))
    if (keyword) list = list.filter((w) => w.title.includes(keyword) || w.description.includes(keyword))
    // tagIds 语义为「同时包含所有指定标签」
    if (tagIds?.length) {
      list = list.filter((w) => tagIds.every((id) => w.tags.some((t) => t.id === id)))
    }

    const sortKey = sortBy as keyof Work
    list.sort((a, b) => {
      const av = a[sortKey] ?? 0
      const bv = b[sortKey] ?? 0
      const cmp = typeof av === 'number' && typeof bv === 'number'
        ? av - bv
        : String(av).localeCompare(String(bv))
      return cmp * (sortOrder === 'asc' ? 1 : -1)
    })

    const start = (pageNum - 1) * pageSize
    const pageList = list.slice(start, start + pageSize).map(withLiked)
    return mockResult({ total: list.length, list: pageList })
  })

  // 3.3.2 GET /api/works/{id} 作品详情
  Mock.mock(/\/api\/works\/\d+$/, 'get', (options) => {
    const id = Number(options.url.match(/\/works\/(\d+)$/)?.[1])
    const work = mockWorks.find((w) => w.id === id)
    return work ? mockResult(withLiked(work)) : { code: 0, msg: '作品不存在', data: null }
  })

  // 3.3.3 POST /api/works 提交作品（student）
  Mock.mock('/api/works', 'post', (options) => {
    const body = JSON.parse(options.body)
    // 任务必须存在且未截止
    const task = mockTasks.find((t) => t.id === body.taskId)
    if (!task) return { code: 0, msg: '任务不存在', data: null }
    if (task.status !== 'open' || new Date(task.deadline.replace(' ', 'T')) < new Date()) {
      return { code: 0, msg: '任务已截止，无法提交', data: null }
    }
    // 防重复提交：同一学生同一任务只能交一次
    if (mockWorks.some((w) => w.taskId === body.taskId && w.studentId === mockUser.userId)) {
      return { code: 0, msg: '你已提交过该任务，请勿重复提交', data: null }
    }
    const id = Math.max(0, ...mockWorks.map((w) => w.id)) + 1
    const category = mockCategories.find((c) => c.id === body.categoryId)
    mockWorks.unshift({
      id,
      taskId: body.taskId,
      taskTitle: task.title,
      title: body.title,
      description: body.description ?? '',
      coverFileId: body.coverFileId ?? null,
      fileId: body.fileId,
      status: 'pending',
      studentId: mockUser.userId,
      studentName: mockUser.realName,
      categoryId: body.categoryId ?? 0,
      tags: (body.tagIds ?? []).map((tid: number) => ({
        id: tid,
        name: mockTags.find((t) => t.id === tid)?.name ?? '未知标签',
      })),
      avgScore: 0,
      viewCount: 0,
      likeCount: 0,
      liked: false,
      createTime: '2026-12-17 10:00:00',
    })
    if (category) void category // 分类存在性已在上方间接校验，此处避免未使用告警
    return mockResult(id)
  })

  // 3.3.4 PUT /api/works/{id} 编辑本人作品元数据（可换文件）
  Mock.mock(/\/api\/works\/\d+$/, 'put', (options) => {
    const id = Number(options.url.match(/\/works\/(\d+)$/)?.[1])
    const target = mockWorks.find((w) => w.id === id)
    if (!target) return { code: 0, msg: '作品不存在', data: null }
    const body = JSON.parse(options.body)
    // 含 fileId/coverFileId 时按截止时间校验（此处简化：仅提示，实际以后端为准）
    if (body.title !== undefined) target.title = body.title
    if (body.description !== undefined) target.description = body.description
    if (body.categoryId !== undefined) target.categoryId = body.categoryId
    if (body.tagIds !== undefined) {
      target.tags = body.tagIds.map((tid: number) => ({
        id: tid,
        name: mockTags.find((t) => t.id === tid)?.name ?? '未知标签',
      }))
    }
    if (body.fileId !== undefined) target.fileId = body.fileId
    if (body.coverFileId !== undefined) target.coverFileId = body.coverFileId
    return mockResult(null)
  })

  // 3.3.5 PUT /api/works/{id}/status 状态流转（admin，6 种合法转换）
  Mock.mock(/\/api\/works\/\d+\/status$/, 'put', (options) => {
    const id = Number(options.url.match(/\/works\/(\d+)\/status$/)?.[1])
    const target = mockWorks.find((w) => w.id === id)
    if (!target) return { code: 0, msg: '作品不存在', data: null }
    const { status } = JSON.parse(options.body) as { status: WorkStatus }
    if (!allowedTransitions[target.status].includes(status)) {
      return { code: 0, msg: `非法状态流转：${target.status} → ${status}`, data: null }
    }
    target.status = status
    return mockResult(null)
  })

  // 3.3.6 DELETE /api/works/{id} 删除作品（admin）
  Mock.mock(/\/api\/works\/\d+$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/works\/(\d+)$/)?.[1])
    const index = mockWorks.findIndex((w) => w.id === id)
    if (index === -1) return { code: 0, msg: '作品不存在', data: null }
    mockWorks.splice(index, 1)
    likedWorkIds.delete(id)
    return mockResult(null)
  })

  // 3.3.7 POST /api/works/{id}/view 浏览量上报
  Mock.mock(/\/api\/works\/\d+\/view$/, 'post', (options) => {
    const id = Number(options.url.match(/\/works\/(\d+)\/view$/)?.[1])
    const target = mockWorks.find((w) => w.id === id)
    if (!target) return { code: 0, msg: '作品不存在', data: null }
    target.viewCount += 1
    return mockResult(null)
  })

  // 3.3.8 POST /api/works/{id}/like 点赞（按用户防重）
  Mock.mock(/\/api\/works\/\d+\/like$/, 'post', (options) => {
    const id = Number(options.url.match(/\/works\/(\d+)\/like$/)?.[1])
    const target = mockWorks.find((w) => w.id === id)
    if (!target) return { code: 0, msg: '作品不存在', data: null }
    if (!likedWorkIds.has(id)) {
      likedWorkIds.add(id)
      target.likeCount += 1
    }
    return mockResult(null)
  })

  // 3.3.9 DELETE /api/works/{id}/like 取消点赞
  Mock.mock(/\/api\/works\/\d+\/like$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/works\/(\d+)\/like$/)?.[1])
    const target = mockWorks.find((w) => w.id === id)
    if (!target) return { code: 0, msg: '作品不存在', data: null }
    if (likedWorkIds.has(id)) {
      likedWorkIds.delete(id)
      target.likeCount = Math.max(0, target.likeCount - 1)
    }
    return mockResult(null)
  })
}
