/**
 * 接口层统一出口。
 * 按飞书「3 接口详情」的 9 个模块一模块一个文件
 * （auth / task / work / file / comment / category-tag / score / dashboard / resource），
 * 内部统一使用下面的 request，再在此处汇总导出。
 */
export { default as request } from '@/utils/request'
