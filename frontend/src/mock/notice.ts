import Mock from 'mockjs'
import type { Notice, NoticeAttachment, NoticeReader } from '@/types'
import { mockResult, mockUser } from './shared'
import { mockUsers } from './user'

type MockNoticeRecord = Omit<
  Notice,
  'readCount' | 'totalUserCount' | 'confirmed' | 'confirmTime'
> & { deleted: boolean }

// 公告演示数据（字段与 4.13 Notice 一致，deleted 仅用于 Mock 内部逻辑删除）
const mockNotices: MockNoticeRecord[] = [
  {
    id: 1,
    title: '期末作品提交通知',
    content: '<p>请于 12 月 31 日前提交作品压缩包，逾期不予受理。</p>',
    isPinned: true,
    creatorId: 2,
    creatorName: '张明',
    attachments: [
      { fileId: 'f_20261229001', fileName: '提交说明.pdf', type: 'attachment', size: 20480 },
    ],
    createTime: '2026-12-28 09:00:00',
    updateTime: '2026-12-28 09:00:00',
    deleted: false,
  },
  {
    id: 2,
    title: '关于课程设计答辩安排的通知',
    content: '<p>答辩时间为 1 月 5 日，具体分组另行公布。</p>',
    isPinned: true,
    creatorId: 1,
    creatorName: '张三',
    attachments: [],
    createTime: '2026-12-29 09:00:00',
    updateTime: '2026-12-29 09:00:00',
    deleted: false,
  },
  {
    id: 3,
    title: '作品评分标准说明',
    content: '<p>按设计、功能、创新、体验四维评分，各 25 分。</p>',
    isPinned: false,
    creatorId: 2,
    creatorName: '张明',
    attachments: [],
    createTime: '2026-12-27 16:30:00',
    updateTime: '2026-12-27 16:30:00',
    deleted: false,
  },
  {
    id: 4,
    title: '机房开放时间调整公告',
    content: '<p>本周六机房开放时间调整为 8:00-18:00。</p>',
    isPinned: false,
    creatorId: 1,
    creatorName: '张三',
    attachments: [],
    createTime: '2026-12-28 10:00:00',
    updateTime: '2026-12-28 10:00:00',
    deleted: false,
  },
  {
    id: 5,
    title: '优秀作品展投票开启',
    content: '<p>请各位同学于 12 月 30 日前完成投票。</p>',
    isPinned: false,
    creatorId: 2,
    creatorName: '张明',
    attachments: [],
    createTime: '2026-12-28 11:00:00',
    updateTime: '2026-12-28 11:00:00',
    deleted: false,
  },
]

// 已确认名单：noticeId -> userId 集合
const confirmedBy = new Map<number, Set<number>>([
  [1, new Set([1, 2, 3, 53])],
  [2, new Set([1, 2])],
  [3, new Set([53])],
  [4, new Set()],
  [5, new Set([1])],
])

// 确认时间：key 为 `${noticeId}:${userId}`；重复确认不刷新
const confirmTimes = new Map<string, string>([
  ['1:1', '2026-12-28 10:12:00'],
  ['2:1', '2026-12-29 09:20:00'],
  ['5:1', '2026-12-28 12:05:00'],
  ['1:2', '2026-12-28 10:00:00'],
  ['2:2', '2026-12-29 09:10:00'],
  ['1:3', '2026-12-28 11:00:00'],
  ['1:53', '2026-12-28 14:30:00'],
  ['3:53', '2026-12-27 18:00:00'],
])

const NOW = '2026-12-29 10:00:00'

// 按当前登录用户组装 Notice VO
function toNotice(n: MockNoticeRecord): Notice {
  const readers = confirmedBy.get(n.id) ?? new Set<number>()
  return {
    id: n.id,
    title: n.title,
    content: n.content,
    isPinned: n.isPinned,
    creatorId: n.creatorId,
    creatorName: n.creatorName,
    attachments: n.attachments.map((a) => ({ ...a })),
    readCount: readers.size,
    totalUserCount: mockUsers.length,
    confirmed: readers.has(mockUser.userId),
    confirmTime: confirmTimes.get(`${n.id}:${mockUser.userId}`) ?? null,
    createTime: n.createTime,
    updateTime: n.updateTime,
  }
}

// 固定排序：置顶优先，创建时间倒序（最新置顶最前）
function sortedNotices(): Notice[] {
  return mockNotices
    .filter((n) => !n.deleted)
    .sort(
      (a, b) =>
        Number(b.isPinned) - Number(a.isPinned) ||
        b.createTime.localeCompare(a.createTime) ||
        b.id - a.id,
    )
    .map(toNotice)
}

function getNoticeRecord(id: number): MockNoticeRecord | undefined {
  const notice = mockNotices.find((n) => n.id === id)
  return notice && !notice.deleted ? notice : undefined
}

export function setupNoticeMock(): void {
  // 3.10.2 GET /api/notices/unread-count —— 先于 /{id} 注册
  Mock.mock(/^\/api\/notices\/unread-count(\?.*)?$/, 'get', () => {
    const count = sortedNotices().filter((n) => !n.confirmed).length
    return mockResult(count)
  })

  // 3.10.10 POST /api/notices/attachments —— 先于 /{id} 注册
  Mock.mock(/^\/api\/notices\/attachments(\?.*)?$/, 'post', (options) => {
    const body = options.body as unknown
    const isImage =
      (typeof FormData !== 'undefined' && body instanceof FormData && body.get('type') === 'image') ||
      String(body ?? '').includes('type=image')
    const attachment: NoticeAttachment = {
      fileId: `f_${Date.now()}`,
      fileName: isImage ? '公告图片.png' : '公告附件.pdf',
      type: isImage ? 'image' : 'attachment',
      size: 10240,
    }
    return mockResult(attachment)
  })

  // 3.10.1 GET /api/notices 公告分页列表
  Mock.mock(/\/api\/notices(\?.*)?$/, 'get', (options) => {
    const url = new URL(options.url, window.location.origin)
    const pageNum = Number(url.searchParams.get('pageNum') ?? 1)
    const pageSize = Math.min(Number(url.searchParams.get('pageSize') ?? 10), 100)
    const keyword = url.searchParams.get('keyword')?.trim()
    const confirmed = url.searchParams.get('confirmed')
    const pinned = url.searchParams.get('pinned')

    let list = sortedNotices()
    if (keyword) list = list.filter((n) => n.title.includes(keyword))
    if (confirmed === 'true') list = list.filter((n) => n.confirmed)
    else if (confirmed === 'false') list = list.filter((n) => !n.confirmed)
    if (pinned === 'true') list = list.filter((n) => n.isPinned)
    else if (pinned === 'false') list = list.filter((n) => !n.isPinned)

    const start = (pageNum - 1) * pageSize
    return mockResult({ total: list.length, list: list.slice(start, start + pageSize) })
  })

  // 3.10.3 GET /api/notices/{id} 公告详情
  Mock.mock(/\/api\/notices\/(\d+)$/, 'get', (options) => {
    const id = Number(options.url.match(/\/notices\/(\d+)$/)?.[1])
    const notice = getNoticeRecord(id)
    return notice ? mockResult(toNotice(notice)) : { code: 0, msg: '公告不存在', data: null }
  })

  // 3.10.4 POST /api/notices 发布公告（admin）
  Mock.mock('/api/notices', 'post', (options) => {
    const body = JSON.parse(options.body ?? '{}')
    const title = String(body.title ?? '').trim()
    const content = String(body.content ?? '').trim()
    if (!title) return { code: 0, msg: '标题不能为空', data: null }
    if (title.length > 200) return { code: 0, msg: '标题不能超过 200 字', data: null }
    if (!content) return { code: 0, msg: '正文不能为空', data: null }

    const id = Math.max(0, ...mockNotices.map((n) => n.id)) + 1
    mockNotices.push({
      id,
      title,
      content,
      isPinned: Boolean(body.isPinned ?? false),
      creatorId: mockUser.userId ?? 1,
      creatorName: mockUser.realName,
      attachments: Array.isArray(body.attachments) ? body.attachments : [],
      createTime: NOW,
      updateTime: NOW,
      deleted: false,
    })
    confirmedBy.set(id, new Set())
    return mockResult(id)
  })

  // 3.10.5 PUT /api/notices/{id} 编辑公告（admin；不清空已读确认记录）
  Mock.mock(/\/api\/notices\/(\d+)$/, 'put', (options) => {
    const id = Number(options.url.match(/\/notices\/(\d+)$/)?.[1])
    const notice = getNoticeRecord(id)
    if (!notice) return { code: 0, msg: '公告不存在', data: null }
    const body = JSON.parse(options.body ?? '{}')
    if (body.title !== undefined) notice.title = body.title
    if (body.content !== undefined) notice.content = body.content
    if (body.isPinned !== undefined) notice.isPinned = Boolean(body.isPinned)
    if (body.attachments !== undefined) notice.attachments = body.attachments
    notice.updateTime = NOW
    return mockResult(null)
  })

  // 3.10.6 DELETE /api/notices/{id} 逻辑删除（admin）
  Mock.mock(/\/api\/notices\/(\d+)$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/notices\/(\d+)$/)?.[1])
    const notice = getNoticeRecord(id)
    if (!notice) return { code: 0, msg: '公告不存在', data: null }
    notice.deleted = true
    return mockResult(null)
  })

  // 3.10.7 PUT /api/notices/{id}/pin 独立置顶开关（admin）
  Mock.mock(/\/api\/notices\/(\d+)\/pin$/, 'put', (options) => {
    const id = Number(options.url.match(/\/notices\/(\d+)\/pin$/)?.[1])
    const notice = getNoticeRecord(id)
    if (!notice) return { code: 0, msg: '公告不存在', data: null }
    const body = JSON.parse(options.body ?? '{}')
    if (typeof body.isPinned !== 'boolean') {
      return { code: 0, msg: 'isPinned 必须为布尔值', data: null }
    }
    notice.isPinned = body.isPinned
    notice.updateTime = NOW
    return mockResult(null)
  })

  // 3.10.8 POST /api/notices/{id}/confirm 已读确认（幂等，不刷新确认时间）
  Mock.mock(/\/api\/notices\/(\d+)\/confirm$/, 'post', (options) => {
    const id = Number(options.url.match(/\/notices\/(\d+)\/confirm$/)?.[1])
    if (!getNoticeRecord(id)) return { code: 0, msg: '公告不存在', data: null }
    const readers = confirmedBy.get(id) ?? new Set<number>()
    const key = `${id}:${mockUser.userId}`
    if (!readers.has(mockUser.userId ?? -1)) {
      readers.add(mockUser.userId ?? -1)
      confirmedBy.set(id, readers)
      confirmTimes.set(key, NOW)
    }
    return mockResult(null)
  })

  // 3.10.9 GET /api/notices/{id}/readers 公告确认名单（admin）
  Mock.mock(/\/api\/notices\/(\d+)\/readers(\?.*)?$/, 'get', (options) => {
    const id = Number(options.url.match(/\/notices\/(\d+)\/readers/)?.[1])
    if (!getNoticeRecord(id)) return { code: 0, msg: '公告不存在', data: null }
    const url = new URL(options.url, window.location.origin)
    const pageNum = Number(url.searchParams.get('pageNum') ?? 1)
    const pageSize = Math.min(Number(url.searchParams.get('pageSize') ?? 10), 100)
    const confirmed = url.searchParams.get('confirmed')
    const readers = confirmedBy.get(id) ?? new Set<number>()

    let list: NoticeReader[] = mockUsers.map((u) => ({
      userId: u.id,
      username: u.username,
      realName: u.realName,
      confirmed: readers.has(u.id),
      confirmTime: confirmTimes.get(`${id}:${u.id}`) ?? null,
    }))
    if (confirmed === 'true') list = list.filter((r) => r.confirmed)
    else if (confirmed === 'false') list = list.filter((r) => !r.confirmed)

    const start = (pageNum - 1) * pageSize
    return mockResult({ total: list.length, list: list.slice(start, start + pageSize) })
  })
}
