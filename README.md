# Vue-Works-Hub

Vue 前端期末作业收集与管理系统 · 前后端分离单仓库。

## 文档

所有文档统一维护在飞书，仓库不保存文档副本：

- 飞书协作文档：https://xcnt3pwz9ysp.feishu.cn/wiki/G3ULwbrMniHb1Vk3PLtc3XHhndb
  - 「二.接口文档」— 前后端接口契约（唯一权威源）
  - 「三.Git 协作规范」— 分支、PR、目录所有权与分支保护

## 分工与目录

| 目录 | 负责人 | 技术栈 |
| :--- | :--- | :--- |
| `frontend/` | 前端 | Vue 3 + Vite + TypeScript |
| `backend/` | 后端 | Java + Spring Boot + MyBatis + MySQL |
| `deploy/` | 后端 | 部署配置与脚本（凭证不入库） |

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

根 `.gitignore` 忽略所有 `.env*` 文件（仅放行 `.env.example`），本地配置不会入库。未配置时 `request.ts` 默认使用 `/api`，联调时把 `vite.config.ts` 的代理目标改成后端地址即可。

## 协作

- 分支：GitHub Flow，从 `main` 切 `frontend/*` / `backend/*`，PR 合并后删除源分支；完整规范见飞书「三.Git 协作规范」
- 契约变更只改飞书，再同步 `frontend/src/types/index.ts` 与 `frontend/src/api/`，仓库内不放文档副本
- 全局样式写 `frontend/src/style.css`，组件样式写 `.vue` 的 `<style scoped>`
- 代码归属与 PR 模板见 `.github/CODEOWNERS`、`.github/pull_request_template.md`（GitHub Pro 已启用）
