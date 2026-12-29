import Mock from 'mockjs'
import type { UserItem } from '@/types'
import { mockResult, mockUser } from './shared'

// 角色管理演示数据（字段与 4.16 UserItem 一致）
export const mockUsers: UserItem[] = [
  { id: 1, username: '20230001', realName: '张三', role: 'admin', createTime: '2026-12-01 09:00:00' },
  { id: 2, username: '900001', realName: '张明', role: 'admin', createTime: '2026-12-02 10:15:00' },
  { id: 3, username: '20210101', realName: '王小明', role: 'student', createTime: '2026-12-09 10:00:00' },
  { id: 4, username: '20210102', realName: '李小红', role: 'student', createTime: '2026-12-09 10:05:00' },
  { id: 5, username: '20210103', realName: '赵小刚', role: 'student', createTime: '2026-12-10 08:30:00' },
  { id: 6, username: '20210104', realName: '钱小雪', role: 'student', createTime: '2026-12-11 14:20:00' },
  { id: 7, username: '20210105', realName: '孙小宇', role: 'student', createTime: '2026-12-12 16:45:00' },
  { id: 53, username: '250223101148', realName: '徐源振', role: 'student', createTime: '2026-12-20 09:00:00' },
]

export function setupUserMock(): void {
  // 3.11.1 GET /api/users 用户分页列表（admin；keyword 模糊匹配 username / realName，role 精确筛选）
  Mock.mock(/\/api\/users(\?.*)?$/, 'get', (options) => {
    const url = new URL(options.url, window.location.origin)
    const pageNum = Number(url.searchParams.get('pageNum') ?? 1)
    const pageSize = Number(url.searchParams.get('pageSize') ?? 10)
    const keyword = url.searchParams.get('keyword')?.trim()
    const role = url.searchParams.get('role')

    let list = [...mockUsers]
    if (keyword) {
      list = list.filter(
        (u) => u.username.includes(keyword) || u.realName.includes(keyword),
      )
    }
    if (role) list = list.filter((u) => u.role === role)
    // 固定排序：create_time DESC, id DESC
    list.sort((a, b) => b.createTime.localeCompare(a.createTime) || b.id - a.id)

    const start = (pageNum - 1) * pageSize
    return mockResult({ total: list.length, list: list.slice(start, start + pageSize) })
  })

  // 3.11.2 PUT /api/users/{id}/role 修改用户角色（admin）
  // 注意：Mock 环境无法真正吊销 token，仅模拟角色写入与三条护栏
  Mock.mock(/\/api\/users\/(\d+)\/role$/, 'put', (options) => {
    const id = Number(options.url.match(/\/users\/(\d+)\/role$/)?.[1])
    const body = JSON.parse(options.body ?? '{}')
    const role = body.role

    if (role !== 'student' && role !== 'admin') {
      return { code: 0, msg: '角色只能为 student 或 admin', data: null }
    }
    const target = mockUsers.find((u) => u.id === id)
    if (!target) return { code: 0, msg: '用户不存在', data: null }
    if (target.id === mockUser.userId) {
      return { code: 0, msg: '不能修改自己的角色', data: null }
    }
    if (target.role === 'admin' && role === 'student') {
      const adminCount = mockUsers.filter((u) => u.role === 'admin').length
      if (adminCount <= 1) {
        return { code: 0, msg: '系统至少保留一名管理员', data: null }
      }
    }
    target.role = role
    return mockResult(null)
  })
}
