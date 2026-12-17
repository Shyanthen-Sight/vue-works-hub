import Mock from 'mockjs'
import type { Tag } from '@/types'
import { mockResult } from './shared'

export const mockTags: Tag[] = [
  { id: 1, name: 'Vue' },
  { id: 2, name: 'Web' },
  { id: 3, name: '小程序' },
  { id: 4, name: 'ECharts' },
  { id: 5, name: 'AI' },
  { id: 6, name: 'Java' },
]

export function setupTagMock(): void {
  // GET /api/tags 标签列表
  Mock.mock('/api/tags', 'get', () => mockResult([...mockTags]))

  // POST /api/tags 新增标签（admin）
  Mock.mock('/api/tags', 'post', (options) => {
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name || name.length > 20) {
      return { code: 0, msg: '标签名称不能为空或超过 20 字', data: null }
    }
    if (mockTags.some((t) => t.name === name)) {
      return { code: 0, msg: '标签名称已存在', data: null }
    }
    const id = Math.max(0, ...mockTags.map((t) => t.id)) + 1
    mockTags.push({ id, name })
    return mockResult(id)
  })

  // PUT /api/tags/{id} 重命名标签（admin）
  Mock.mock(/\/api\/tags\/\d+$/, 'put', (options) => {
    const id = Number(options.url.match(/\/tags\/(\d+)$/)?.[1])
    const target = mockTags.find((t) => t.id === id)
    if (!target) return { code: 0, msg: '标签不存在', data: null }
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name || name.length > 20) {
      return { code: 0, msg: '标签名称不能为空或超过 20 字', data: null }
    }
    if (mockTags.some((t) => t.name === name && t.id !== id)) {
      return { code: 0, msg: '标签名称已存在', data: null }
    }
    target.name = name
    return mockResult(null)
  })

  // DELETE /api/tags/{id} 删除标签（admin）
  Mock.mock(/\/api\/tags\/\d+$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/tags\/(\d+)$/)?.[1])
    const index = mockTags.findIndex((t) => t.id === id)
    if (index === -1) return { code: 0, msg: '标签不存在', data: null }
    mockTags.splice(index, 1)
    return mockResult(null)
  })
}
