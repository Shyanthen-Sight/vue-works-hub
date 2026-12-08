import Mock from 'mockjs'
import { SUCCESS_CODE, type Result } from '@/types'

/** 构造符合契约的 Mock 响应 */
export function mockResult<T>(data: T, message = 'ok'): Result<T> {
  return { code: SUCCESS_CODE, message, data }
}

/**
 * Mock 骨架，由 VITE_USE_MOCK=true 启用。
 * 业务接口按 docs/api.md 逐条在此注册，例如：
 *   Mock.mock('/api/xxx', 'get', () => mockResult({ ... }))
 * 不要用统一兜底响应代替真实字段，否则会掩盖联调问题。
 */
export function setupMock(): void {
  Mock.setup({ timeout: '200-500' })
  console.info('[mock] 骨架已启用，请按 docs/api.md 注册接口')
}
