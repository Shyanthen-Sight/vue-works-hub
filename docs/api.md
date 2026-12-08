# 接口契约索引

> 唯一权威源：飞书文档 <https://xcnt3pwz9ysp.feishu.cn/wiki/G3ULwbrMniHb1Vk3PLtc3XHhndb>
>
> 本文件**不复制接口全文**，避免双份文档漂移。路径、参数、字段级定义一律以飞书「接口文档」章节为准；本文件只记录基线约定、本地代码对照和联调自检。契约有变更时先改飞书，再同步 `frontend/src/types/index.ts`。

## 契约基线

- 版本：v3.0（37 个接口 / 9 个模块 / 24 个唯一路径，全部为正式接口）
- 鉴权：`Authorization: Bearer <token>`，token 有效期 24 小时
- 响应：`Result<T>`，HTTP status 与 `Result.code` **双轨判定**
- 分页：`PageBean<T>`
- 上传：`multipart/form-data`，返回 `fileId`；封面字段为 `coverFileId`
- 下载：`responseType: 'blob'`
- 账号：由 `db/init.sql` 预置，初始密码为账号后 6 位，BCrypt 存储
- 服务器资源未配置时，相关接口返回空列表而不是报错

## 本地代码对照

| 契约概念 | 本地实现 |
| :--- | :--- |
| `Result<T>` / `PageBean<T>` / 状态码 | `frontend/src/types/index.ts` |
| Bearer Token、401 清态、错误码、上传下载 | `frontend/src/utils/request.ts` |
| Token 本地持久化 | `frontend/src/stores/user.ts` |
| 角色权限与路由守卫 | `frontend/src/router/index.ts` |
| baseURL / 代理目标 | `frontend/.env.example`、`frontend/vite.config.ts` |
| Mock 开关 | `VITE_USE_MOCK`、`frontend/src/mock/index.ts` |
| 接口封装 | `frontend/src/api/`（按模块分文件，尚未编写） |

## 前端落地顺序

1. 先按飞书「接口文档」的模块顺序，在 `src/types/index.ts` 补齐业务实体字段
2. 在 `src/api/` 下一模块一文件封装接口，路径与参数逐字对照契约
3. 再写页面：登录 → 作品列表/详情 → 提交作品 → 评分 → 统计 → 分类/标签/用户管理 → 通知
4. 后端未启动期间，按契约在 `src/mock/index.ts` 注册对应 Mock；联调时置 `VITE_USE_MOCK=false`

## 联调自检

1. 所有请求都带 `Authorization: Bearer <token>`
2. 401 时清除登录态并跳转登录页
3. HTTP status 与 `Result.code` 都做了失败判定
4. 错误码表逐项映射为用户可读提示
5. `multipart/form-data` 上传不手动设置 `Content-Type`
6. `blob` 下载能正确还原文件名与内容
7. 分页入参与 `PageBean<T>` 字段名、总数一致
8. 作品状态机流转不越级
9. 截止时间前后端校验规则一致
10. 级联删除后列表刷新为空且不残留脏数据
11. 服务器资源未配置时页面展示空状态而非报错
12. 用 `db/init.sql` 初始化的账号登录，验证改分、分类标签 CRUD、文件删除

## 环境变量

`.env` / `.env.local` / `.env.*.local` 一律不入库；`.env.development` 与 `.env.production` 同样被根 `.gitignore` 忽略。新成员 clone 后执行：

```bash
cd frontend
cp .env.example .env.development
```

未配置任何环境变量时，`request.ts` 默认使用 `/api`，仍可正常启动。
