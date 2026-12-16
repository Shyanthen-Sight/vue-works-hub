import request from '@/utils/request'
import type { PageBean, Task, TaskStatus } from '@/types'

/* 3.2 任务模块 */

// 3.2.1 任务列表查询参数
export interface TaskQuery {
  pageNum?: number
  pageSize?: number
  status?: TaskStatus
  keyword?: string
  sortOrder?: 'asc' | 'desc'
}

// 3.2.3 布置任务请求体
export interface TaskCreateParams {
  title: string
  description?: string
  deadline: string
  categoryId?: number
  status?: TaskStatus
}

// 3.2.4 编辑任务请求体（全部选填，只传要改的字段）
export type TaskUpdateParams = Partial<TaskCreateParams>

// 3.2.1 任务列表
export function getTasks(params?: TaskQuery): Promise<PageBean<Task>> {
  return request.get('/tasks', { params }) as unknown as Promise<PageBean<Task>>
}

// 3.2.2 任务详情
export function getTaskDetail(id: number): Promise<Task> {
  return request.get(`/tasks/${id}`) as unknown as Promise<Task>
}

// 3.2.3 布置任务（admin）
export function createTask(data: TaskCreateParams): Promise<number> {
  return request.post('/tasks', data) as unknown as Promise<number>
}

// 3.2.4 编辑任务（admin）
export function updateTask(id: number, data: TaskUpdateParams): Promise<null> {
  return request.put(`/tasks/${id}`, data) as unknown as Promise<null>
}

// 3.2.5 删除任务（admin）
export function deleteTask(id: number): Promise<null> {
  return request.delete(`/tasks/${id}`) as unknown as Promise<null>
}
