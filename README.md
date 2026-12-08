# Vue-Works-Hub

Vue 前端期末作业收集与管理系统 · 前后端分离单仓库。

## 分工

| 目录 | 负责人 | 技术栈 |
| :--- | :--- | :--- |
| `frontend/` | 前端 | Vue 3 + Vite + TypeScript |
| `backend/` | 后端 | Java + Spring Boot + MyBatis + MySQL |

## 目录结构

```
Vue-Works-Hub/
├── docs/       接口契约、数据库、部署、服务器对接文档
├── deploy/     部署配置与脚本（凭证不入库）
├── frontend/   Vue 前端
└── backend/    Spring Boot 后端
```

## 快速开始

前端：

```bash
cd frontend
npm install
npm run dev
```

后端：待后端负责人补充。

## 环境变量（前端）

```bash
cd frontend
cp .env.example .env.development
npm run dev
```

根 `.gitignore` 忽略所有 `.env*` 文件（仅放行 `.env.example`），本地配置不会入库。未配置时 `request.ts` 默认使用 `/api`，`vite.config.ts` 的代理目标改成后端地址即可联调。

## 接口契约

唯一权威源为飞书接口文档，本地索引与联调自检见 [`docs/api.md`](docs/api.md)。前端协议层已落地：

- `frontend/src/types/index.ts` — `Result<T>` / `PageBean<T>` / 业务实体占位
- `frontend/src/utils/request.ts` — Bearer Token、401 清态、双轨错误判定、上传下载
- `frontend/src/stores/user.ts` — 登录态持久化
- `frontend/src/router/index.ts` — 路由守卫
- `frontend/src/api/` — 按契约模块逐个封装接口（待编写）
- `frontend/src/mock/` — `VITE_USE_MOCK` 控制的 Mock 骨架

## 约定

- 根目录 `.gitignore` 前后端共用，凭证文件（`.env`、`application-local.yml`）不入库
- 契约变更先改飞书文档，再同步 `src/types/index.ts` 与 `docs/api.md`
- 全局样式写 `frontend/src/style.css`，组件样式写 `.vue` 的 `<style scoped>`
- 分支：GitHub Flow，从 `main` 切 `frontend/*` / `backend/*`，PR 合并后删除源分支；命名、目录所有权、PR 规范见 [CONTRIBUTING.md](CONTRIBUTING.md)
- 代码归属与 PR 模板见 `.github/CODEOWNERS`、`.github/pull_request_template.md`（Free 私有仓库暂不生效，升级 Pro 后启用）
