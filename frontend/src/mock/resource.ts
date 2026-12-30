import Mock from 'mockjs'
import { mockResult } from './shared'

export function setupResourceMock(): void {
  // 3.9.1 GET /api/resources 服务器资源分页列表
  // 后端本期未配置老师服务器时固定返回空分页，Mock 必须与后端一致，页面显示「暂无资源」
  Mock.mock(/\/api\/resources(\?.*)?$/, 'get', () => mockResult({ total: 0, list: [] }))
}
