import request from '@/utils/request'
import type { FileType, FileUploadResult, PreviewInfo } from '@/types'

/* 3.4 文件模块 */

// 3.4.1 上传文件请求体
export interface FileUploadParams {
  file: File
  type: FileType
  taskId: number
}

// 3.4.1 上传作品 zip 或封面图
export function uploadFile(data: FileUploadParams): Promise<FileUploadResult> {
  const formData = new FormData()
  formData.append('file', data.file)
  formData.append('type', data.type)
  formData.append('taskId', String(data.taskId))
  return request.post('/files/upload', formData) as unknown as Promise<FileUploadResult>
}

// 3.4.2 下载文件流
export function downloadFile(fileId: string): Promise<Blob> {
  return request.get('/files/download', {
    params: { fileId },
    responseType: 'blob',
  }) as unknown as Promise<Blob>
}

// 3.4.3 获取 iframe 安全预览入口
export function getFilePreview(fileId: string): Promise<PreviewInfo> {
  return request.get('/files/preview', { params: { fileId } }) as unknown as Promise<PreviewInfo>
}

// 3.4.4 清理无引用文件
export function deleteFile(fileId: string): Promise<null> {
  return request.delete(`/files/${fileId}`) as unknown as Promise<null>
}