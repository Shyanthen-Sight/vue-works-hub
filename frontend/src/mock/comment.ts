import Mock from 'mockjs'
import type { Comment } from '@/types'
import { mockResult, mockUser } from './shared'

// 评论演示数据（字段与 4.6 Comment 一致，workId 关联 mock/work.ts 的作品）
export const mockComments: Comment[] = [
  { id: 101, workId: 1, userId: 3, username: '20210101', content: '功能完整，交互很流畅。', createTime: '2026-12-10 09:15:00' },
  { id: 102, workId: 1, userId: 4, username: '20210102', content: '建议补充一下移动端适配。', createTime: '2026-12-11 14:32:00' },
  { id: 103, workId: 1, userId: 2, username: '900001', content: '页面结构清晰，评分已更新。', createTime: '2026-12-12 10:05:00' },
  { id: 104, workId: 2, userId: 5, username: '20210103', content: 'Markdown 渲染效果不错。', createTime: '2026-12-12 16:20:00' },
  { id: 105, workId: 5, userId: 3, username: '20210101', content: '拦截器与错误码处理写得很规范。', createTime: '2026-12-14 11:48:00' },
  { id: 106, workId: 9, userId: 4, username: '20210102', content: '路由权限控制这块值得参考。', createTime: '2026-12-17 08:40:00' },
]

let nextCommentId = 107

export function setupCommentMock(): void {
  // 3.5.1 GET /api/comments?workId=... 按作品分页查评论（workId 必填，时间倒序）
  Mock.mock(/\/api\/comments(\?.*)?$/, 'get', (options) => {
    const url = new URL(options.url, window.location.origin)
    const workId = url.searchParams.get('workId')
    const pageNum = Number(url.searchParams.get('pageNum') ?? 1)
    const pageSize = Number(url.searchParams.get('pageSize') ?? 10)

    if (!workId) {
      return { code: 0, msg: 'workId 不能为空', data: null }
    }

    let list = mockComments.filter((c) => c.workId === Number(workId))
    // 固定排序：create_time DESC, id DESC
    list.sort((a, b) => b.createTime.localeCompare(a.createTime) || b.id - a.id)
    const start = (pageNum - 1) * pageSize
    return mockResult({ total: list.length, list: list.slice(start, start + pageSize) })
  })

  // 3.5.2 POST /api/comments 发表评论，返回新评论 id
  Mock.mock('/api/comments', 'post', (options) => {
    const body = JSON.parse(options.body ?? '{}') as { workId?: number; content?: string }
    const content = body.content?.trim()
    if (!body.workId) return { code: 0, msg: '作品不能为空', data: null }
    if (!content) return { code: 0, msg: '评论内容不能为空', data: null }

    const now = new Date()
    const pad = (n: number) => String(n).padStart(2, '0')
    const createTime = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`

    const created: Comment = {
      id: nextCommentId++,
      workId: body.workId,
      userId: mockUser.userId,
      username: mockUser.username,
      content,
      createTime,
    }
    mockComments.unshift(created)
    return mockResult(created.id)
  })

  // 3.5.3 DELETE /api/comments/{id} 删除评论（admin）
  Mock.mock(/\/api\/comments\/\d+$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/comments\/(\d+)$/)?.[1])
    const index = mockComments.findIndex((c) => c.id === id)
    if (index === -1) return { code: 0, msg: '评论不存在', data: null }
    mockComments.splice(index, 1)
    return mockResult(null)
  })
}
