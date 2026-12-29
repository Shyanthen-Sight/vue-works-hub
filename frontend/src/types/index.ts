/** 1.3 Result 统一响应包装 */
export interface Result<T> {
  code: number
  msg: string
  data: T
}

/** 1.3 PageBean 分页响应包装 */
export interface PageBean<T> {
  total: number
  list: T[]
}

/** 1.8 PageQuery 分页请求参数 */
export interface PageQuery {
  pageNum: number
  pageSize: number
}

/** 1.3 SUCCESS_CODE 业务成功码 */
export const SUCCESS_CODE = 1

/** 1.3 UNAUTHORIZED_STATUS 未登录状态码 */
export const UNAUTHORIZED_STATUS = 401

/** 1.5 Role 用户角色 */
export type Role = 'student' | 'admin'

/** 3.1 SessionPayload 本地登录态 */
export interface SessionPayload {
  token: string
  userId?: number
  role?: Role
}

/** 4.1 LoginUser 登录用户对象 */
export interface LoginUser {
  token?: string
  userId: number
  username: string
  realName: string
  role: Role
}

/** 4.8 Tag 标签对象 */
export interface Tag {
  id: number
  name: string
}

/** 4.2 TaskStatus 任务状态 */
export type TaskStatus = 'open' | 'closed'

/** 4.2 Task 任务对象 */
export interface Task {
  id: number
  title: string
  description: string
  deadline: string
  creatorId: number
  creatorName: string
  categoryId: number | null
  status: TaskStatus
  workCount: number
  createTime: string
}

/** 4.4 FileType 上传文件类型 */
export type FileType = 'zip' | 'image'

/** 4.4 FileUploadResult 文件上传结果 */
export interface FileUploadResult {
  fileId: string
  fileName: string
  size: number
  type: FileType
  taskId: number
}

/** 4.3 WorkStatus 作品状态 */
export type WorkStatus = 'pending' | 'passed' | 'excellent' | 'offline'

/** 4.3 Work 作品对象 */
export interface Work {
  id: number
  taskId: number
  taskTitle: string
  title: string
  description: string
  coverFileId: string | null
  fileId: string
  status: WorkStatus
  studentId: number
  studentName: string
  categoryId: number
  tags: Tag[]
  avgScore: number
  viewCount: number
  likeCount: number
  liked: boolean
  createTime: string
}

/** 4.5 ScoreRecord 评分明细对象 */
export interface ScoreRecord {
  id: number
  workId: number
  raterId: number
  raterName: string
  uiUx: number
  codeQuality: number
  completeness: number
  innovation: number
  avgScore: number
  createTime: string
}

/** 4.6 Comment 评论对象 */
export interface Comment {
  id: number
  workId: number
  userId: number
  username: string
  content: string
  createTime: string
}

/** 4.7 Category 分类对象 */
export interface Category {
  id: number
  name: string
  parentId: number
  sort: number
  children: Category[]
}

/** 4.9 MonthlyTrendItem 月度提交趋势元素 */
export interface MonthlyTrendItem {
  month: string
  count: number
}

/** 4.9 CategoryDistributionItem 分类分布元素 */
export interface CategoryDistributionItem {
  name: string
  value: number
}

/** 4.9 HotRankingItem 热度排行元素 */
export interface HotRankingItem {
  workId: number
  title: string
  viewCount: number
  likeCount: number
}

/** 4.9 TagCloudItem 标签词频元素 */
export interface TagCloudItem {
  name: string
  value: number
}

/** 4.9 Dashboard 看板对象 */
export interface Dashboard {
  workTotal: number
  pendingCount: number
  passedCount: number
  excellentCount: number
  monthlyTrend: MonthlyTrendItem[]
  categoryDistribution: CategoryDistributionItem[]
  hotRanking: HotRankingItem[]
  tagCloud: TagCloudItem[]
}

/** 4.10 PreviewInfo 预览信息 */
export interface PreviewInfo {
  entryUrl: string
  sandbox: boolean
  expiresIn: number
}

/** 4.11 ResourceType 服务器资源类型 */
export type ResourceType = 'document' | 'image' | 'video' | 'archive' | 'other'

/** 4.11 ResourceItem 服务器资源对象 */
export interface ResourceItem {
  id: string
  name: string
  type: ResourceType
  url: string
  size: number
  description: string
  updatedAt: string
}

/** 4.12 ScoreSummary 评分汇总 */
export interface ScoreSummary {
  workId: number
  avgScore: number
  scoreCount: number
  records: ScoreRecord[]
}

/** 4.13 Notice 公告对象 */
export interface Notice {
  id: number
  title: string
  content: string
  isPinned: boolean
  creatorId: number
  creatorName: string
  attachments: NoticeAttachment[]
  readCount: number
  totalUserCount: number
  confirmed: boolean
  confirmTime: string | null
  createTime: string
  updateTime: string
}

/** 4.14 NoticeAttachment 公告附件对象 */
export interface NoticeAttachment {
  fileId: string
  fileName: string
  type: 'image' | 'attachment'
  size: number
}

/** 4.15 NoticeReader 公告确认名单项 */
export interface NoticeReader {
  userId: number
  username: string
  realName: string
  confirmed: boolean
  confirmTime: string | null
}

/** 4.16 UserItem 用户列表项 */
export interface UserItem {
  id: number
  username: string
  realName: string
  role: Role
  createTime: string
}

/** 4.17 LoginLog 登录日志对象 */
export interface LoginLog {
  id: number
  userId: number | null
  username: string
  realName: string | null
  role: Role | null
  type: 'login' | 'logout'
  success: boolean
  msg: string
  ip: string
  createTime: string
}

/** 4.18 OperationLog 操作日志对象 */
export interface OperationLog {
  id: number
  userId: number
  username: string
  realName: string
  role: Role
  module: string
  action: string
  method: 'POST' | 'PUT' | 'DELETE'
  uri: string
  params: string | null
  success: boolean
  code: number
  msg: string
  httpStatus: number
  durationMs: number
  ip: string
  createTime: string
}
