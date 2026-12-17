import { SUCCESS_CODE, type Result, type LoginUser } from '@/types'

// 统一包装成功响应
export function mockResult<T>(data: T, msg = 'success'): Result<T> {
  return { code: SUCCESS_CODE, msg, data }
}

// Mock.js 模拟登录用户数据
// 提示：临时切换老师视角时，把 role 改为 'admin'，清 localStorage 后重新登录
export const mockUser: LoginUser = {
  token: 'mock-token-abc123',
  userId: 1,
  username: '20230001',
  realName: '张三',
  role: 'admin',
}
