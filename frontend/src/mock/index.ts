import Mock from 'mockjs'
import { SUCCESS_CODE, type Result, type LoginUser } from '@/types'

export function mockResult<T>(data: T, msg = 'success'): Result<T> {
  return { code: SUCCESS_CODE, msg, data }
}

// Mock.js 模拟登录用户数据
const mockUser: LoginUser = {
  token: 'mock-token-abc123',
  userId: 1,
  username: '20230001',
  realName: '张三',
  role: 'student',
}

export function setupMock() {
  Mock.setup({
    timeout: '200-500', // 模拟网络延迟
  })

  // 3.1.1 POST /api/login —— 演示账号：学号 20230001，初始密码为学号后六位 230001
  Mock.mock('/api/login', 'post', (options) => {
    const { username, password } = JSON.parse(options.body)
    if (username === '20230001' && password === '230001') {
      return mockResult({ ...mockUser, username })
    }
    return { code: 0, msg: '账号或密码错误', data: null }
  })

  // 3.1.2 POST /api/logout —— 退出登录
  Mock.mock('/api/logout', 'post', () => mockResult(null))

 // 3.1.3 GET /api/auth/me —— 返回不含 token 的用户
  Mock.mock('/api/auth/me', 'get', () => {
    return mockResult({
      userId: mockUser.userId,
      username: mockUser.username,
      realName: mockUser.realName,
      role: mockUser.role,
    })
  })

  console.info('[mock] 已注册 login / logout / auth/me')
}
