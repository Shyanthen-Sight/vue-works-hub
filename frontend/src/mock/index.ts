import Mock from 'mockjs'
import {
  SUCCESS_CODE,
  type Result,
  type LoginUser,
  type Task,
  type Category,
  type Tag,
} from '@/types'

export function mockResult<T>(data: T, msg = 'success'): Result<T> {
  return { code: SUCCESS_CODE, msg, data }
}

// Mock.js 模拟登录用户数据
const mockUser: LoginUser = {
  token: 'mock-token-abc123',
  userId: 1,
  username: '20230001',
  realName: '张三',
  role: 'student',
}
// 任务模块演示数据（字段与 Task 类型保持一致）
const mockTasks: Task[] = [
  {
    id: 1,
    title: 'Vue 期末大作业',
    description: '提交可运行的 Vue 项目压缩包',
    deadline: '2026-12-31 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 42,
    createTime: '2026-12-01 09:00:00',
  },
  {
    id: 2,
    title: '组件化练习',
    description: '完成一个可复用的列表组件',
    deadline: '2026-12-20 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 18,
    createTime: '2026-12-05 10:30:00',
  },
  {
    id: 3,
    title: '响应式布局实战',
    description: '使用 Flex / Grid 还原设计稿',
    deadline: '2026-11-30 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'closed',
    workCount: 56,
    createTime: '2026-11-01 08:00:00',
  },
  {
    id: 4,
    title: 'Vue Router 实战',
    description: '配置嵌套路由与导航守卫',
    deadline: '2026-12-22 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 27,
    createTime: '2026-12-08 09:15:00',
  },
  {
    id: 5,
    title: 'Pinia 状态管理练习',
    description: '用组合式写法管理全局状态',
    deadline: '2026-12-19 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 9,
    createTime: '2026-12-07 14:20:00',
  },
  {
    id: 6,
    title: 'Axios 封装与拦截器',
    description: '统一处理请求头与错误码',
    deadline: '2026-12-18 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 31,
    createTime: '2026-12-06 11:05:00',
  },
  {
    id: 7,
    title: '组件库表单验证',
    description: '完成登录与注册表单校验',
    deadline: '2026-12-10 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'closed',
    workCount: 15,
    createTime: '2026-12-04 16:40:00',
  },
  {
    id: 8,
    title: 'ECharts 数据可视化',
    description: '渲染柱状图与折线图',
    deadline: '2026-12-25 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 22,
    createTime: '2026-12-03 10:10:00',
  },
  {
    id: 9,
    title: '移动端适配方案',
    description: 'rem / vw 适配与响应式断点',
    deadline: '2026-12-28 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 0,
    createTime: '2026-12-02 09:30:00',
  },
  {
    id: 10,
    title: 'Git 协作流程演练',
    description: '分支、PR 与代码评审',
    deadline: '2026-12-06 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'closed',
    workCount: 40,
    createTime: '2026-11-29 15:00:00',
  },
  {
    id: 11,
    title: 'TypeScript 类型体操',
    description: '泛型、联合类型与类型收窄',
    deadline: '2026-12-05 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'closed',
    workCount: 12,
    createTime: '2026-11-27 13:45:00',
  },
  {
    id: 12,
    title: '前端性能优化报告',
    description: '分析首屏加载与打包体积',
    deadline: '2026-12-30 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 6,
    createTime: '2026-11-25 10:25:00',
  },
  {
    id: 13,
    title: '单元测试入门',
    description: '使用 Vitest 编写组件测试',
    deadline: '2026-12-01 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'closed',
    workCount: 19,
    createTime: '2026-11-22 17:10:00',
  },
  {
    id: 14,
    title: '动画与过渡效果',
    description: '实现列表与路由过渡动画',
    deadline: '2026-12-29 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 0,
    createTime: '2026-11-20 09:50:00',
  },
  {
    id: 15,
    title: '工程化脚手架搭建',
    description: 'Vite 插件与路径别名配置',
    deadline: '2027-01-05 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 8,
    createTime: '2026-11-18 14:00:00',
  },
  {
    id: 16,
    title: 'CSS 布局进阶',
    description: 'Flex 与 Grid 综合练习',
    deadline: '2027-01-10 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 14,
    createTime: '2026-11-16 09:00:00',
  },
  {
    id: 17,
    title: 'JavaScript 异步编程',
    description: 'Promise 与 async/await 实战',
    deadline: '2027-01-12 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 23,
    createTime: '2026-11-15 10:20:00',
  },
  {
    id: 18,
    title: 'DOM 事件机制',
    description: '事件委托与冒泡捕获',
    deadline: '2026-12-15 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'closed',
    workCount: 33,
    createTime: '2026-11-14 11:30:00',
  },
  {
    id: 19,
    title: '浏览器存储方案',
    description: 'localStorage 与 IndexedDB 对比',
    deadline: '2027-01-08 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 7,
    createTime: '2026-11-13 13:10:00',
  },
  {
    id: 20,
    title: '前端路由原理',
    description: '手写简易 hash 路由',
    deadline: '2027-01-15 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 0,
    createTime: '2026-11-12 15:40:00',
  },
  {
    id: 21,
    title: '虚拟列表实现',
    description: '大数据量渲染优化',
    deadline: '2027-01-18 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 5,
    createTime: '2026-11-11 08:50:00',
  },
  {
    id: 22,
    title: '图片懒加载',
    description: 'IntersectionObserver 应用',
    deadline: '2027-01-20 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 11,
    createTime: '2026-11-10 16:25:00',
  },
  {
    id: 23,
    title: 'Web 性能优化',
    description: '资源压缩与 CDN 加速',
    deadline: '2027-01-22 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 18,
    createTime: '2026-11-09 09:35:00',
  },
  {
    id: 24,
    title: '响应式图片',
    description: 'srcset 与 picture 标签实践',
    deadline: '2027-01-25 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 3,
    createTime: '2026-11-08 14:05:00',
  },
  {
    id: 25,
    title: 'CSS 动画进阶',
    description: 'keyframes 与 transition 对比',
    deadline: '2027-02-01 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 0,
    createTime: '2026-11-07 10:45:00',
  },
  {
    id: 26,
    title: 'SVG 图形绘制',
    description: '图标与数据图形实现',
    deadline: '2027-02-03 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 9,
    createTime: '2026-11-06 12:30:00',
  },
  {
    id: 27,
    title: 'Canvas 绘图实战',
    description: '简易画板应用',
    deadline: '2027-02-05 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 6,
    createTime: '2026-11-05 15:15:00',
  },
  {
    id: 28,
    title: '前端安全检查',
    description: 'XSS 与 CSRF 防护',
    deadline: '2026-12-14 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'closed',
    workCount: 28,
    createTime: '2026-11-04 09:20:00',
  },
  {
    id: 29,
    title: 'HTTP 协议深入',
    description: '缓存策略与状态码',
    deadline: '2027-02-08 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 13,
    createTime: '2026-11-03 11:50:00',
  },
  {
    id: 30,
    title: '跨域解决方案',
    description: 'CORS 与代理配置',
    deadline: '2027-02-10 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 17,
    createTime: '2026-11-02 14:35:00',
  },
  {
    id: 31,
    title: 'WebSocket 实时通信',
    description: '简易聊天室开发',
    deadline: '2027-02-12 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 4,
    createTime: '2026-10-31 16:00:00',
  },
  {
    id: 32,
    title: '前端错误监控',
    description: '异常捕获与上报',
    deadline: '2027-02-15 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 2,
    createTime: '2026-10-30 08:40:00',
  },
  {
    id: 33,
    title: 'Service Worker',
    description: 'PWA 离线缓存实践',
    deadline: '2027-02-18 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 0,
    createTime: '2026-10-29 13:25:00',
  },
  {
    id: 34,
    title: '微前端架构',
    description: 'qiankun 入门实践',
    deadline: '2027-02-20 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 8,
    createTime: '2026-10-28 10:15:00',
  },
  {
    id: 35,
    title: '低代码表单',
    description: '动态表单渲染引擎',
    deadline: '2027-02-22 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 1,
    createTime: '2026-10-27 15:50:00',
  },
  {
    id: 36,
    title: '数据可视化进阶',
    description: 'ECharts 交互与联动',
    deadline: '2027-02-25 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 21,
    createTime: '2026-10-26 09:05:00',
  },
  {
    id: 37,
    title: '前端工程化配置',
    description: 'ESLint 与 Prettier',
    deadline: '2026-12-13 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'closed',
    workCount: 36,
    createTime: '2026-10-25 11:40:00',
  },
  {
    id: 38,
    title: '组件设计系统',
    description: '从零搭建 UI 组件库',
    deadline: '2027-03-01 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 12,
    createTime: '2026-10-24 14:20:00',
  },
  {
    id: 39,
    title: 'TypeScript 实战',
    description: '类型体操与泛型应用',
    deadline: '2027-03-03 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 26,
    createTime: '2026-10-23 16:45:00',
  },
  {
    id: 40,
    title: 'Vue3 源码阅读',
    description: '响应式原理分析',
    deadline: '2027-03-05 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 19,
    createTime: '2026-10-22 08:30:00',
  },
  {
    id: 41,
    title: 'Node.js 基础',
    description: 'Express 接口开发',
    deadline: '2027-03-08 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 10,
    createTime: '2026-10-21 13:15:00',
  },
  {
    id: 42,
    title: '数据库入门',
    description: 'MySQL 增删改查',
    deadline: '2027-03-10 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 15,
    createTime: '2026-10-20 10:00:00',
  },
  {
    id: 43,
    title: '接口文档规范',
    description: 'Swagger 与 OpenAPI',
    deadline: '2027-03-12 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 7,
    createTime: '2026-10-19 15:30:00',
  },
  {
    id: 44,
    title: '项目部署实战',
    description: 'Nginx 与域名配置',
    deadline: '2027-03-15 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 3,
    createTime: '2026-10-18 09:45:00',
  },
  {
    id: 45,
    title: 'Git 高级操作',
    description: 'rebase 与冲突解决',
    deadline: '2026-12-12 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'closed',
    workCount: 44,
    createTime: '2026-10-17 12:20:00',
  },
  {
    id: 46,
    title: '前端自动化测试',
    description: 'Vitest 组件测试进阶',
    deadline: '2027-03-18 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 5,
    createTime: '2026-10-16 14:50:00',
  },
  {
    id: 47,
    title: '无障碍访问',
    description: 'ARIA 与键盘导航',
    deadline: '2027-03-20 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 0,
    createTime: '2026-10-15 08:10:00',
  },
  {
    id: 48,
    title: 'SEO 优化实践',
    description: '元信息与语义化标签',
    deadline: '2027-03-22 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 2,
    createTime: '2026-10-14 11:35:00',
  },
  {
    id: 49,
    title: '性能监控平台',
    description: '首屏与卡顿分析',
    deadline: '2027-03-25 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: 1,
    status: 'open',
    workCount: 9,
    createTime: '2026-10-13 16:05:00',
  },
  {
    id: 50,
    title: '毕业设计开题',
    description: '选题与方案设计',
    deadline: '2027-04-01 23:59:59',
    creatorId: 2,
    creatorName: '李老师',
    categoryId: null,
    status: 'open',
    workCount: 0,
    createTime: '2026-10-12 09:00:00',
  },
]

interface MockCategory {
  id: number
  name: string
  parentId: number
  sort: number
}

const mockCategories: MockCategory[] = [
  { id: 1, name: '前端开发', parentId: 0, sort: 1 },
  { id: 2, name: 'Vue', parentId: 1, sort: 1 },
  { id: 3, name: '小程序', parentId: 1, sort: 2 },
  { id: 4, name: '后端开发', parentId: 0, sort: 2 },
  { id: 5, name: 'Java', parentId: 4, sort: 1 },
  { id: 6, name: '数据可视化', parentId: 0, sort: 3 },
  { id: 7, name: 'UI 设计', parentId: 0, sort: 4 },
]

const mockTags: Tag[] = [
  { id: 1, name: 'Vue' },
  { id: 2, name: 'Web' },
  { id: 3, name: '小程序' },
  { id: 4, name: 'ECharts' },
  { id: 5, name: 'AI' },
  { id: 6, name: 'Java' },
]

function buildCategoryTree(): Category[] {
  const map = new Map<number, Category>()
  mockCategories.forEach((c) => {
    map.set(c.id, { ...c, children: [] })
  })
  const roots: Category[] = []
  map.forEach((node) => {
    const parent = node.parentId === 0 ? undefined : map.get(node.parentId)
    if (parent) parent.children.push(node)
    else roots.push(node)
  })
  const sortTree = (list: Category[]): void => {
    list.sort((a, b) => a.sort - b.sort || a.id - b.id)
    list.forEach((item) => sortTree(item.children))
  }
  sortTree(roots)
  return roots
}

function isSelfOrDescendant(categoryId: number, candidateParentId: number): boolean {
  const visited = new Set<number>()
  let current: MockCategory | undefined = mockCategories.find((c) => c.id === candidateParentId)
  while (current && !visited.has(current.id)) {
    if (current.id === categoryId) return true
    visited.add(current.id)
    if (current.parentId === 0) break
    const parentId = current.parentId
    current = mockCategories.find((c) => c.id === parentId)
  }
  return false
}


export function setupMock() {
  Mock.setup({
    timeout: '200-500', // 模拟网络延迟
  })

  // 3.1.1 POST /api/login —— 演示账号：学号 20230001，初始密码为学号后六位 230001
  Mock.mock('/api/login', 'post', (options) => {
    const { username, password } = JSON.parse(options.body)
    if (username === '20230001' && password === '230001') {
      return mockResult({ ...mockUser, username })
    }
    return { code: 0, msg: '账号或密码错误', data: null }
  })

  // 3.1.2 POST /api/logout —— 退出登录
  Mock.mock('/api/logout', 'post', () => mockResult(null))

 // 3.1.3 GET /api/auth/me —— 返回不含 token 的用户
  Mock.mock('/api/auth/me', 'get', () => {
    return mockResult({
      userId: mockUser.userId,
      username: mockUser.username,
      realName: mockUser.realName,
      role: mockUser.role,
    })
  })

  // 3.2.1 GET /api/tasks 任务列表（支持 status / keyword / 分页 / 排序）
  Mock.mock(/\/api\/tasks(\?.*)?$/, 'get', (options) => {
    const url = new URL(options.url, window.location.origin)
    const pageNum = Number(url.searchParams.get('pageNum') ?? 1)
    const pageSize = Number(url.searchParams.get('pageSize') ?? 10)
    const status = url.searchParams.get('status')
    const keyword = url.searchParams.get('keyword')?.trim()
    const sortOrder = url.searchParams.get('sortOrder') ?? 'desc'

    let list = [...mockTasks]
    if (status) list = list.filter((t) => t.status === status)
    if (keyword) list = list.filter((t) => t.title.includes(keyword))
    list.sort(
      (a, b) =>
        a.createTime.localeCompare(b.createTime) *
        (sortOrder === 'asc' ? 1 : -1),
    )

    const start = (pageNum - 1) * pageSize
    return mockResult({ total: list.length, list: list.slice(start, start + pageSize) })
  })

  // 3.2.2 GET /api/tasks/{id} 任务详情
  Mock.mock(/\/api\/tasks\/\d+$/, 'get', (options) => {
    const id = Number(options.url.match(/\/tasks\/(\d+)$/)?.[1])
    const task = mockTasks.find((t) => t.id === id)
    return task ? mockResult(task) : { code: 0, msg: '任务不存在', data: null }
  })

  // 3.2.3 POST /api/tasks 布置任务
  Mock.mock('/api/tasks', 'post', (options) => {
    const body = JSON.parse(options.body)
    const id = Math.max(0, ...mockTasks.map((t) => t.id)) + 1
    mockTasks.unshift({
      id,
      title: body.title,
      description: body.description ?? '',
      deadline: body.deadline,
      creatorId: 2,
      creatorName: '李老师',
      categoryId: body.categoryId ?? null,
      status: body.status ?? 'open',
      workCount: 0,
      createTime: '2026-12-16 10:00:00',
    })
    return mockResult(id)
  })

  // 3.2.4 PUT /api/tasks/{id} 编辑任务
  Mock.mock(/\/api\/tasks\/\d+$/, 'put', (options) => {
    const id = Number(options.url.match(/\/tasks\/(\d+)$/)?.[1])
    const task = mockTasks.find((t) => t.id === id)
    if (!task) return { code: 0, msg: '任务不存在', data: null }
    Object.assign(task, JSON.parse(options.body))
    return mockResult(null)
  })

  // 3.2.5 DELETE /api/tasks/{id} 删除任务
  Mock.mock(/\/api\/tasks\/\d+$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/tasks\/(\d+)$/)?.[1])
    const index = mockTasks.findIndex((t) => t.id === id)
    if (index === -1) return { code: 0, msg: '任务不存在', data: null }
    if (mockTasks[index].workCount > 0) {
      return { code: 0, msg: '该任务下已有作品，不可删除', data: null }
    }
    mockTasks.splice(index, 1)
    return mockResult(null)
  })

  // ---------- 分类模块 ----------

  Mock.mock('/api/categories', 'get', () => mockResult(buildCategoryTree()))

 
  Mock.mock('/api/categories', 'post', (options) => {
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name) return { code: 0, msg: '分类名称不能为空', data: null }
    const parentId = body.parentId ?? 0
    if (parentId !== 0 && !mockCategories.some((c) => c.id === parentId)) {
      return { code: 0, msg: '父分类不存在', data: null }
    }
    if (mockCategories.some((c) => c.parentId === parentId && c.name === name)) {
      return { code: 0, msg: '同级已存在同名分类', data: null }
    }
    const id = Math.max(0, ...mockCategories.map((c) => c.id)) + 1
    mockCategories.push({ id, name, parentId, sort: body.sort ?? 0 })
    return mockResult(id)
  })

  // PUT /api/categories/{id} 编辑分类（admin）
  Mock.mock(/\/api\/categories\/\d+$/, 'put', (options) => {
    const id = Number(options.url.match(/\/categories\/(\d+)$/)?.[1])
    const target = mockCategories.find((c) => c.id === id)
    if (!target) return { code: 0, msg: '分类不存在', data: null }
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name) return { code: 0, msg: '分类名称不能为空', data: null }
    const parentId = body.parentId ?? 0
    if (parentId !== 0 && !mockCategories.some((c) => c.id === parentId)) {
      return { code: 0, msg: '父分类不存在', data: null }
    }
    if (isSelfOrDescendant(id, parentId)) {
      return { code: 0, msg: '父分类不能是自身或其子分类', data: null }
    }
    if (mockCategories.some((c) => c.parentId === parentId && c.name === name && c.id !== id)) {
      return { code: 0, msg: '同级已存在同名分类', data: null }
    }
    target.name = name
    target.parentId = parentId
    if (body.sort !== undefined) target.sort = body.sort
    return mockResult(null)
  })

  // DELETE /api/categories/{id} 删除分类（admin）
  Mock.mock(/\/api\/categories\/\d+$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/categories\/(\d+)$/)?.[1])
    const index = mockCategories.findIndex((c) => c.id === id)
    if (index === -1) return { code: 0, msg: '分类不存在', data: null }
    if (mockCategories.some((c) => c.parentId === id)) {
      return { code: 0, msg: '该分类下存在子分类，不可删除', data: null }
    }
    mockCategories.splice(index, 1)
    return mockResult(null)
  })

  // ---------- 标签模块 ----------

  // GET /api/tags 标签列表
  Mock.mock('/api/tags', 'get', () => mockResult([...mockTags]))

  // POST /api/tags 新增标签（admin）
  Mock.mock('/api/tags', 'post', (options) => {
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name || name.length > 20) {
      return { code: 0, msg: '标签名称不能为空或超过 20 字', data: null }
    }
    if (mockTags.some((t) => t.name === name)) {
      return { code: 0, msg: '标签名称已存在', data: null }
    }
    const id = Math.max(0, ...mockTags.map((t) => t.id)) + 1
    mockTags.push({ id, name })
    return mockResult(id)
  })

  // PUT /api/tags/{id} 重命名标签（admin）
  Mock.mock(/\/api\/tags\/\d+$/, 'put', (options) => {
    const id = Number(options.url.match(/\/tags\/(\d+)$/)?.[1])
    const target = mockTags.find((t) => t.id === id)
    if (!target) return { code: 0, msg: '标签不存在', data: null }
    const body = JSON.parse(options.body)
    const name = String(body.name ?? '').trim()
    if (!name || name.length > 20) {
      return { code: 0, msg: '标签名称不能为空或超过 20 字', data: null }
    }
    if (mockTags.some((t) => t.name === name && t.id !== id)) {
      return { code: 0, msg: '标签名称已存在', data: null }
    }
    target.name = name
    return mockResult(null)
  })

  // DELETE /api/tags/{id} 删除标签（admin）
  Mock.mock(/\/api\/tags\/\d+$/, 'delete', (options) => {
    const id = Number(options.url.match(/\/tags\/(\d+)$/)?.[1])
    const index = mockTags.findIndex((t) => t.id === id)
    if (index === -1) return { code: 0, msg: '标签不存在', data: null }
    mockTags.splice(index, 1)
    return mockResult(null)
  })


  console.info('[mock] 已注册 login / logout / auth/me / tasks / categories / tags')
}
