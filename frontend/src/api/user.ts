import request from '@/utils/request'
import type { PageBean, Role, UserItem } from '@/types'

/* 3.11 角色管理模块 */

// 3.11.1 用户分页列表查询参数
export interface UserQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  role?: Role
}

// 3.11.1 用户分页列表（admin）
export function getUsers(params?: UserQuery): Promise<PageBean<UserItem>> {
  return request.get('/users', { params }) as unknown as Promise<PageBean<UserItem>>
}

// 3.11.2 修改用户角色（admin）
export function updateUserRole(id: number, role: Role): Promise<null> {
  return request.put(`/users/${id}/role`, { role }) as unknown as Promise<null>
}
