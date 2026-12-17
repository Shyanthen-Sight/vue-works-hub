import Mock from 'mockjs'
import type { Category } from '@/types'
import { mockResult } from './shared'

interface MockCategory {
  id: number
  name: string
  parentId: number
  sort: number
}

export const mockCategories: MockCategory[] = [
  { id: 1, name: '前端开发', parentId: 0, sort: 1 },
  { id: 2, name: 'Vue', parentId: 1, sort: 1 },
  { id: 3, name: '小程序', parentId: 1, sort: 2 },
  { id: 4, name: '后端开发', parentId: 0, sort: 2 },
  { id: 5, name: 'Java', parentId: 4, sort: 1 },
  { id: 6, name: '数据可视化', parentId: 0, sort: 3 },
  { id: 7, name: 'UI 设计', parentId: 0, sort: 4 },
]

function buildCategoryTree(): Category[] {
  const map = new Map<number, Category>()
  mockCategories.forEach((c) => {
    map.set(c.id, { ...c, children: [] })
  })
  const roots: Category[] = []
  map.forEach((node) => {
    const parent = node.parentId === 0 ? undefined : map.get(node.parentId)
    if (parent) parent.children.push(node)
    else roots.push(node)
  })
  const sortTree = (list: Category[]): void => {
    list.sort((a, b) => a.sort - b.sort || a.id - b.id)
    list.forEach((item) => sortTree(item.children))
  }
  sortTree(roots)
  return roots
}

function isSelfOrDescendant(categoryId: number, candidateParentId: number): boolean {
  const visited = new Set<number>()
  let current: MockCategory | undefined = mockCategories.find((c) => c.id === candidateParentId)
  while (current && !visited.has(current.id)) {
    if (current.id === categoryId) return true
    visited.add(current.id)
    if (current.parentId === 0) break
    const parentId = current.parentId
    current = mockCategories.find((c) => c.id === parentId)
  }
  return false
}

export function setupCategoryMock(): void {
  Mock.mock('/api/categories', 'get', () => mockResult(buildCategoryTree()))

  Mock.mock('/api/categories', 'post', (options) => {
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name) return { code: 0, msg: '分类名称不能为空', data: null }
    const parentId = body.parentId ?? 0
    if (parentId !== 0 && !mockCategories.some((c) => c.id === parentId)) {
      return { code: 0, msg: '父分类不存在', data: null }
    }
    if (mockCategories.some((c) => c.parentId === parentId && c.name === name)) {
      return { code: 0, msg: '同级已存在同名分类', data: null }
    }
    const id = Math.max(0, ...mockCategories.map((c) => c.id)) + 1
    mockCategories.push({ id, name, parentId, sort: body.sort ?? 0 })
    return mockResult(id)
  })

  // PUT /api/categories/{id} 编辑分类（admin）
  Mock.mock(/\/api\/categories\/\d+$/, 'put', (options) => {
    const id = Number(options.url.match(/\/categories\/(\d+)$/)?.[1])
    const target = mockCategories.find((c) => c.id === id)
    if (!target) return { code: 0, msg: '分类不存在', data: null }
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name) return { code: 0, msg: '分类名称不能为空', data: null }
    const parentId = body.parentId ?? 0
    if (parentId !== 0 && !mockCategories.some((c) => c.id === parentId)) {
      return { code: 0, msg: '父分类不存在', data: null }
    }
    if (isSelfOrDescendant(id, parentId)) {
      return { code: 0, msg: '父分类不能是自身或其子分类', data: null }
    }
    if (mockCategories.some((c) => c.parentId === parentId && c.name === name && c.id !== id)) {
      return { code: 0, msg: '同级已存在同名分类', data: null }
    }
    target.name = name
    target.parentId = parentId
    if (body.sort !== undefined) target.sort = body.sort
    return mockResult(null)
  })

  // DELETE /api/categories/{id} 删除分类（admin）
  Mock.mock(/\/api\/categories\/\d+$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/categories\/(\d+)$/)?.[1])
    const index = mockCategories.findIndex((c) => c.id === id)
    if (index === -1) return { code: 0, msg: '分类不存在', data: null }
    if (mockCategories.some((c) => c.parentId === id)) {
      return { code: 0, msg: '该分类下存在子分类，不可删除', data: null }
    }
    mockCategories.splice(index, 1)
    return mockResult(null)
  })
}
