import request from '@/utils/request'
import type { LoginLog, OperationLog, PageBean } from '@/types'

/* 3.12 系统日志模块 */

// 3.12.1 登录日志查询参数
export interface LoginLogQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  type?: 'login' | 'logout'
  success?: boolean
  startTime?: string
  endTime?: string
}

// 3.12.2 操作日志查询参数
export interface OperationLogQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  module?: string
  method?: 'POST' | 'PUT' | 'DELETE'
  success?: boolean
  startTime?: string
  endTime?: string
}

// 3.12.1 登录日志分页列表（admin）
export function getLoginLogs(params?: LoginLogQuery): Promise<PageBean<LoginLog>> {
  return request.get('/logs/login', { params }) as unknown as Promise<PageBean<LoginLog>>
}

// 3.12.2 操作日志分页列表（admin）
export function getOperationLogs(params?: OperationLogQuery): Promise<PageBean<OperationLog>> {
  return request.get('/logs/operation', { params }) as unknown as Promise<PageBean<OperationLog>>
}
