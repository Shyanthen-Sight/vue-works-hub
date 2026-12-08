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

## 约定

- 根目录 `.gitignore` 前后端共用，凭证文件（`.env`、`application-local.yml`）不入库
- 分支：从 `main` 切 `frontend/*` / `backend/*`，完成后 PR 合并
