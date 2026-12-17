import Mock from 'mockjs'
import { setupAuthMock } from './auth'
import { setupTaskMock } from './task'
import { setupCategoryMock } from './category'
import { setupTagMock } from './tag'
import { setupWorkMock } from './work'
import { setupFileMock } from './file'

export { mockResult, mockUser } from './shared'

// 按模块汇总注册，保持接口注册顺序与拆分前一致
export function setupMock() {
  Mock.setup({
    timeout: '200-500', // 模拟网络延迟
  })

  setupAuthMock()
  setupTaskMock()
  setupCategoryMock()
  setupTagMock()
  setupWorkMock()
  setupFileMock()

  console.info('[mock] 已注册 login / logout / auth/me / tasks / categories / tags / works / files')
}
