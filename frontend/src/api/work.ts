import request from '@/utils/request'
import type { PageBean, Work, WorkStatus } from '@/types'

/* 3.3 作品模块 */

// 3.3.1 作品列表查询参数
export interface WorkQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  categoryId?: number
  tagIds?: string // 逗号分隔如 '1,2'，语义为「同时包含这些标签」
  status?: WorkStatus
  sortBy?: 'createTime' | 'viewCount' | 'likeCount' | 'avgScore'
  sortOrder?: 'asc' | 'desc'
}

// 3.3.3 提交作品请求体（两步提交的第二步）
export interface WorkCreateParams {
  taskId: number
  title: string
  description?: string
  categoryId?: number
  tagIds?: number[] // 注意：数组，与列表筛选的逗号字符串不同
  fileId: string
  coverFileId?: string
}

// 3.3.4 编辑作品请求体（全部选填；taskId 传了也会被后端忽略）
export type WorkUpdateParams = Partial<Omit<WorkCreateParams, 'taskId'>>

// 3.3.5 状态流转请求体（由目标状态唯一表达）
export interface WorkStatusParams {
  status: WorkStatus
}

// 3.3.1 作品列表
export function getWorks(params?: WorkQuery): Promise<PageBean<Work>> {
  return request.get('/works', { params }) as unknown as Promise<PageBean<Work>>
}

// 3.3.2 作品详情（含当前用户点赞态 liked）
export function getWorkDetail(id: number): Promise<Work> {
  return request.get(`/works/${id}`) as unknown as Promise<Work>
}

// 3.3.3 提交作品（student），返回新作品 id
export function createWork(data: WorkCreateParams): Promise<number> {
  return request.post('/works', data) as unknown as Promise<number>
}

// 3.3.4 编辑本人作品（可换文件）
export function updateWork(id: number, data: WorkUpdateParams): Promise<null> {
  return request.put(`/works/${id}`, data) as unknown as Promise<null>
}

// 3.3.5 状态流转（admin）
export function updateWorkStatus(id: number, data: WorkStatusParams): Promise<null> {
  return request.put(`/works/${id}/status`, data) as unknown as Promise<null>
}

// 3.3.6 删除作品（admin）
export function deleteWork(id: number): Promise<null> {
  return request.delete(`/works/${id}`) as unknown as Promise<null>
}

// 3.3.7 浏览量上报，返回最新浏览量
export function reportWorkView(id: number): Promise<number> {
  return request.post(`/works/${id}/view`) as unknown as Promise<number>
}

// 3.3.8 点赞，返回最新点赞数
export function likeWork(id: number): Promise<number> {
  return request.post(`/works/${id}/like`) as unknown as Promise<number>
}

// 3.3.9 取消点赞，返回最新点赞数
export function unlikeWork(id: number): Promise<number> {
  return request.delete(`/works/${id}/like`) as unknown as Promise<number>
}
