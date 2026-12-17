import request from '@/utils/request'
import type { Category } from '@/types'

export interface CategoryParams {
  name: string
  parentId?: number
  sort?: number
}

export function getCategories(): Promise<Category[]> {
  return request.get('/categories') as unknown as Promise<Category[]>
}

export function createCategory(data: CategoryParams): Promise<number> {
  return request.post('/categories', data) as unknown as Promise<number>
}

export function updateCategory(id: number, data: CategoryParams): Promise<null> {
  return request.put(`/categories/${id}`, data) as unknown as Promise<null>
}

export function deleteCategory(id: number): Promise<null> {
  return request.delete(`/categories/${id}`) as unknown as Promise<null>
}