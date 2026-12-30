import request from '@/utils/request'
import type { PageBean, ResourceItem, ResourceType } from '@/types'

/* 3.9 服务器资源模块 */

// 3.9.1 服务器资源分页查询参数
export interface ResourceQuery {
  pageNum?: number
  pageSize?: number
  type?: ResourceType
  keyword?: string
}

// 3.9.1 服务器资源分页列表（本期后端固定返回空分页）
export function getResources(params?: ResourceQuery): Promise<PageBean<ResourceItem>> {
  return request.get('/resources', { params }) as unknown as Promise<PageBean<ResourceItem>>
}
