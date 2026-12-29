import request from '@/utils/request'
import type { Notice, NoticeAttachment, NoticeReader, PageBean } from '@/types'

/* 3.10 公告模块 */

// 3.10.1 公告分页列表查询参数
export interface NoticeQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  confirmed?: boolean
  pinned?: boolean
}

// 3.10.4 发布公告请求体
export interface NoticeCreateParams {
  title: string
  content: string
  isPinned?: boolean
  attachments?: NoticeAttachment[]
}

// 3.10.5 编辑公告请求体（全部选填，只传要改的字段）
export type NoticeUpdateParams = Partial<NoticeCreateParams>

// 3.10.9 公告确认名单查询参数
export interface NoticeReaderQuery {
  pageNum?: number
  pageSize?: number
  confirmed?: boolean
}

// 3.10.1 公告分页列表（置顶优先，创建时间倒序）
export function getNotices(params?: NoticeQuery): Promise<PageBean<Notice>> {
  return request.get('/notices', { params }) as unknown as Promise<PageBean<Notice>>
}

// 3.10.2 当前用户未确认公告数（侧栏红点 / 数字）
export function getUnreadNoticeCount(): Promise<number> {
  return request.get('/notices/unread-count') as unknown as Promise<number>
}

// 3.10.3 公告详情
export function getNoticeDetail(id: number): Promise<Notice> {
  return request.get(`/notices/${id}`) as unknown as Promise<Notice>
}

// 3.10.4 发布公告（admin）
export function createNotice(data: NoticeCreateParams): Promise<number> {
  return request.post('/notices', data) as unknown as Promise<number>
}

// 3.10.5 编辑公告（admin）
export function updateNotice(id: number, data: NoticeUpdateParams): Promise<null> {
  return request.put(`/notices/${id}`, data) as unknown as Promise<null>
}

// 3.10.6 逻辑删除公告（admin）
export function deleteNotice(id: number): Promise<null> {
  return request.delete(`/notices/${id}`) as unknown as Promise<null>
}

// 3.10.7 设置 / 取消置顶（admin）
export function setNoticePinned(id: number, isPinned: boolean): Promise<null> {
  return request.put(`/notices/${id}/pin`, { isPinned }) as unknown as Promise<null>
}

// 3.10.8 已读确认（重复确认幂等）
export function confirmNotice(id: number): Promise<null> {
  return request.post(`/notices/${id}/confirm`) as unknown as Promise<null>
}

// 3.10.9 公告确认名单（admin）
export function getNoticeReaders(
  id: number,
  params?: NoticeReaderQuery,
): Promise<PageBean<NoticeReader>> {
  return request.get(`/notices/${id}/readers`, { params }) as unknown as Promise<PageBean<NoticeReader>>
}

// 3.10.10 上传公告附件或正文图片（admin）
export function uploadNoticeAttachment(
  file: File,
  type: 'image' | 'attachment',
): Promise<NoticeAttachment> {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', type)
  return request.post('/notices/attachments', formData) as unknown as Promise<NoticeAttachment>
}
