/**
 * 前后端协议层类型（骨架）
 *
 * 字段级定义以飞书「二.接口文档」v3.0 为唯一权威源（仓库不保存文档副本）。
 * 下面 Result / PageBean 的字段名若与契约不一致，只改这一处即可全局生效。
 * Work / PreviewInfo / ResourceItem / ScoreSummary 等业务实体在写页面时
 * 按契约逐字段补齐，不要凭猜测命名。
 */

/** 统一响应包装：HTTP status 与 Result.code 双轨判定 */
export interface Result<T> {
  code: number
  message: string
  data: T
}

/** 分页响应包装 */
export interface PageBean<T> {
  total: number
  list: T[]
  pageNum: number
  pageSize: number
}

/** 分页请求参数 */
export interface PageQuery {
  pageNum: number
  pageSize: number
  [key: string]: string | number | boolean | undefined
}

/** 业务成功码 */
export const SUCCESS_CODE = 0

/** 未登录 / 登录态失效 */
export const UNAUTHORIZED_STATUS = 401

/** 登录态载荷 */
export interface SessionPayload {
  token: string
  userId?: number
  role?: string
}

/** 文件上传结果：契约返回 fileId，封面字段为 coverFileId */
export interface UploadResult {
  fileId: number
  coverFileId?: number
}

/** 作品实体占位：已知字段先落地，其余按飞书 v3.0 契约补齐 */
export interface Work {
  id: number
  liked?: boolean
  sortOrder?: number
  coverFileId?: number
  fileId?: number
  [key: string]: unknown
}

/** 预览信息占位：按飞书 v3.0 契约补齐 */
export type PreviewInfo = Record<string, unknown>

/** 资源项占位：按飞书 v3.0 契约补齐 */
export type ResourceItem = Record<string, unknown>

/** 评分汇总占位：按飞书 v3.0 契约补齐 */
export type ScoreSummary = Record<string, unknown>
