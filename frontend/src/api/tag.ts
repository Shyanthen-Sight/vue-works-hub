import request from '@/utils/request'
import type { Tag } from '@/types'

export interface TagParams {
  name: string
}

export function getTags(): Promise<Tag[]> {
  return request.get('/tags') as unknown as Promise<Tag[]>
}

export function createTag(data: TagParams): Promise<number> {
  return request.post('/tags', data) as unknown as Promise<number>
}

export function updateTag(id: number, data: TagParams): Promise<null> {
  return request.put(`/tags/${id}`, data) as unknown as Promise<null>
}

export function deleteTag(id: number): Promise<null> {
  return request.delete(`/tags/${id}`) as unknown as Promise<null>
}