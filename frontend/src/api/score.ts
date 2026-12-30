import request from '@/utils/request'
import type { ScoreSummary } from '@/types'

/* 3.7 评分模块 */

// 3.7.1 提交评分请求体（四维 1~5 全必填）
export interface ScoreCreateParams {
  workId: number
  uiUx: number
  codeQuality: number
  completeness: number
  innovation: number
}

// 3.7.2 修改评分请求体（workId 走路径参数，四维全必填）
export type ScoreUpdateParams = Omit<ScoreCreateParams, 'workId'>

// 3.7.1 首次评分（admin），返回重算后的作品均分
export function submitScore(data: ScoreCreateParams): Promise<number> {
  return request.post('/scores', data) as unknown as Promise<number>
}

// 3.7.2 修改本人评分（admin），返回重算后的作品均分
export function updateScore(workId: number, data: ScoreUpdateParams): Promise<number> {
  return request.put(`/scores/${workId}`, data) as unknown as Promise<number>
}

// 3.7.3 查询作品评分汇总（未评分时 avgScore=0、records=[]）
export function getScoreSummary(workId: number): Promise<ScoreSummary> {
  return request.get(`/scores/${workId}`) as unknown as Promise<ScoreSummary>
}
