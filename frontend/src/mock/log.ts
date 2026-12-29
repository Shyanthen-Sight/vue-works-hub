import Mock from 'mockjs'
import type { LoginLog, OperationLog } from '@/types'
import { mockResult } from './shared'

// 登录日志演示数据（字段与 4.17 LoginLog 一致）
export const mockLoginLogs: LoginLog[] = [
  { id: 1024, userId: 53, username: '250223101148', realName: '徐源振', role: 'student', type: 'login', success: true, msg: 'success', ip: '10.209.164.72', createTime: '2026-12-29 09:12:33' },
  { id: 1023, userId: null, username: '250223101148', realName: null, role: null, type: 'login', success: false, msg: '账号或密码错误', ip: '10.209.164.72', createTime: '2026-12-29 09:11:58' },
  { id: 1022, userId: 1, username: '20230001', realName: '张三', role: 'admin', type: 'login', success: true, msg: 'success', ip: '10.209.164.31', createTime: '2026-12-29 08:50:10' },
  { id: 1021, userId: 1, username: '20230001', realName: '张三', role: 'admin', type: 'logout', success: true, msg: 'success', ip: '10.209.164.31', createTime: '2026-12-28 22:14:05' },
  { id: 1020, userId: 3, username: '20210101', realName: '王小明', role: 'student', type: 'login', success: true, msg: 'success', ip: '10.209.164.88', createTime: '2026-12-28 19:02:44' },
  { id: 1019, userId: null, username: '20210101', realName: null, role: null, type: 'login', success: false, msg: '账号或密码错误', ip: '10.209.164.88', createTime: '2026-12-28 19:02:11' },
  { id: 1018, userId: 2, username: '900001', realName: '张明', role: 'admin', type: 'login', success: true, msg: 'success', ip: '10.209.164.10', createTime: '2026-12-28 15:30:22' },
  { id: 1017, userId: 3, username: '20210101', realName: '王小明', role: 'student', type: 'logout', success: true, msg: 'success', ip: '10.209.164.88', createTime: '2026-12-27 21:45:09' },
  { id: 1016, userId: null, username: '250223101148', realName: null, role: null, type: 'login', success: false, msg: '账号或密码错误', ip: '10.209.164.72', createTime: '2026-12-27 09:05:31' },
  { id: 1015, userId: 53, username: '250223101148', realName: '徐源振', role: 'student', type: 'login', success: true, msg: 'success', ip: '10.209.164.72', createTime: '2026-12-27 09:04:52' },
]

// 操作日志演示数据（字段与 4.18 OperationLog 一致）
export const mockOperationLogs: OperationLog[] = [
  { id: 2048, userId: 2, username: '900001', realName: '张明', role: 'admin', module: '公告', action: '发布公告', method: 'POST', uri: '/api/notices', params: '{"title":"期末作品提交通知","isPinned":true}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 38, ip: '10.209.164.72', createTime: '2026-12-29 09:20:11' },
  { id: 2047, userId: 2, username: '900001', realName: '张明', role: 'admin', module: '公告', action: '删除公告', method: 'DELETE', uri: '/api/notices/12', params: null, success: false, code: 0, msg: '公告不存在', httpStatus: 200, durationMs: 12, ip: '10.209.164.72', createTime: '2026-12-29 09:18:42' },
  { id: 2046, userId: 2, username: '900001', realName: '张明', role: 'admin', module: '角色', action: '修改用户角色', method: 'PUT', uri: '/api/users/53/role', params: '{"role":"admin"}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 24, ip: '10.209.164.72', createTime: '2026-12-29 09:15:07' },
  { id: 2045, userId: 2, username: '900001', realName: '张明', role: 'admin', module: '角色', action: '修改用户角色', method: 'PUT', uri: '/api/users/1/role', params: '{"role":"student"}', success: false, code: 0, msg: '系统至少保留一名管理员', httpStatus: 200, durationMs: 9, ip: '10.209.164.72', createTime: '2026-12-29 09:14:22' },
  { id: 2044, userId: 1, username: '20230001', realName: '张三', role: 'admin', module: '公告', action: '编辑公告', method: 'PUT', uri: '/api/notices/1', params: '{"title":"期末作品提交通知（修订）"}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 31, ip: '10.209.164.31', createTime: '2026-12-28 22:10:03' },
  { id: 2043, userId: 1, username: '20230001', realName: '张三', role: 'admin', module: '公告', action: '设置置顶', method: 'PUT', uri: '/api/notices/1/pin', params: '{"isPinned":true}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 15, ip: '10.209.164.31', createTime: '2026-12-28 22:08:47' },
  { id: 2042, userId: 2, username: '900001', realName: '张明', role: 'admin', module: '任务', action: '布置任务', method: 'POST', uri: '/api/tasks', params: '{"title":"Vue 期末大作业","deadline":"2026-12-31 23:59:59"}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 42, ip: '10.209.164.10', createTime: '2026-12-28 16:20:00' },
  { id: 2041, userId: 2, username: '900001', realName: '张明', role: 'admin', module: '任务', action: '删除任务', method: 'DELETE', uri: '/api/tasks/9', params: null, success: false, code: 0, msg: '该任务下已有作品，不可删除', httpStatus: 200, durationMs: 11, ip: '10.209.164.10', createTime: '2026-12-28 16:18:30' },
  { id: 2040, userId: 53, username: '250223101148', realName: '徐源振', role: 'student', module: '作品', action: '提交作品', method: 'POST', uri: '/api/works', params: '{"taskId":1,"title":"作品管理系统"}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 56, ip: '10.209.164.72', createTime: '2026-12-28 14:05:18' },
  { id: 2039, userId: 53, username: '250223101148', realName: '徐源振', role: 'student', module: '文件', action: '上传文件', method: 'POST', uri: '/api/files/upload', params: '{"fileName":"作品.zip","size":2048000,"type":"zip"}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 138, ip: '10.209.164.72', createTime: '2026-12-28 14:05:02' },
  { id: 2038, userId: 1, username: '20230001', realName: '张三', role: 'admin', module: '分类标签', action: '新增标签', method: 'POST', uri: '/api/tags', params: '{"name":"Vue3"}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 18, ip: '10.209.164.31', createTime: '2026-12-28 11:32:25' },
  { id: 2037, userId: 2, username: '900001', realName: '张明', role: 'admin', module: '评分', action: '提交评分', method: 'POST', uri: '/api/works/12/scores', params: '{"design":90,"function":85,"innovation":88,"experience":92}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 27, ip: '10.209.164.10', createTime: '2026-12-28 10:12:40' },
  { id: 2036, userId: 3, username: '20210101', realName: '王小明', role: 'student', module: '评论', action: '发表评论', method: 'POST', uri: '/api/works/12/comments', params: '{"content":"界面很清晰"}', success: true, code: 1, msg: 'success', httpStatus: 200, durationMs: 22, ip: '10.209.164.88', createTime: '2026-12-27 20:41:09' },
  { id: 2035, userId: 3, username: '20210101', realName: '王小明', role: 'student', module: '作品', action: '下架作品', method: 'PUT', uri: '/api/works/10/status', params: '{"status":"offline"}', success: false, code: 0, msg: '无权限执行该操作', httpStatus: 403, durationMs: 7, ip: '10.209.164.88', createTime: '2026-12-27 20:38:55' },
]

// 解析分页参数
function readPage(url: URL): { pageNum: number; pageSize: number } {
  const pageNum = Number(url.searchParams.get('pageNum') ?? 1)
  const pageSize = Math.min(Number(url.searchParams.get('pageSize') ?? 10), 100)
  return { pageNum, pageSize }
}

// 布尔筛选参数：'true' / 'false' / 不传
function matchSuccess(param: string | null, success: boolean): boolean {
  if (param === 'true') return success
  if (param === 'false') return !success
  return true
}

export function setupLogMock(): void {
  // 3.12.1 GET /api/logs/login 登录日志分页列表（admin）
  Mock.mock(/\/api\/logs\/login(\?.*)?$/, 'get', (options) => {
    const url = new URL(options.url, window.location.origin)
    const { pageNum, pageSize } = readPage(url)
    const keyword = url.searchParams.get('keyword')?.trim()
    const type = url.searchParams.get('type')
    const success = url.searchParams.get('success')
    const startTime = url.searchParams.get('startTime')
    const endTime = url.searchParams.get('endTime')

    let list = [...mockLoginLogs]
    if (keyword) {
      list = list.filter(
        (l) => l.username.includes(keyword) || (l.realName ?? '').includes(keyword),
      )
    }
    if (type) list = list.filter((l) => l.type === type)
    list = list.filter((l) => matchSuccess(success, l.success))
    // 时间格式固定 yyyy-MM-dd HH:mm:ss，可直接按字符串比较（区间含两端）
    if (startTime) list = list.filter((l) => l.createTime >= startTime)
    if (endTime) list = list.filter((l) => l.createTime <= endTime)
    list.sort((a, b) => b.createTime.localeCompare(a.createTime) || b.id - a.id)

    const start = (pageNum - 1) * pageSize
    return mockResult({ total: list.length, list: list.slice(start, start + pageSize) })
  })

  // 3.12.2 GET /api/logs/operation 操作日志分页列表（admin）
  Mock.mock(/\/api\/logs\/operation(\?.*)?$/, 'get', (options) => {
    const url = new URL(options.url, window.location.origin)
    const { pageNum, pageSize } = readPage(url)
    const keyword = url.searchParams.get('keyword')?.trim()
    const module = url.searchParams.get('module')
    const method = url.searchParams.get('method')
    const success = url.searchParams.get('success')
    const startTime = url.searchParams.get('startTime')
    const endTime = url.searchParams.get('endTime')

    let list = [...mockOperationLogs]
    if (keyword) {
      list = list.filter(
        (l) =>
          l.username.includes(keyword) ||
          l.realName.includes(keyword) ||
          l.action.includes(keyword),
      )
    }
    if (module) list = list.filter((l) => l.module === module)
    if (method) list = list.filter((l) => l.method === method)
    list = list.filter((l) => matchSuccess(success, l.success))
    if (startTime) list = list.filter((l) => l.createTime >= startTime)
    if (endTime) list = list.filter((l) => l.createTime <= endTime)
    list.sort((a, b) => b.createTime.localeCompare(a.createTime) || b.id - a.id)

    const start = (pageNum - 1) * pageSize
    return mockResult({ total: list.length, list: list.slice(start, start + pageSize) })
  })
}
