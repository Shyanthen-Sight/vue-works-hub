/**
 * 接口层统一出口。
 * 按 docs/api.md 的模块顺序，一个模块建一个文件（auth / user / work / ...），
 * 内部统一使用下面的 request，再在此处汇总导出。
 */
export { default as request } from '@/utils/request'
