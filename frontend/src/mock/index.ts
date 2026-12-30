import Mock from 'mockjs'
import { setupAuthMock } from './auth'
import { setupTaskMock } from './task'
import { setupCategoryMock } from './category'
import { setupTagMock } from './tag'
import { setupWorkMock } from './work'
import { setupFileMock } from './file'
import { setupCommentMock } from './comment'
import { setupScoreMock } from './score'
import { setupDashboardMock } from './dashboard'
import { setupResourceMock } from './resource'
import { setupNoticeMock } from './notice'
import { setupUserMock } from './user'
import { setupLogMock } from './log'

export { mockResult, mockUser } from './shared'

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
  setupCommentMock()
  setupScoreMock()
  setupDashboardMock()
  setupResourceMock()
  setupNoticeMock()
  setupUserMock()
  setupLogMock()

  console.info(
    '[mock] 已注册 login / logout / auth/me / tasks / categories / tags / works / files / comments / scores / dashboard / resources / notices / users / logs',
  )
}
