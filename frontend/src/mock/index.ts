import Mock from 'mockjs'
import { SUCCESS_CODE, type Result } from '@/types'

/** 构造符合契约的 Mock 响应（字段是 msg，不是 message） */
export function mockResult<T>(data: T, msg = 'success'): Result<T> {
  return { code: SUCCESS_CODE, msg, data }
}

/**
 * Mock 骨架，由 VITE_USE_MOCK=true 启用。
 * 业务接口按飞书「3 接口详情」逐条在此注册，例如：
 *   Mock.mock('/api/xxx', 'get', () => mockResult({ ... }))
 * 不要用统一兜底响应代替真实字段，否则会掩盖联调问题。
 */
export function setupMock(): void {
  Mock.setup({ timeout: '200-500' })
  console.info('[mock] 骨架已启用，请按飞书「3 接口详情」注册接口')
}
