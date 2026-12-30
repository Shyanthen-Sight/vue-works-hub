import Mock from 'mockjs'
import type { ScoreRecord, ScoreSummary } from '@/types'
import { mockResult, mockUser } from './shared'

// 评分演示数据（字段与 4.5 ScoreRecord 一致；四维均为 1~5 分）
export const mockScoreRecords: ScoreRecord[] = [
  { id: 201, workId: 1, raterId: 2, raterName: '张明', uiUx: 5, codeQuality: 5, completeness: 4, innovation: 5, avgScore: 4.8, createTime: '2026-12-12 10:05:00' },
  { id: 202, workId: 1, raterId: 7, raterName: '李老师', uiUx: 4, codeQuality: 5, completeness: 5, innovation: 4, avgScore: 4.5, createTime: '2026-12-13 15:20:00' },
  { id: 203, workId: 2, raterId: 2, raterName: '张明', uiUx: 4, codeQuality: 4, completeness: 5, innovation: 4, avgScore: 4.3, createTime: '2026-12-14 09:30:00' },
  { id: 204, workId: 5, raterId: 7, raterName: '李老师', uiUx: 5, codeQuality: 5, completeness: 5, innovation: 4, avgScore: 4.8, createTime: '2026-12-15 16:10:00' },
]

let nextScoreId = 205

const DIMENSIONS = ['uiUx', 'codeQuality', 'completeness', 'innovation'] as const
type Dimension = (typeof DIMENSIONS)[number]
type ScoreDimensions = Record<Dimension, number>

// 四维均分保留一位小数
function averageOf(d: ScoreDimensions): number {
  const sum = DIMENSIONS.reduce((acc, key) => acc + d[key], 0)
  return Math.round((sum / DIMENSIONS.length) * 10) / 10
}

// 重算某作品所有评分记录的均分（保留一位小数）
function summaryOf(workId: number): ScoreSummary {
  const records = mockScoreRecords
    .filter((r) => r.workId === workId)
    .sort((a, b) => b.createTime.localeCompare(a.createTime) || b.id - a.id)
  const avgScore = records.length
    ? Math.round((records.reduce((acc, r) => acc + r.avgScore, 0) / records.length) * 10) / 10
    : 0
  return { workId, avgScore, scoreCount: records.length, records }
}

function parseDimensions(body: Record<string, unknown>): ScoreDimensions | null {
  const values = DIMENSIONS.map((key) => Number(body[key]))
  if (values.some((v) => !Number.isInteger(v) || v < 1 || v > 5)) return null
  return {
    uiUx: values[0],
    codeQuality: values[1],
    completeness: values[2],
    innovation: values[3],
  }
}

export function setupScoreMock(): void {
  // 3.7.3 GET /api/scores/{workId} 评分汇总（未评分返回 avgScore=0，不返回 404）
  Mock.mock(/\/api\/scores\/\d+$/, 'get', (options) => {
    const workId = Number(options.url.match(/\/scores\/(\d+)$/)?.[1])
    return mockResult(summaryOf(workId))
  })

  // 3.7.1 POST /api/scores 首次评分（admin），返回重算后的作品均分
  Mock.mock('/api/scores', 'post', (options) => {
    const body = JSON.parse(options.body ?? '{}') as Record<string, unknown>
    const dimensions = parseDimensions(body)
    if (!dimensions) {
      return { code: 0, msg: '四维评分均为 1~5 的整数', data: null }
    }
    const workId = Number(body.workId)
    if (!workId) return { code: 0, msg: '作品不能为空', data: null }
    if (mockScoreRecords.some((r) => r.workId === workId && r.raterId === mockUser.userId)) {
      return { code: 0, msg: '已评分，请使用修改接口', data: null }
    }

    mockScoreRecords.push({
      id: nextScoreId++,
      workId,
      raterId: mockUser.userId,
      raterName: mockUser.realName,
      ...dimensions,
      avgScore: averageOf(dimensions),
      createTime: '2026-12-30 09:00:00',
    })
    return mockResult(summaryOf(workId).avgScore)
  })

  // 3.7.2 PUT /api/scores/{workId} 修改本人评分（admin），四维全必填
  Mock.mock(/\/api\/scores\/\d+$/, 'put', (options) => {
    const workId = Number(options.url.match(/\/scores\/(\d+)$/)?.[1])
    const body = JSON.parse(options.body ?? '{}') as Record<string, unknown>
    const dimensions = parseDimensions(body)
    if (!dimensions) {
      return { code: 0, msg: '四维评分均为 1~5 的整数', data: null }
    }
    const target = mockScoreRecords.find(
      (r) => r.workId === workId && r.raterId === mockUser.userId,
    )
    if (!target) return { code: 0, msg: '当前评分人尚未对该作品评分', data: null }

    Object.assign(target, dimensions, { avgScore: averageOf(dimensions) })
    return mockResult(summaryOf(workId).avgScore)
  })
}
