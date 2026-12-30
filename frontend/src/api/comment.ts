import request from '@/utils/request'
import type { Comment, PageBean } from '@/types'

/* 3.5 评论模块 */

// 3.5.1 按作品分页查询评论（workId 必填）
export interface CommentQuery {
  workId: number
  pageNum?: number
  pageSize?: number
}

// 3.5.2 发表评论请求体
export interface CommentCreateParams {
  workId: number
  content: string
}

// 3.5.1 评论分页列表
export function getComments(params: CommentQuery): Promise<PageBean<Comment>> {
  return request.get('/comments', { params }) as unknown as Promise<PageBean<Comment>>
}

// 3.5.2 发表评论（当前登录用户），返回新评论 id
export function createComment(data: CommentCreateParams): Promise<number> {
  return request.post('/comments', data) as unknown as Promise<number>
}

// 3.5.3 删除评论（admin）
export function deleteComment(id: number): Promise<null> {
  return request.delete(`/comments/${id}`) as unknown as Promise<null>
}
