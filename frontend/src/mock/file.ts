import Mock from 'mockjs'
import type { FileUploadResult, PreviewInfo } from '@/types'
import { mockResult } from './shared'

export function setupFileMock(): void {
  // 3.4.1 POST /api/files/upload 上传（multipart，Mock 里解析 taskId/type，file 用假 fileId）
  Mock.mock('/api/files/upload', 'post', (options) => {
    const { taskId, type } = options.body as unknown as { taskId: string; type: 'zip' | 'image' }
    const result: FileUploadResult = {
      fileId: `f_${Math.random().toString(16).slice(2, 10)}`,
      fileName: type === 'zip' ? 'work.zip' : 'cover.png',
      size: 1024,
      type,
      taskId: Number(taskId),
    }
    return mockResult(result)
  })

  // 3.4.2 GET /api/files/download 下载（返回伪造文件流，不套 Result）
  Mock.mock(/\/api\/files\/download(\?.*)?$/, 'get', () => {
    return new Blob(['mock file content'], { type: 'application/zip' })
  })

  // 3.4.3 GET /api/files/preview 预览入口
  Mock.mock(/\/api\/files\/preview(\?.*)?$/, 'get', () => {
    const info: PreviewInfo = { entryUrl: '/mock-preview/index.html', sandbox: true, expiresIn: 3600 }
    return mockResult(info)
  })

  // 3.4.4 DELETE /api/files/{fileId} 清理无引用文件（admin）
  Mock.mock(/\/api\/files\/.+$/, 'delete', () => mockResult(null))
}
