/**
 * 接口层统一出口。
 * 按飞书「3 接口详情」的 10 个模块一模块一个文件
 * （auth / task / work / file / comment / category / tag / score / dashboard / resource / notice），
 * 内部统一使用 request，每新增一个模块在此处 `export * from './模块名'` 汇总。
 */
export { default as request } from '@/utils/request'
export * from './auth'
export * from './task'
export * from './category'
export * from './tag'
export * from './file'
export * from './work'
export * from './notice'
