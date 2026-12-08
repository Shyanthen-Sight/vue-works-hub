# 协作约定

本项目是前后端共用的单仓库（monorepo），2 人协作：前端负责 `frontend/`，后端负责 `backend/`。

## 分支模型：GitHub Flow

只有一条长期分支 `main`，永远保持可运行。所有改动在**短期分支**上完成，通过 PR 合并后删除分支。

**不要创建长期 `dev` / `develop` / `release` 分支**——我们没有版本发布节奏，多一层只会多一次合并和冲突。

## 分支命名

| 前缀 | 用途 | 示例 |
| :--- | :--- | :--- |
| `frontend/feat/*` | 前端新功能 | `frontend/feat/login` |
| `frontend/fix/*` | 前端修复 | `frontend/fix/401-redirect` |
| `backend/feat/*` | 后端新功能 | `backend/feat/task-crud` |
| `backend/fix/*` | 后端修复 | `backend/fix/deadline-check` |
| `docs/*` | 只改文档或契约 | `docs/api-v3-fields` |

分支名短而有描述性；`/` 在 GitHub 上会显示为分组，便于一眼分辨谁在改什么。

## 目录所有权

- 前端只改 `frontend/`，后端只改 `backend/` —— 这是前后端能同时开发、几乎不冲突的根本原因。
- 共享文件：`README.md`、`.gitignore`、`docs/`、`deploy/`。改动前两人确认，**单独开一个 PR**，不要夹在功能分支里。
- 接口契约的唯一权威源是飞书接口文档。改契约时顺序固定：先改飞书 → 再同步 `docs/api.md` → 再同步 `frontend/src/types/index.ts` 与 `frontend/src/api/`。

## 日常流程

```bash
# 每次开工先同步主干
git switch main && git pull origin main
git switch -c frontend/feat/xxx

# 开发、提交、推送
git add .
git commit -m "feat(auth): 登录页与 token 拦截"
git push -u origin frontend/feat/xxx
```

在 GitHub 开 PR：`base: main` ← `compare: frontend/feat/xxx` → 对方 approve → Merge → 删除源分支。

合并后回到主干并清理：

```bash
git switch main && git pull origin main
git branch -d frontend/feat/xxx
```

分支落后主干时用 `git fetch origin && git rebase origin/main`，比 merge 更干净。后合并的人在 PR 页面点 `Update branch` 即可。

## 提交信息

采用 Conventional Commits：`feat(auth): ...`、`fix(upload): ...`、`docs(api): ...`、`chore(deps): ...`。一个提交只做一件事，方便回滚。

## PR 要求

- 标题写清改了什么，正文按 `.github/pull_request_template.md` 填写
- 只改自己负责的目录；共享文件变动要在正文里说明
- 至少 **1 个非作者** 的 approve 后合并，合并后删除源分支
- 前端改动提交前跑 `npm run build`；后端改动跑对应测试

## 分支保护（升级 GitHub Pro 后再启用）

GitHub 官方文档明确：**Free 账号的私有仓库不支持分支保护规则、规则集（rulesets）和 CODEOWNERS**。申请 [Student Developer Pack](https://education.github.com/pack) 免费拿到 GitHub Pro 后，在 `Settings → Branches` 对 `main` 配置：

- `Require a pull request before merging`，`Required approvals = 1`
- 勾选 `Do not allow bypassing the above settings`（管理员也受约束）
- 保持默认：禁止 force push、禁止删除分支
- 可选：`Require conversation resolution`、开启 `Automatically delete head branches`

⚠️ **2 人团队不要勾选 `Require review from Code Owners`**：前端 PR 的 owner 就是作者本人，而 GitHub 不允许作者批准自己的 PR，会导致 PR 永远无法合并。让 `.github/CODEOWNERS` 只负责自动指派评审即可。
