# Vue\-Works\-Hub

# 一\.技术栈选型



## 前端技术栈

|技术|版本|作用|
|---|---|---|
|Node\.js|18 LTS 及以上|运行环境，Vite 启动与依赖安装|
|Vue|3\.5|前端框架，组合式 API 与单文件组件|
|Vite|5\.x|开发服务器与构建工具，热更新、按需编译|
|Vue Router|4\.x|单页路由，history 模式与路由懒加载|
|Pinia|2\.x|全局状态管理，保存登录信息与任务上下文|
|Element Plus|2\.x|UI 组件库，表格、分页、表单、上传、弹窗|
|Axios|1\.x|HTTP 请求库，统一封装请求与响应拦截器|
|ECharts|5\.x|提交情况统计图表（可选）|
|Sass|1\.x|样式预处理，变量、嵌套与主题色（可选）|
|ESLint \+ Prettier|随项目|代码规范检查与格式化|



## 后端技术栈

|技术|版本|作用|
|---|---|---|
|Java|JDK 25|开发语言|
|Maven|3\.6 及以上|依赖管理与项目构建|
|Spring Boot|2\.7\.18|基础框架，内嵌 Tomcat|
|Spring MVC|随 Spring Boot|REST 接口开发|
|Spring Validation|随 Spring Boot|请求参数校验|
|MyBatis|2\.3\.1|持久层框架，XML 映射与动态 SQL|
|PageHelper|1\.4\.7|分页插件，配合 PageBean 使用|
|MySQL|8\.0|关系型数据库|
|mysql\-connector\-j|8\.0\.33|MySQL 数据库驱动|
|HikariCP|Spring Boot 内置|数据库连接池|
|Lombok|1\.18\.30|简化实体类代码，如 @Data|
|Spring MultipartFile|内置|接收 zip 压缩包上传|
|java\.nio\.file / java\.util\.zip|JDK 内置|文件存盘、删除、zip 合法性校验|
|WebMvcConfigurer|内置|跨域配置|
|@RestControllerAdvice|内置|全局异常处理，统一返回 Result|
|springdoc\-openapi\-ui|1\.7\.0|自动生成在线接口文档（可选）|



---

# 二\.接口文档

前后端唯一契约。本文档定义全部接口的请求、响应、字段与错误，前端据此写 `src/api/` 与 TS 类型，后端据此写 Controller / VO。任何接口变更遵循「先改文档、再写代码、只增不改」。

## 文档信息

|项目|内容|
|---|---|
|版本|v3\.0（可直接联调版）|
|接口基线|37 个接口、9 个业务模块，全部为正式接口，无优先级区分、无预留占位|
|技术栈|前端 Vue 3 \+ Vite \+ TS \+ Axios；后端 Spring Boot 2\.7\.18 \+ MyBatis \+ MySQL 8\.0|
|唯一外部依赖|老师服务器地址与鉴权方式（仅影响 3\.9 资源接口的取值，不影响其余 36 个接口联通）|
|维护方式|后端改字段必须同步本文档，前端按第 4 节附录更新 TS interface|

### 修订记录

|版本|日期|变更|
|---|---|---|
|v1\.0|2026\-12\-09|初稿：18 个接口、通用约定、字段级说明与错误码表|
|v2\.0|2026\-12\-09|补任务实体、封面上传、预览、点赞、浏览量、评分明细；修 8 处冲突；29 个接口|
|v3\.0|2026\-12\-09|全量补齐：新增分类 / 标签管理 6 个、评分改分 1 个、文件清理 1 个，共 37 个；消除全部悬空引用；确定账号来源、token 有效期、分页排序、截止时间校验、点赞态；37 个接口统一四段式；第 5 节改为联调与部署约定|

### 术语与缩写 

|术语|含义|
|---|---|
|token|登录凭证，JWT 字符串，放请求头 Authorization|
|Result|统一响应包装，字段 code / msg / data|
|PageBean|分页包装，字段 total / list|
|fileId|文件标识，由上传接口返回，不暴露磁盘路径|
|taskId|作业任务 ID，作品与上传文件的归属|
|admin|老师 / 助教角色；student 为学生角色|
|本人|student 且资源 studentId 等于当前登录用户|

### 设计原则

|原则|说明|示例|
|---|---|---|
|只增不改|新增接口按同一套约定补充，不改已有字段名与返回结构|后续加接口先更新本文档<br>|
|统一响应|除文件下载外，所有接口返回 Result 包装|列表为 Result\<PageBean\<Work\>\>|
|双层状态|HTTP 管传输 / 鉴权，Result\.code 管业务，职责不重叠|401 跳登录、code=0 弹 msg<br>|
|子资源动作|对资源的动作作为子路径，避免一个接口多种语义|/api/works/\{id\}/status|
|单一数据源|共用对象集中定义在第 4 节，接口详情只引用不重复定义|Work、Task、Dashboard|
|文档先行|后端改字段先改文档，前端按文档同步类型，避免联调返工|不兼容变更必须列入第 5 节|

## 1 基础约定

### 1\.1 URL 与 HTTP 方法

所有接口以 `/api` 开头，路径参数用 `{id}` 表示。方法语义：GET 查询（无角色校验）、POST 新建 / 提交、PUT 编辑、DELETE 删除。列表接口统一分页，参数见 1\.8。

|方法|语义|请求体|典型返回|
|---|---|---|---|
|GET|查询，只读、可缓存|无，参数走路径或查询串|Result\<T\> / Result\<PageBean\<T\>\> / 文件流|
|POST|新建资源或提交动作|JSON 或 multipart/form\-data|Result\<Long\> / Result\<T\>|
|PUT|编辑已有资源或改分|JSON，只传要改的字段（改分除外）|Result\<null\> / Result\<Double\>|
|DELETE|删除资源|无|Result\<null\>|

### 1\.2 认证方式与账号来源

登录后返回 token，前端存 localStorage，后续请求头携带 `Authorization: Bearer <token>`。**token 有效期 24 小时**，本期不提供刷新接口；过期后后端返回 401，前端清 localStorage 并跳登录页重新登录。SPA 刷新后必须调用 `GET /api/auth/me` 重新校验 token 并取回权威用户信息，不得仅依赖 localStorage 判断权限。

```text
POST /api/login → 返回 token + 用户信息
   ├─ 写入 localStorage（token / userId / role）
   └─ 后续请求 Header: Authorization: Bearer <token>
         ├─ 页面刷新 → GET /api/auth/me 校验并恢复用户信息
         └─ 401 → 清 localStorage → 跳转登录页
```

**账号来源（已确定）**：本期不提供注册、批量导入、改密接口。全部账号由后端 `backend/src/main/resources/db/init.sql` 预置，初始密码规则为**学号 / 工号后 6 位**，密码在库中以 BCrypt 密文存储。学生账号 `role=student`，老师与助教账号 `role=admin`。前端联调前先执行该 SQL 造测试数据；如需修改密码，由具备数据库权限的管理员直接更新，不走 API。

|约定项|值|
|---|---|
|账号初始化|db/init\.sql 预置，无注册接口|
|初始密码|学号 / 工号后 6 位，BCrypt 存储|
|token 有效期|24 小时，无 refresh 接口，过期 401 重登|
|登录请求|username（学号 / 工号）\+ password|

### 1\.3 统一响应格式

除 `GET /api/files/download` 直接返回文件流外，所有接口返回 Result 包装。列表类接口的 data 为 PageBean。

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "total": 100,
    "list": [ { "id": 12, "title": "校园二手交易平台" } ]
  }
}
```

|字段|类型|含义|
|---|---|---|
|code|int|业务码，1 成功 / 0 失败，仅 HTTP 200 时判断|
|msg|string|成功为 success；失败为具体原因，前端直接弹给用户|
|data|T|业务数据，失败时为 null；前端拦截器解包后交给业务代码|
|total|long|PageBean 总条数，分页器 total 取此值|
|list|T\[\]|PageBean 当前页数据，表格取此值；无数据时为空数组|

### 1\.4 状态码与错误码

采用**双层状态**：HTTP 状态码表达传输 / 鉴权层结果，Result\.code 表达业务层结果，两者不重叠。

|HTTP|场景|响应体|前端处理|
|---|---|---|---|
|200|请求到达且业务已执行|Result\<T\>|进入第二层判断|
|401|未登录 / token 失效 / 过期|可为空，前端不解析|清 localStorage，跳登录页|
|403|已登录但角色无权或非本人资源|Result\(code=0\)|提示「无权限」|
|404|路径 / 资源 / 文件不存在|—|提示目标不存在|
|413|上传文件超过大小上限|Result\(code=0\)|提示文件过大|
|500|服务端异常|—|提示服务异常，不暴露堆栈|

|code|msg|典型场景|前端处理|
|---|---|---|---|
|1|success|业务成功|取 data 交给业务代码|
|0|具体原因|参数校验失败、账号或密码错误、重复提交、任务逾期、任务已截止、非法状态转换、zip 非法、图片类型非法、评分越界、重复评分、未评分不可改分、重复点赞、取消未点赞、名称重复、分类 / 标签 / 文件被引用不可删、任务下有作品不可删、文件被作品引用|弹 msg 提示，终止后续逻辑|

细粒度业务错误靠 msg 区分，不新增业务码。前端拦截器固定处理顺序：

```text
if HTTP == 401    → 清登录态 → 跳登录页 → 终止
if HTTP != 200    → 按 HTTP 层映射提示 → 终止
if body.code == 1 → return body.data
else              → 弹 body.msg → 终止
```

### 1\.5 角色与权限矩阵

权限是**两个独立维度**，接口清单用「登录态」「角色」两列分别标注，组合判定：先过登录态，再过角色。

|登录态|含义|前端|后端|
|---|---|---|---|
|公开|无需 token|不注入 Authorization|不校验|
|登录|必须携带有效 token|注入 Authorization|过滤器校验，失效返回 401|

|角色|含义|校验规则|
|---|---|---|
|任意|不限制角色|通过登录态即可|
|student|仅学生|不符返回 403|
|admin|仅老师 / 助教|不符返回 403|
|本人|student 且资源 studentId 等于当前用户|不符返回 403|
|admin 本人|admin 且评分记录 raterId 等于当前用户|不符返回 403，用于改分接口|

GET 只读接口一律不做角色校验；写操作按角色校验。角色能力矩阵：

|能力|student|admin|
|---|---|---|
|提交作品、编辑 / 换文件本人作品|✓（本人）|—|
|上传文件、发表评论、点赞 / 取消点赞|✓|✓|
|四维评分、修改本人评分|—|✓|
|审核 / 评优秀 / 下架 / 状态流转|—|✓|
|删除任意作品 / 评论|—|✓|
|布置 / 编辑 / 删除任务|—|✓|
|分类 / 标签 / 文件的新增、编辑、删除|—|✓|

### 1\.6 作品状态机

每个动作由**目标状态唯一表达**。状态流转仅限 admin，非法转换返回 code=0。

|当前状态|动作|目标状态|说明|
|---|---|---|---|
|pending|审核通过|passed|作品进入公开列表|
|pending|驳回下架|offline|未通过审核|
|passed|评优秀|excellent|进入优秀作品展示 / 瀑布流|
|excellent|取消优秀|passed|退回普通通过态|
|passed / excellent|下架|offline|违规或撤回展示|
|offline|恢复待审|pending|重新进入待审核|

```text
pending ──通过──▶ passed ──评优秀──▶ excellent
   │                 ▲                  │
   │                 └──── 取消优秀 ─────┘
   └──驳回──▶ offline ◀──下架── passed / excellent
```

状态枚举：pending 待审核、passed 已通过、excellent 优秀作品、offline 已下架。列表默认只展示 passed 与 excellent，pending / offline 需显式传 status 筛选或由 admin 查看。

### 1\.7 删除与级联约定

|删除对象|级联行为|说明|
|---|---|---|
|作品|关联评论、评分明细、点赞记录一并删除<br>|避免孤儿数据与残留统计；文件不随作品删除，见下一条|
|文件|被作品引用（fileId / coverFileId）时拒绝删除，返回 code=0|由 DELETE /api/files/\{fileId\} 手动清理，或后端定时任务扫描无引用文件后清理；不在前端暴露自动清理|
|评论|仅删除该条评论|不影响作品与评分|
|任务|该任务下已有作品时拒绝删除，返回 code=0|防止作品失去归属与重复提交校验失效|
|分类|被作品引用或存在子分类时拒绝删除，返回 code=0|保持筛选数据完整|
|标签|被作品引用时拒绝删除，返回 code=0|保持筛选与词云数据完整|

### 1\.8 分页与排序约定

所有分页接口（作品列表、任务列表、评论列表）统一使用以下参数，后端不得另起参数名。

|参数|类型|默认值|含义|
|---|---|---|---|
|pageNum|int|1|页码，从 1 开始|
|pageSize|int|10|每页条数，上限 100，超过按 100 处理|
|sortBy|string|createTime|排序字段，仅作品列表支持：createTime / viewCount / likeCount / avgScore|
|sortOrder|string|desc|升序 asc / 降序 desc；热度排行与最新作品用 desc，前端显式传值避免歧义|

### 1\.9 任务截止时间校验

涉及「写作业数据」的三个操作统一校验任务状态：`POST /api/files/upload`、`POST /api/works`、`PUT /api/works/{id}`（仅当请求体含 fileId / coverFileId 时）。后端判定条件为任务 `deadline` 未过且 `status=open`，不满足返回 code=0、msg 说明「任务已截止」。**编辑文字元数据（只改标题 / 描述 / 分类 / 标签）不受截止时间限制**；状态流转、评分、评论、点赞、浏览量上报同样不受限。前端在提交页按 Task\.deadline 提前禁用按钮，但以后端校验为准。

### 1\.10 接口文件树

37 个接口按职责分布在 `src/api/`，9 个业务模块各一个文件，统一从 `request.ts` 引入 Axios 实例。

```text
src/api/
├── request.ts              # Axios 实例 + 拦截器（baseURL / token / 401 / Result 解包）
├── auth.ts                  # 认证：login / logout / me
├── tasks.ts                 # 任务：列表 / 详情 / 布置 / 编辑 / 删除
├── works.ts                 # 作品：列表 / 详情 / 提交 / 编辑 / 状态流转 / 删除 / 浏览 / 点赞 / 取消点赞
├── files.ts                 # 文件：上传 / 下载 / 预览 / 删除
├── comments.ts              # 评论：列表 / 发表 / 删除
├── categories.ts            # 分类树 / 新建 / 编辑 / 删除 + 标签列表 / 新建 / 重命名 / 删除
├── scores.ts                # 评分：提交 / 改分 / 查询明细
├── dashboard.ts             # 看板统计
└── resources.ts             # 服务器资源
```

后端 Controller 按同一模块划分，每个文件对应一个 Controller；共用对象定义见第 4 节，前端 TS interface 按 4\.1\~4\.11 一一建立。

## 2 接口清单

全部 37 个接口按模块汇总如下，详情见第 3 节。「登录态」「角色」两列分别对应 1\.5 的两个维度，组合判定；全部为正式接口，无优先级区分、无预留占位。

|模块|方法|路径|登录态|角色|说明|
|---|---|---|---|---|---|
|认证|POST|/api/login|公开|任意|登录，返回 token \+ 用户信息|
|认证|POST|/api/logout|登录|任意|退出登录，后端作废 token|
|认证|GET|/api/auth/me|登录<br>|任意|当前用户，刷新后恢复登录态|
|任务|GET|/api/tasks|登录<br>|任意|任务分页列表，学生据此取得 taskId|
|任务|GET|/api/tasks/\{id\}|登录|任意|任务详情，展示要求与截止时间|
|任务|POST|/api/tasks|登录|admin<br>|布置作业任务、设截止时间|
|任务|PUT|/api/tasks/\{id\}|登录|admin|编辑任务，可提前置为 closed|
|任务|DELETE|/api/tasks/\{id\}|登录|admin|删除任务，有作品时拒绝|
|作品|GET|/api/works|登录|任意|作品分页列表，多条件筛选与排序|
|作品|GET|/api/works/\{id\}|登录|任意|作品详情，含当前用户点赞态|
|作品|POST|/api/works|登录|student|提交作品，两步提交的第二步|
|作品|PUT|/api/works/\{id\}|登录|本人|编辑元数据，可换文件|
|作品|PUT|/api/works/\{id\}/status|登录|admin|状态流转，规则见 1\.6|
|作品|DELETE|/api/works/\{id\}|登录|admin|删除作品，级联见 1\.7|
|作品|POST|/api/works/\{id\}/view|登录|任意|浏览量上报，供热度排行|
|作品|POST|/api/works/\{id\}/like|登录|任意|点赞，后端按用户防重|
|作品|DELETE|/api/works/\{id\}/like|登录|任意|取消点赞|
|文件|POST|/api/files/upload|登录|student|上传作品 zip 或封面图|
|文件|GET|/api/files/download|登录|任意|下载文件流，不套 Result|
|文件|GET|/api/files/preview|登录|任意|iframe 安全预览入口|
|文件|DELETE|/api/files/\{fileId\}|登录|admin|清理无引用文件，被引用时拒绝|
|评论|GET|/api/comments|登录|任意|按作品分页查评论|
|评论|POST|/api/comments|登录|任意|发表评论|
|评论|DELETE|/api/comments/\{id\}|登录|admin|删除评论|
|分类标签|GET|/api/categories|登录|任意|分类树，填充下拉与筛选器|
|分类标签|POST|/api/categories|登录|admin|新建分类|
|分类标签|PUT|/api/categories/\{id\}|登录|admin|编辑分类名称 / 父级 / 排序|
|分类标签|DELETE|/api/categories/\{id\}|登录|admin|删除分类，被引用或有子分类时拒绝|
|分类标签|GET|/api/tags|登录|任意|标签列表|
|分类标签|POST|/api/tags|登录|admin|新建标签，名称重复拒绝|
|分类标签|PUT|/api/tags/\{id\}|登录|admin|标签重命名，名称重复拒绝|
|分类标签|DELETE|/api/tags/\{id\}|登录|admin|删除标签，被引用时拒绝|
|评分|POST|/api/scores|登录|admin|提交四维评分，每人每作品一次|
|评分|PUT|/api/scores/\{workId\}|登录|admin 本人|修改本人评分，返回新均分|
|评分|GET|/api/scores/\{workId\}|登录|任意|评分明细 \+ 平均分|
|看板|GET|/api/dashboard/statistics|登录|任意|看板聚合统计，供 Echarts|
|服务器资源|GET|/api/resources|登录|任意|老师服务器资源列表，后端代理|

跨模块数据流向：GET /api/tasks 产出 taskId → POST /api/files/upload 消费 taskId 并产出 fileId / coverFileId → POST /api/works 消费三者并产出 workId → 评论、点赞、浏览量、评分、状态流转、下载、预览均消费 workId 或 fileId。所有字段均在第 4 节有定义，无悬空引用。

## 3 接口详情

每个接口统一四段式：说明与权限 → 参数表 → 请求示例 → 响应示例。共用对象字段见第 4 节，此处只标来源，不重复定义。

### 3\.1 认证模块

#### 3\.1\.1 POST /api/login 登录

**说明**：账号由 db/init\.sql 预置（见 1\.2），username 为学号 / 工号，password 初始为账号后 6 位。**权限**：公开。**返回**：Result\<LoginUser\>，含 token，字段见 4\.1。

|字段|类型|必填|含义|
|---|---|---|---|
|username|string|是|登录账号，学号 / 工号|
|password|string|是|密码，BCrypt 校验|



```json
{ "username": "20230001", "password": "300001" }
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "token": "eyJhbGci...",
    "userId": 1,
    "username": "20230001",
    "realName": "张三",
    "role": "student"
  }
}
```

失败：账号不存在或密码错误返回 `{ "code": 0, "msg": "账号或密码错误", "data": null }`，不区分具体原因防止账号枚举。

#### 3\.1\.2 POST /api/logout 退出登录

**说明**：后端将当前 token 作废（加入短期黑名单，有效期与 token 剩余时长一致）；前端同时清 localStorage 并跳登录页。**权限**：登录。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|Header|Authorization|string|是|Bearer \<token\>|
|请求体|无|—|—|无请求体|

```text
POST /api/logout
Authorization: Bearer <token>
```

```json
{ "code": 1, "msg": "success", "data": null }
```

#### 3\.1\.3 GET /api/auth/me 当前用户

**说明**：校验当前 token 是否有效并返回权威用户信息，供 SPA 刷新后恢复登录态与权限矩阵。响应不含 token。**权限**：登录。**返回**：Result\<LoginUser\>（字段见 4\.1）。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|Header|Authorization|string|是|Bearer \<token\>|
|查询 / 请求体|无|—|—|无参数|

```text
GET /api/auth/me
Authorization: Bearer <token>
```

```json
{
  "code": 1,
  "msg": "success",
  "data": { "userId": 1, "username": "20230001", "realName": "张三", "role": "student" }
}
```

token 无效或过期返回 HTTP 401，前端清登录态并跳登录页，不返回业务码。

### 3\.2 任务模块

任务是作品与上传文件的归属实体。学生通过任务列表取得 taskId 后才能上传与提交；老师通过本模块布置作业、设置截止时间。Task 对象字段见 4\.2。

#### 3\.2\.1 GET /api/tasks 任务列表

**说明**：分页查询作业任务，学生用于选择待交任务，老师用于查看进度。**权限**：登录。**返回**：Result\<PageBean\<Task\>\>。

|字段|类型|必填|默认值|含义|
|---|---|---|---|---|
|pageNum|int|否|1|页码，见 1\.8|
|pageSize|int|否|10|每页条数，上限 100|
|status|string|否|—|open 进行中 / closed 已截止，不传查全部|
|keyword|string|否|—|任务标题模糊搜索|
|sortOrder|string|否|desc|按 createTime 排序，asc / desc|

```text
GET /api/tasks?pageNum=1&pageSize=10&status=open&sortOrder=desc
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "total": 3,
    "list": [
      { "id": 1, "title": "Vue 期末大作业", "description": "提交可运行的 Vue 项目压缩包", "deadline": "2026-12-31 23:59:59", "creatorId": 3, "creatorName": "李老师", "categoryId": 2, "status": "open", "workCount": 42, "createTime": "2026-12-01 09:00:00" }
    ]
  }
}
```

#### 3\.2\.2 GET /api/tasks/\{id\} 任务详情

**说明**：按任务 ID 查询详情，用于提交页展示作业要求与截止时间。**权限**：登录。**返回**：Result\<Task\>（完整字段见 4\.2）。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|任务 ID，如 /api/tasks/1|

```text
GET /api/tasks/1
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "id": 1, "title": "Vue 期末大作业", "description": "提交可运行的 Vue 项目压缩包",
    "deadline": "2026-12-31 23:59:59", "creatorId": 3, "creatorName": "李老师",
    "categoryId": 2, "status": "open", "workCount": 42, "createTime": "2026-12-01 09:00:00"
  }
}
```

#### 3\.2\.3 POST /api/tasks 布置任务

**说明**：老师新建作业任务。status 由后端按 deadline 自动计算，也可由 admin 显式指定（见 4\.2）。**权限**：admin。**返回**：Result\<Long\>，data 为新任务 ID。

|字段|类型|必填|含义|
|---|---|---|---|
|title|string|是|任务标题，如「Vue 期末大作业」|
|description|string|否|作业要求说明|
|deadline|string|是|截止时间，yyyy\-MM\-dd HH:mm:ss|
|categoryId|int|否|默认分类 ID，用于提交表单预选，为空表示不限制|
|status|string|否|open / closed，不传由后端按 deadline 计算|

```json
{
  "title": "Vue 期末大作业",
  "description": "提交可运行的 Vue 项目压缩包",
  "deadline": "2026-12-31 23:59:59",
  "categoryId": 2
}
```

```json
{ "code": 1, "msg": "success", "data": 1 }
```

#### 3\.2\.4 PUT /api/tasks/\{id\} 编辑任务

**说明**：修改任务信息，只传要改的字段。admin 可将 status 显式置为 closed 提前截止，手动值优先于 deadline 自动计算（见 4\.2）。**权限**：admin。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|任务 ID|
|请求体|title / description / deadline / categoryId / status|同 3\.2\.3|否|全部选填，只传要改的字段|

```json
{ "deadline": "2027-01-10 23:59:59", "status": "closed" }
```

```json
{ "code": 1, "msg": "success", "data": null }
```

#### 3\.2\.5 DELETE /api/tasks/\{id\} 删除任务

**说明**：删除任务；该任务下已有作品时按 1\.7 拒绝删除。**权限**：admin。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|任务 ID|

```text
DELETE /api/tasks/1
```

```json
{ "code": 1, "msg": "success", "data": null }
{ "code": 0, "msg": "该任务下已有作品，不可删除", "data": null }
```

### 3\.3 作品模块

作品提交采用「先上传拿 fileId，再提交元数据」两步流程：taskId 来自任务模块，fileId / coverFileId 来自文件模块，categoryId / tagIds 来自分类标签模块，评分与互动数据由后端聚合进 Work。截止时间校验统一见 1\.9。Work 对象字段见 4\.3。

#### 3\.3\.1 GET /api/works 作品列表

**说明**：分页查询作品，支持多条件筛选与排序，供列表页、优秀作品瀑布流、热度排行复用。**权限**：登录。**返回**：Result\<PageBean\<Work\>\>。

|字段|类型|必填|默认值|含义|
|---|---|---|---|---|
|pageNum|int|否|1|页码，见 1\.8|
|pageSize|int|否|10|每页条数，上限 100|
|taskId|int|否|—|按作业任务筛选，不传查全部|
|categoryId|int|否|—|按分类筛选，含子分类|
|tagIds|string|否|—|标签 ID 逗号分隔，如 1,2；语义为「同时包含这些标签」|
|status|string|否|passed,excellent|pending / passed / excellent / offline，可逗号分隔传多个；不传默认只查 passed 与 excellent|
|keyword|string|否|—|标题 / 描述模糊搜索|
|minScore|double|否|—|最低平均分筛选，含边界|
|maxScore|double|否|—|最高平均分筛选，含边界|
|sortBy|string|否|createTime|createTime / viewCount / likeCount / avgScore|
|sortOrder|string|否|desc|asc / desc；热度排行显式传 desc|

```text
GET /api/works?pageNum=1&pageSize=10&categoryId=2&tagIds=1,2&status=excellent&sortBy=viewCount&sortOrder=desc
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "total": 100,
    "list": [
      { "id": 12, "taskId": 1, "taskTitle": "Vue 期末大作业", "title": "校园二手交易平台", "description": "基于 Vue + Spring Boot", "coverFileId": "f_3d81b0c4", "fileId": "f_7c9e2a1b", "status": "passed", "studentId": 1, "studentName": "张三", "categoryId": 2, "tags": [{ "id": 1, "name": "Vue" }], "avgScore": 4.5, "viewCount": 300, "likeCount": 26, "liked": false, "createTime": "2026-12-09 10:30:00" }
    ]
  }
}
```

#### 3\.3\.2 GET /api/works/\{id\} 作品详情

**说明**：按作品 ID 查询详情，含当前用户点赞态 liked。前端进入详情页后调用 POST /api/works/\{id\}/view 上报一次浏览量。**权限**：登录。**返回**：Result\<Work\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|作品 ID，如 /api/works/12|

```text
GET /api/works/12
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "id": 12, "taskId": 1, "taskTitle": "Vue 期末大作业", "title": "校园二手交易平台",
    "description": "基于 Vue + Spring Boot", "coverFileId": "f_3d81b0c4", "fileId": "f_7c9e2a1b",
    "status": "passed", "studentId": 1, "studentName": "张三", "categoryId": 2,
    "tags": [{ "id": 1, "name": "Vue" }], "avgScore": 4.5, "viewCount": 300,
    "likeCount": 26, "liked": true, "createTime": "2026-12-09 10:30:00"
  }
}
```

#### 3\.3\.3 POST /api/works 提交作品

**说明**：两步提交的第二步。后端按 student\_id \+ task\_id 唯一索引防重复提交，并按 1\.9 校验任务未截止。**权限**：student。**返回**：Result\<Long\>，data 为新作品 ID，初始状态 pending。

|字段|类型|必填|含义|
|---|---|---|---|
|taskId|int|是<br>|任务 ID，来自 GET /api/tasks，决定归属与重复提交校验|
|title|string|是|作品标题|
|description|string|否|作品简介|
|categoryId|int|是|分类 ID，来自分类接口|
|tagIds|int\[\]|否|标签 ID 数组，来自标签接口|
|fileId|string|是|作品 zip 的文件标识，来自上传接口 data\.fileId|
|coverFileId|string|否|封面图文件标识，来自 type=image 的上传；不传用默认占位图|

```json
{
  "taskId": 1,
  "title": "校园二手交易平台",
  "description": "基于 Vue + Spring Boot",
  "categoryId": 2,
  "tagIds": [1, 2],
  "fileId": "f_7c9e2a1b",
  "coverFileId": "f_3d81b0c4"
}
```

```json
{ "code": 1, "msg": "success", "data": 12 }
{ "code": 0, "msg": "该任务已提交过作品", "data": null }
{ "code": 0, "msg": "任务已截止，不可提交", "data": null }
```

#### 3\.3\.4 PUT /api/works/\{id\} 编辑元数据

**说明**：学生修改本人作品的文字信息，或重新上传后更换文件标识。仅当请求体含 fileId / coverFileId 时按 1\.9 校验截止时间；只改文字不受限。taskId 传入将被忽略。**权限**：本人。**返回**：Result\<null\>。

|字段|类型|必填|含义|
|---|---|---|---|
|id（路径）|long|是|作品 ID|
|title|string|否|作品标题|
|description|string|否|作品简介 / 详情正文|
|categoryId|int|否|分类 ID|
|tagIds|int\[\]|否|标签 ID 数组，传空数组表示清空标签|
|fileId|string|否|重新上传 zip 后的新文件标识|
|coverFileId|string|否|重新上传封面后的新文件标识|
|taskId|int|否|不可修改，传入将被后端忽略，避免绕过重复提交校验|

```json
{ "title": "校园二手交易平台（修订版）", "tagIds": [1, 2, 3] }
```

```json
{ "code": 1, "msg": "success", "data": null }
```

非本人作品返回 403；换文件时任务已截止返回 `{ "code": 0, "msg": "任务已截止，不可更换文件", "data": null }`。

#### 3\.3\.5 PUT /api/works/\{id\}/status 状态流转

**说明**：admin 审核与展示管理，目标状态唯一表达动作，转换规则见 1\.6。非法转换返回 code=0。**权限**：admin。**返回**：Result\<null\>。

|字段|类型|必填|含义|
|---|---|---|---|
|id（路径）|long|是|作品 ID|
|status|string|是|目标状态：pending / passed / excellent / offline|

```json
{ "status": "excellent" }
{ "status": "passed" }
```

```json
{ "code": 1, "msg": "success", "data": null }
{ "code": 0, "msg": "非法状态转换：offline 不可直接变为 excellent", "data": null }
```

#### 3\.3\.6 DELETE /api/works/\{id\} 删除作品

**说明**：按 ID 删除作品，级联行为见 1\.7（评论、评分、点赞记录一并删除，文件保留）。**权限**：admin。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|作品 ID|

```text
DELETE /api/works/12
```

```json
{ "code": 1, "msg": "success", "data": null }
```

#### 3\.3\.7 POST /api/works/\{id\}/view 浏览量上报

**说明**：详情页加载时上报一次浏览，后端累加 viewCount，作为看板 hotRanking 的数据源。按「用户 \+ 作品 \+ 时间窗」去重，前端不做 localStorage 防重。**权限**：登录。**返回**：Result\<Integer\>，data 为累加后的浏览量。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|作品 ID|
|请求体|无|—|—|无请求体|

```text
POST /api/works/12/view
```

```json
{ "code": 1, "msg": "success", "data": 301 }
```

#### 3\.3\.8 POST /api/works/\{id\}/like 点赞

**说明**：点赞，后端按「用户 \+ 作品」唯一索引防重。按钮态以 Work\.liked 为准（见 4\.3），localStorage 仅用于即时反馈。**权限**：登录。**返回**：Result\<Integer\>，data 为累加后的点赞数。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|作品 ID|
|请求体|无|—|—|无请求体|

```text
POST /api/works/12/like
```

```json
{ "code": 1, "msg": "success", "data": 27 }
{ "code": 0, "msg": "已点赞，请勿重复操作", "data": null }
```

#### 3\.3\.9 DELETE /api/works/\{id\}/like 取消点赞

**说明**：取消当前用户对该作品的点赞。**权限**：登录。**返回**：Result\<Integer\>，data 为减少后的点赞数。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|作品 ID|

```text
DELETE /api/works/12/like
```

```json
{ "code": 1, "msg": "success", "data": 26 }
{ "code": 0, "msg": "尚未点赞，无法取消", "data": null }
```

### 3\.4 文件模块

一次上传一个文件，用 type 区分作品压缩包与封面图，返回文件标识而非磁盘路径。文件标识被作品引用后不可删除（见 1\.7、3\.4\.4）。

#### 3\.4\.1 POST /api/files/upload 上传

**说明**：Content\-Type 为 multipart/form\-data，一次上传一个文件。按 1\.9 校验任务未截止。**权限**：student。**返回**：Result\<FileUploadResult\>，字段见 4\.4。

|字段|类型|必填|含义|
|---|---|---|---|
|file|File|是|待上传文件，二进制|
|type|string|是|zip 作品压缩包 / image 封面图，后端据此走不同校验与目录|
|taskId|int|是|任务 ID，用于按任务分目录与同一学生同一任务重复上传覆盖旧文件|

```text
POST /api/files/upload
Content-Type: multipart/form-data; boundary=...

--boundary
Content-Disposition: form-data; name="file"; filename="vue-final-work.zip"
Content-Type: application/zip
<二进制文件内容>
--boundary
Content-Disposition: form-data; name="type"
zip
--boundary
Content-Disposition: form-data; name="taskId"
1
--boundary--
```

```json
{
  "code": 1,
  "msg": "success",
  "data": { "fileId": "f_7c9e2a1b", "fileName": "vue-final-work.zip", "size": 20485760, "type": "zip", "taskId": 1 }
}
```

校验规则：

- type=zip：大小 ≤ 50MB，前端 axios 拦截 \+ 后端 MultipartFile 双重校验；后端用 java\.util\.zip 校验合法性，非 zip 或损坏文件拒绝。

- type=image：大小 ≤ 5MB，仅接受 jpg / png / webp，校验文件头而非仅看扩展名。

- 同一 student\_id \+ task\_id \+ type 重复上传覆盖旧文件，避免产生孤儿文件；旧 fileId 随即失效。

- 超限返回 HTTP 413；类型 / 内容非法、任务已截止返回 code=0 并以 msg 说明。

- 后端 UUID 重命名、按 taskId 分目录，目录配置在 application\.yml，不入 git；磁盘路径只存后端文件表，不下发前端。

前端注意：用 onUploadProgress 显示进度条；不要手动设置全局 Content\-Type，让浏览器自动识别 multipart 边界。

#### 3\.4\.2 GET /api/files/download 下载

**说明**：直接返回文件流，不套 Result，Content\-Type 按文件类型返回。前端用 `responseType: 'blob'` 接收。**权限**：登录。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|查询|fileId|string|是|上传接口返回的 data\.fileId，或作品对象的 fileId / coverFileId|

```text
GET /api/files/download?fileId=f_7c9e2a1b
Authorization: Bearer <token>
```

```text
HTTP/1.1 200 OK
Content-Type: application/zip
Content-Disposition: attachment; filename="vue-final-work.zip"
Content-Length: 20485760

<二进制文件流>
```

错误：文件不存在或无权访问返回 HTTP 404；后端须校验 fileId 对应文件归属，禁止路径拼接读取任意文件。封面图下载同样走本接口，Content\-Type 为 image/\*。

#### 3\.4\.3 GET /api/files/preview 预览入口

**说明**：返回作品 zip 解压后的静态资源访问地址，供详情页用 iframe 安全预览。**权限**：登录。**返回**：Result\<PreviewInfo\>，字段见 4\.10。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|查询|fileId|string|是|作品 zip 的文件标识，来自 Work\.fileId|

```text
GET /api/files/preview?fileId=f_7c9e2a1b
```

```json
{
  "code": 1,
  "msg": "success",
  "data": { "entryUrl": "/preview/f_7c9e2a1b/index.html", "sandbox": true, "expiresIn": 3600 }
}
```

安全约定：解压在隔离目录、限制条目数量与总大小防 zip 炸弹；预览资源走独立路径并加 CSP；iframe 必须设置 `sandbox="allow-scripts"`（不开放 allow\-same\-origin）；entryUrl 过期需重新调用本接口。托管方式（Nginx 静态目录 / 后端临时签名 URL）属部署配置，见第 5 节。

#### 3\.4\.4 DELETE /api/files/\{fileId\} 删除文件

**说明**：admin 清理无引用文件。被作品引用（作为 fileId 或 coverFileId）时按 1\.7 拒绝删除。学生重复上传产生的旧文件由后端定时任务扫描清理，无需前端调用本接口。**权限**：admin。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|fileId|string|是|文件标识，如 /api/files/f\_7c9e2a1b|

```text
DELETE /api/files/f_7c9e2a1b
```

```json
{ "code": 1, "msg": "success", "data": null }
{ "code": 0, "msg": "文件已被作品引用，不可删除", "data": null }
```

### 3\.5 评论模块

评论挂在作品下，对象字段见 4\.6。本期不提供评论编辑接口，删除限 admin。

#### 3\.5\.1 GET /api/comments 评论列表

**说明**：按作品分页查评论，按 createTime 排序。**权限**：登录。**返回**：Result\<PageBean\<Comment\>\>。

|字段|类型|必填|默认值|含义|
|---|---|---|---|---|
|workId|long|是|—|作品 ID，只查该作品的评论|
|pageNum|int|否|1|页码，见 1\.8|
|pageSize|int|否|10|每页条数，上限 100|
|sortOrder|string|否|desc|按 createTime 排序，asc / desc|

```text
GET /api/comments?workId=12&pageNum=1&pageSize=10&sortOrder=desc
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "total": 2,
    "list": [
      { "id": 5, "workId": 12, "userId": 3, "username": "20230002", "content": "做得不错！", "createTime": "2026-12-09 11:20:00" },
      { "id": 6, "workId": 12, "userId": 1, "username": "20230001", "content": "谢谢老师", "createTime": "2026-12-09 11:25:00" }
    ]
  }
}
```

#### 3\.5\.2 POST /api/comments 发表评论

**说明**：对作品发表评论，内容非空且长度 ≤ 500 字。**权限**：登录。**返回**：Result\<Long\>，data 为新评论 ID。

|字段|类型|必填|含义|
|---|---|---|---|
|workId|long|是|被评论作品 ID|
|content|string|是|评论正文，1\~500 字|

```json
{ "workId": 12, "content": "界面很清爽，交互也顺手" }
```

```json
{ "code": 1, "msg": "success", "data": 7 }
{ "code": 0, "msg": "评论内容不能为空或超过 500 字", "data": null }
```

#### 3\.5\.3 DELETE /api/comments/\{id\} 删除评论

**说明**：删除单条评论，不影响作品与评分。**权限**：admin。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|评论 ID|

```text
DELETE /api/comments/5
```

```json
{ "code": 1, "msg": "success", "data": null }
```

### 3\.6 分类与标签模块

分类为多级树、标签为平铺列表，对象字段见 4\.7、4\.8。查询接口供下拉框与筛选器使用；增删改仅 admin，被作品引用时按 1\.7 拒绝删除，从根上消除「只有读接口却有删除约定」的悬空引用。

#### 3\.6\.1 GET /api/categories 分类树

**说明**：返回完整多级分类树，填充提交表单下拉框与列表筛选器。**权限**：登录。**返回**：Result\<Category\[\]\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|查询 / 请求体|无|—|—|无参数，返回全量树|

```text
GET /api/categories
```

```json
{
  "code": 1,
  "msg": "success",
  "data": [
    { "id": 1, "name": "前端", "parentId": 0, "sort": 1, "children": [
      { "id": 2, "name": "Vue", "parentId": 1, "sort": 1, "children": [] }
    ]}
  ]
}
```

#### 3\.6\.2 POST /api/categories 新建分类

**说明**：admin 新建分类，同级名称不可重复。parentId 为 0 表示顶级分类。**权限**：admin。**返回**：Result\<Long\>，data 为新分类 ID。

|字段|类型|必填|含义|
|---|---|---|---|
|name|string|是|分类名称，同级唯一|
|parentId|long|否|父分类 ID，默认 0 表示顶级|
|sort|int|否|同级展示顺序，默认 0，升序排列|

```json
{ "name": "React", "parentId": 1, "sort": 2 }
```

```json
{ "code": 1, "msg": "success", "data": 9 }
{ "code": 0, "msg": "同级已存在同名分类", "data": null }
```

#### 3\.6\.3 PUT /api/categories/\{id\} 编辑分类

**说明**：修改分类名称、父级或排序，只传要改的字段；不可将父级设为自身或自己的子分类。**权限**：admin。**返回**：Result\<null\>。

|字段|类型|必填|含义|
|---|---|---|---|
|id（路径）|long|是|分类 ID|
|name|string|否|新名称，同级唯一|
|parentId|long|否|新父级 ID|
|sort|int|否|新展示顺序|

```json
{ "name": "Vue 3", "sort": 1 }
```

```json
{ "code": 1, "msg": "success", "data": null }
```

#### 3\.6\.4 DELETE /api/categories/\{id\} 删除分类

**说明**：被作品引用或存在子分类时按 1\.7 拒绝删除。**权限**：admin。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|long|是|分类 ID|

```text
DELETE /api/categories/2
```

```json
{ "code": 1, "msg": "success", "data": null }
{ "code": 0, "msg": "该分类已被作品引用或存在子分类，不可删除", "data": null }
```

#### 3\.6\.5 GET /api/tags 标签列表

**说明**：返回全部标签，供提交表单多选与列表筛选器使用，同时作为看板词云的数据来源。**权限**：登录。**返回**：Result\<Tag\[\]\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|查询 / 请求体|无|—|—|无参数，返回全量列表|

```text
GET /api/tags
```

```json
{
  "code": 1,
  "msg": "success",
  "data": [
    { "id": 1, "name": "Vue" },
    { "id": 2, "name": "Element Plus" },
    { "id": 3, "name": "响应式" }
  ]
}
```

#### 3\.6\.6 POST /api/tags 新建标签

**说明**：admin 新建标签，名称全局唯一（不区分大小写）。**权限**：admin。**返回**：Result\<Integer\>，data 为新标签 ID。

|字段|类型|必填|含义|
|---|---|---|---|
|name|string|是|标签名称，全局唯一，1\~20 字|

```json
{ "name": "TypeScript" }
```

```json
{ "code": 1, "msg": "success", "data": 10 }
{ "code": 0, "msg": "标签名称已存在", "data": null }
```

#### 3\.6\.7 PUT /api/tags/\{id\} 标签重命名

**说明**：admin 修改标签名称，新名称同样需全局唯一；改名后看板词云与作品上的标签名同步更新（作品只存标签 ID）。**权限**：admin。**返回**：Result\<null\>。

|字段|类型|必填|含义|
|---|---|---|---|
|id（路径）|int|是|标签 ID|
|name|string|是|新名称，全局唯一，1\~20 字|

```json
{ "name": "Vue 3" }
```

```json
{ "code": 1, "msg": "success", "data": null }
```

#### 3\.6\.8 DELETE /api/tags/\{id\} 删除标签

**说明**：被作品引用时按 1\.7 拒绝删除；删除前需先移除相关作品的标签关联。**权限**：admin。**返回**：Result\<null\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|id|int|是|标签 ID|

```text
DELETE /api/tags/3
```

```json
{ "code": 1, "msg": "success", "data": null }
{ "code": 0, "msg": "该标签已被作品引用，不可删除", "data": null }
```

### 3\.7 评分模块

四维评分（界面美观度、代码质量、功能完整度、创新性）各 1\~5 星。评分仅限 admin，同一 admin 对同一作品只能评分一次；打错可用改分接口修正。评分明细对象见 4\.5，查询返回结构见 4\.12。

#### 3\.7\.1 POST /api/scores 提交评分

**说明**：提交四维评分，后端计算并更新作品 avgScore。同一 admin \+ workId 只能评分一次，重复提交返回 code=0；需改分走 3\.7\.2。**权限**：admin。**返回**：Result\<Double\>，data 为该作品更新后的平均分。

|字段|类型|必填|含义|
|---|---|---|---|
|workId|long|是|被评分作品 ID|
|uiUx|int|是|界面美观度，1\~5|
|codeQuality|int|是|代码质量，1\~5|
|completeness|int|是|功能完整度，1\~5|
|innovation|int|是|创新性，1\~5|

```json
{ "workId": 12, "uiUx": 5, "codeQuality": 4, "completeness": 5, "innovation": 4 }
```

```json
{ "code": 1, "msg": "success", "data": 4.5 }
{ "code": 0, "msg": "评分须为 1~5 的整数", "data": null }
{ "code": 0, "msg": "您已评过该作品，请使用改分接口", "data": null }
```

#### 3\.7\.2 PUT /api/scores/\{workId\} 修改评分

**说明**：admin 修改**本人**已提交的四维评分，四个分值全部必填（整体覆盖，不做局部更新）。未评分过或改他人评分分别返回 code=0 / 403。**权限**：admin 本人。**返回**：Result\<Double\>，data 为更新后的平均分。

|字段|类型|必填|含义|
|---|---|---|---|
|workId（路径）|long|是|作品 ID，如 /api/scores/12|
|uiUx / codeQuality / completeness / innovation|int|是|四维新分值，各 1\~5，含义同 3\.7\.1|

```json
PUT /api/scores/12
{ "uiUx": 4, "codeQuality": 5, "completeness": 5, "innovation": 4 }
```

```json
{ "code": 1, "msg": "success", "data": 4.5 }
{ "code": 0, "msg": "尚未对该作品评分，无法改分", "data": null }
```

#### 3\.7\.3 GET /api/scores/\{workId\} 查询评分

**说明**：查询某作品的评分明细与平均分，用于详情页展示。**权限**：登录。**返回**：Result\<ScoreSummary\>，字段见 4\.12。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|路径|workId|long|是|作品 ID|

```text
GET /api/scores/12
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "workId": 12,
    "avgScore": 4.5,
    "scoreCount": 1,
    "records": [
      { "id": 8, "workId": 12, "raterId": 3, "raterName": "李老师", "uiUx": 5, "codeQuality": 4, "completeness": 5, "innovation": 4, "avgScore": 4.5, "createTime": "2026-12-09 14:20:00" }
    ]
  }
}
```

未评分时返回 `{ "code": 1, "msg": "success", "data": { "workId": 12, "avgScore": 0, "scoreCount": 0, "records": [] } }`，不是 404。

### 3\.8 看板统计模块

看板只做聚合查询，所有数据源均有对应上报接口：浏览量来自 3\.3\.7、点赞来自 3\.3\.8、词频来自标签关联表，不存在无来源字段。Dashboard 对象字段见 4\.9。

#### 3\.8\.1 GET /api/dashboard/statistics 看板统计

**说明**：返回看板聚合数据，供 Echarts 画图。**权限**：登录。**返回**：Result\<Dashboard\>。

|参数位置|名称|类型|必填|含义|
|---|---|---|---|---|
|查询 / 请求体|无|—|—|无参数，返回全量聚合数据|

```text
GET /api/dashboard/statistics
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "workTotal": 120,
    "pendingCount": 15,
    "passedCount": 90,
    "excellentCount": 12,
    "monthlyTrend": [{ "month": "2026-01", "count": 20 }],
    "categoryDistribution": [{ "name": "前端", "value": 60 }],
    "hotRanking": [{ "workId": 12, "title": "校园二手交易平台", "viewCount": 300, "likeCount": 26 }],
    "tagCloud": [{ "name": "Vue", "value": 45 }]
  }
}
```

图表对应：monthlyTrend 折线图、categoryDistribution 饼图、hotRanking 柱状 / 排行榜、tagCloud 词云，四个统计卡片取 workTotal / pendingCount / passedCount / excellentCount。

### 3\.9 服务器资源模块

前端只调本模块接口，由后端代理访问老师服务器，避免跨域与凭证暴露。资源对象字段见 4\.11；老师服务器地址与鉴权方式属部署配置（第 5 节），不影响本接口结构与其余 36 个接口联通。

#### 3\.9\.1 GET /api/resources 服务器资源列表

**说明**：分页返回老师服务器上的可用资源，前端用于展示与下载跳转。后端负责拉取 / 代理、缓存与鉴权，前端不接触服务器地址与凭证。**权限**：登录。**返回**：Result\<PageBean\<ResourceItem\>\>。

|字段|类型|必填|默认值|含义|
|---|---|---|---|---|
|pageNum|int|否|1|页码，见 1\.8|
|pageSize|int|否|10|每页条数，上限 100|
|type|string|否<br>|—|按资源类型筛选：document / image / video / archive / other|
|keyword|string|否|—|资源名称模糊搜索|

```text
GET /api/resources?pageNum=1&pageSize=10&type=document
```

```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "total": 8,
    "list": [
      { "id": "r_001", "name": "课程要求.pdf", "type": "document", "url": "/api/resources/file/r_001", "size": 1048576, "description": "期末作业评分标准", "updatedAt": "2026-12-01 09:00:00" }
    ]
  }
}
```

后端未配置老师服务器时返回空列表 `{ "code": 1, "msg": "success", "data": { "total": 0, "list": [] } }`，前端显示「暂无资源」，不报错、不阻塞其余页面。

## 4 数据类型附录

各接口共用的数据结构集中定义于此，接口详情只引用本节。所有对象字段均给出类型与含义，前后端按此对齐 VO 与 TS interface，一个对象一处定义，不重复。

### 4\.1 LoginUser 登录用户对象

```json
{ "token": "eyJhbGci...", "userId": 1, "username": "20230001", "realName": "张三", "role": "student" }
```

|字段|类型|含义|
|---|---|---|
|token|string|鉴权令牌，仅登录接口返回，存 localStorage；/api/auth/me 不返回此字段|
|userId|long|用户主键 ID，用于权限判断与关联查询|
|username|string|登录账号，学号 / 工号|
|realName|string|真实姓名，界面展示|
|role|string|student / admin，决定菜单、按钮与后端角色校验|

### 4\.2 Task 任务对象

```json
{
  "id": 1, "title": "Vue 期末大作业", "description": "提交可运行的 Vue 项目压缩包",
  "deadline": "2026-12-31 23:59:59", "creatorId": 3, "creatorName": "李老师",
  "categoryId": 2, "status": "open", "workCount": 42, "createTime": "2026-12-01 09:00:00"
}
```

|字段|类型|含义|
|---|---|---|
|id|long|任务主键 ID，即提交作品与上传文件时的 taskId|
|title|string|任务标题，列表与提交页展示|
|description|string|作业要求说明，无内容时为空串|
|deadline|string|截止时间，yyyy\-MM\-dd HH:mm:ss；前端据此禁用逾期提交，后端按 1\.9 二次校验|
|creatorId|long|布置任务的老师用户 ID|
|creatorName|string|布置人姓名，界面展示|
|categoryId|int|默认分类 ID，提交表单可预选；为空表示不限制分类|
|status|string|open 进行中 / closed 已截止。默认由后端按 deadline 自动计算；admin 通过 3\.2\.3 / 3\.2\.4 显式设置时以手动值为准，可提前截止|
|workCount|int|该任务下已提交作品数，供老师查看进度|
|createTime|string|任务创建时间，yyyy\-MM\-dd HH:mm:ss|

### 4\.3 Work 作品对象

```json
{
  "id": 12, "taskId": 1, "taskTitle": "Vue 期末大作业", "title": "校园二手交易平台",
  "description": "基于 Vue + Spring Boot", "coverFileId": "f_3d81b0c4", "fileId": "f_7c9e2a1b",
  "status": "passed", "studentId": 1, "studentName": "张三", "categoryId": 2,
  "tags": [{ "id": 1, "name": "Vue" }], "avgScore": 4.5, "viewCount": 300,
  "likeCount": 26, "liked": true, "createTime": "2026-12-09 10:30:00"
}
```

|字段|类型|含义|
|---|---|---|
|id|long|作品主键 ID，详情 / 编辑 / 删除 / 点赞 / 浏览量上报时作路径参数|
|taskId|int|所属任务 ID，来自 Task\.id，用于按任务筛选与重复提交校验|
|taskTitle|string|所属任务标题，详情页展示冗余字段，避免前端再查一次任务接口|
|title|string|作品标题|
|description|string|作品简介 / 详情正文|
|coverFileId|string|封面图文件标识，列表缩略图与优秀作品瀑布流使用；为 null 时前端显示默认占位图|
|fileId|string|作品 zip 文件标识，下载 / 预览时作参数；不暴露磁盘路径|
|status|string|pending / passed / excellent / offline，转换规则见 1\.6|
|studentId|long|提交学生用户 ID，用于判断是否本人作品|
|studentName|string|提交学生真实姓名，列表显示「作者」|
|categoryId|int|所属分类 ID，来自 4\.7 Category\.id|
|tags|Tag\[\]|标签对象数组，元素见 4\.8；无标签时为空数组|
|avgScore|double|四维评分均值，未评分时为 0，来自评分模块|
|viewCount|int|浏览量，由 POST /api/works/\{id\}/view 累加，供热度排行使用|
|likeCount|int|点赞数，由点赞 / 取消点赞接口维护，后端按用户防重|
|liked|boolean|当前登录用户是否已点赞该作品。列表与详情均返回，前端据此还原点赞按钮态；未登录场景不存在（所有查询接口均要求登录）|
|createTime|string|提交时间，yyyy\-MM\-dd HH:mm:ss，列表默认按此倒序|

### 4\.4 FileUploadResult 上传结果对象

```json
{ "fileId": "f_7c9e2a1b", "fileName": "vue-final-work.zip", "size": 20485760, "type": "zip", "taskId": 1 }
```

|字段|类型|含义|
|---|---|---|
|fileId|string|文件标识，提交作品 / 下载 / 预览 / 删除文件时作参数|
|fileName|string|原始文件名，仅用于展示|
|size|long|文件字节数|
|type|string|zip / image，与上传时的 type 一致|
|taskId|int|所属任务 ID，与上传表单一致|

### 4\.5 ScoreRecord 评分明细对象

```json
{
  "id": 8, "workId": 12, "raterId": 3, "raterName": "李老师",
  "uiUx": 5, "codeQuality": 4, "completeness": 5, "innovation": 4,
  "avgScore": 4.5, "createTime": "2026-12-09 14:20:00"
}
```

|字段|类型|含义|
|---|---|---|
|id|long|评分记录主键 ID|
|workId|long|被评分作品 ID|
|raterId|long|评分人（admin）用户 ID，用于防重与改分的本人校验|
|raterName|string|评分人姓名，详情页展示|
|uiUx / codeQuality / completeness / innovation|int|四维分值，各 1\~5|
|avgScore|double|本条记录四维均值|
|createTime|string|评分时间，yyyy\-MM\-dd HH:mm:ss；改分后更新为最后一次修改时间|

### 4\.6 Comment 评论对象

```json
{ "id": 5, "workId": 12, "userId": 3, "username": "20230002", "content": "做得不错！", "createTime": "2026-12-09 11:20:00" }
```

|字段|类型|含义|
|---|---|---|
|id|long|评论主键，删除时作路径参数|
|workId|long|所属作品 ID|
|userId|long|评论者用户 ID|
|username|string|评论者账号 / 展示名|
|content|string|评论正文，1\~500 字|
|createTime|string|评论时间，yyyy\-MM\-dd HH:mm:ss|

### 4\.7 Category 分类对象

```json
{ "id": 2, "name": "Vue", "parentId": 1, "sort": 1, "children": [] }
```

|字段|类型|含义|
|---|---|---|
|id|long|分类 ID，提交作品的 categoryId 与筛选参数取此值|
|name|string|分类名称，同级唯一|
|parentId|long|父分类 ID，0 表示顶级|
|sort|int|同级展示顺序，升序排列，由 3\.6\.2 / 3\.6\.3 维护|
|children|Category\[\]|子分类数组，叶子节点为空数组；仅分类树接口返回|

### 4\.8 Tag 标签对象

```json
{ "id": 1, "name": "Vue" }
```

|字段|类型|含义|
|---|---|---|
|id|int|标签 ID，提交作品 tagIds 数组与筛选参数取此值|
|name|string|标签名称，全局唯一，同时作为看板词云的词语|

### 4\.9 Dashboard 看板对象

|字段|类型|含义|
|---|---|---|
|workTotal|int|作品总数，统计卡片|
|pendingCount|int|待审核作品数，统计卡片|
|passedCount|int|已通过作品数（含优秀），统计卡片|
|excellentCount|int|优秀作品数，统计卡片|
|monthlyTrend|object\[\]|月度提交趋势，元素含 month（yyyy\-MM）与 count（当月提交数），画折线图|
|categoryDistribution|object\[\]|分类分布，元素含 name（分类名）与 value（作品数），画饼图|
|hotRanking|object\[\]|热度排行，元素含 workId、title、viewCount（来自 3\.3\.7）、likeCount（来自 3\.3\.8），画柱状图 / 排行榜|
|tagCloud|object\[\]|标签词频，元素含 name（标签名）与 value（被引用次数），画词云；由后端聚合标签关联表，前端不自行统计|

### 4\.10 PreviewInfo 预览信息对象

```json
{ "entryUrl": "/preview/f_7c9e2a1b/index.html", "sandbox": true, "expiresIn": 3600 }
```

|字段|类型|含义|
|---|---|---|
|entryUrl|string|解压后的入口页地址，前端填入 iframe\.src|
|sandbox|boolean|为 true 时前端必须给 iframe 加 sandbox 属性，禁止脚本访问父页面|
|expiresIn|int|预览地址有效期（秒），过期需重新调用 3\.4\.3|

### 4\.11 ResourceItem 服务器资源对象

```json
{ "id": "r_001", "name": "课程要求.pdf", "type": "document", "url": "/api/resources/file/r_001", "size": 1048576, "description": "期末作业评分标准", "updatedAt": "2026-12-01 09:00:00" }
```

|字段|类型|含义|
|---|---|---|
|id|string|资源唯一标识，由后端生成，前端不接触老师服务器路径|
|name|string|资源展示名称|
|type|string|document / image / video / archive / other|
|url|string|经后端代理后的可访问地址，供展示或下载|
|size|long|文件字节数，未知时为 0|
|description|string|资源说明，无内容时为空串|
|updatedAt|string|更新时间，yyyy\-MM\-dd HH:mm:ss|

### 4\.12 ScoreSummary 评分汇总对象

```json
{ "workId": 12, "avgScore": 4.5, "scoreCount": 1, "records": [] }
```

|字段|类型|含义|
|---|---|---|
|workId|long|作品 ID，与路径参数一致|
|avgScore|double|该作品所有评分记录的平均分，未评分时为 0|
|scoreCount|int|评分记录条数，未评分时为 0|
|records|ScoreRecord\[\]|评分明细数组，元素见 4\.5；未评分时为空数组|

## 5 联调与部署约定

本节是前后端开工前的最终约定，全部条目已定稿，无待确认项。唯一外部信息是老师服务器的地址与凭证，属部署配置，不影响接口结构与其余 36 个接口联通。

### 5\.1 已定契约

|\#|约定|落地位置|
|---|---|---|
|1|Token 放请求头 Authorization: Bearer \<token\>，有效期 24h，401 清登录态跳登录页|1\.2、request\.ts 拦截器|
|2|账号由 db/init\.sql 预置，初始密码为账号后 6 位，无注册 / 导入 / 改密接口|1\.2、backend/src/main/resources/db/init\.sql|
|3|双层状态：HTTP 管传输鉴权，Result\.code 管业务，前端按固定顺序判断|1\.4|
|4|统一 Result / PageBean，文件下载除外不套 Result|1\.3、3\.4\.2|
|5|列表统一 pageNum / pageSize / sortOrder，作品列表另支持 sortBy|1\.8|
|6|权限 = 登录态 × 角色，GET 不校验角色，写操作按角色校验|1\.5、第 2 节清单|
|7|作品状态机 6 种转换，状态流转独立接口，仅 admin|1\.6、3\.3\.5|
|8|两步提交：上传拿 fileId / coverFileId → 提交元数据；截止时间校验覆盖上传 / 提交 / 换文件|1\.9、3\.3、3\.4\.1|
|9|点赞态以 Work\.liked 为准，防重以后端为准；浏览量 / 点赞数均有上报接口|3\.3\.7\~3\.3\.9、4\.3|
|10|评分仅 admin、每人每作品一次，改分限本人；分类 / 标签 / 文件均可管理，删除按级联约定|1\.5、1\.7、3\.6、3\.7|
|11|37 个接口全部为正式接口，无优先级区分、无预留占位；共用对象集中定义在第 4 节|第 2、4 节|
|12|后续变更遵循只增不改、先改文档再写代码，前后端同步更新 VO 与 TS interface|设计原则|

### 5\.2 相对 v2\.0 的变更（需前后端同步）

|变更|影响|处理|
|---|---|---|
|新增 8 个接口：分类 3、标签 3、评分改分 1、文件删除 1|后端 Controller / 表结构、前端 src/api 文件|按第 2、3 节实现，均为新增，不影响已有接口|
|Work 新增 liked 字段|后端 VO、前端 Work interface|新增字段，向后兼容；列表与详情均返回|
|Category 新增 sort 字段|后端表加列、前端类型|新增字段，向后兼容，默认 0|
|作品列表 status 不传时默认只查 passed / excellent|前端列表默认行为；admin 查待审需显式传 status=pending|行为变更，前端按 3\.3\.1 传参|
|账号来源、token 有效期明确|联调造数据方式|先执行 init\.sql，再登录|

### 5\.3 老师服务器对接（唯一外部配置）

3\.9 资源接口的结构、参数、返回对象已完整定义，前端可独立开发并按空数据兜底。仅以下取值需在部署时由老师提供，填入后端 `application-remote.yml` 与 `deploy/env.example`（真实值不入库）：服务器地址、鉴权方式（token / 账号密码）、资源目录或 API 路径、同步周期。两种对接方式二选一：老师服务器提供运行中 API 时由后端 remote 包代理；只提供静态文件时由 `deploy/scripts/sync-resources.sh` 定时拉取后入库。对接方式详见飞书「5\.3 老师服务器对接」，仓库不维护文档副本。

### 5\.4 联调自检清单

|\#|检查项|判定|
|---|---|---|
|1|init\.sql 已执行，学生 / admin 账号可登录|POST /api/login 返回 code=1 与 token|
|2|token 注入与 401 处理|刷新后 GET /api/auth/me 成功；错误 token 返回 401|
|3|Result 解包与错误提示|code=1 拿到 data；code=0 弹出 msg|
|4|任务链路|布置任务 → 学生查列表拿到 taskId|
|5|分类标签链路|新建分类 / 标签 → 下拉框可见 → 提交作品时带回 ID|
|6|两步提交|上传返回 fileId → 提交作品成功，重复提交被拒|
|7|文件下载 / 预览|blob 能下载；iframe 加载 entryUrl 且带 sandbox|
|8|列表筛选与分页排序|total / list 正确，sortBy \+ sortOrder 生效|
|9|点赞态还原|点赞后刷新详情页，按钮依据 Work\.liked 显示已赞|
|10|状态流转与权限|admin 可评优；student 越权返回 403；非法转换返回 code=0|
|11|评分与改分|提交 → 查询明细 → 改本人分成功，改他人分 403|
|12|看板与资源|各图表有数据；资源未配置时返回空列表不报错|

### 5\.5 建议联调顺序

```text
init.sql 造账号 → login → auth/me → GET /api/tasks
→ POST /api/tasks（admin）→ GET /api/categories + POST /api/tags
→ POST /api/files/upload → POST /api/works
→ GET /api/works → GET /api/works/{id} → /view → /like → 评论
→ PUT /api/works/{id}/status（admin）→ POST /api/scores → PUT /api/scores/{workId}
→ GET /api/dashboard/statistics → GET /api/resources
→ 删除类与级联校验（3.2.5 / 3.3.6 / 3.4.4 / 3.6.4 / 3.6.8）
```

按此顺序跑完 12 项自检，即表示 37 个接口全部联通。

# 三\.Git 协作规范

本章是前后端共用仓库的协作约定，**飞书为唯一权威源**；仓库根目录 `README.md` 只放入口链接，不再维护本地文档副本。仓库：`Shyanthen-Sight/vue-works-hub`（Private，GitHub Pro）。

## 1 共同规范

本章条款前后端共同遵守；各角色专属的操作与自检见「2 前端规范」「3 后端规范」。

### 1\.1 分支模型：GitHub Flow

- 只有一条长期分支 `main`，永远保持可运行。

- 所有改动在短期分支上完成，通过 PR 合并后删除源分支。

- 不要创建长期 `dev` / `develop` / `release` 分支：本项目 2 人协作、没有版本发布节奏，多一层只会多一次合并与冲突。

- 前后端能同时开发的根本原因是**目录隔离**（`frontend/` 与 `backend/`），不是分支隔离。

### 1\.2 分支命名规则

统一格式 `<角色>/<类型>/<``功能``简述>`，短而有描述性；斜杠在 GitHub 上显示为分组，便于一眼分辨谁在改什么。

|前缀|归属|示例|
|---|---|---|
|frontend/feat/\*|前端|frontend/feat/login|
|frontend/fix/\*|前端|frontend/fix/401\-redirect|
|backend/feat/\*|后端|backend/feat/task\-crud|
|backend/fix/\*|后端|backend/fix/deadline\-check|
|docs/\*|共同|docs/readme|

### 1\.3 目录所有权与冲突边界

- 前端只改 `frontend/`，后端只改 `backend/`。

- 共享文件：`README.md`、`.gitignore`、`deploy/`。改动前两人确认，单独开一个 PR，不要夹在功能分支里。

- 接口契约唯一权威源是飞书「接口文档」章节，仓库不保存文档副本。改契约顺序固定：先改飞书 → 再同步 `frontend/src/types/index.ts` 与 `frontend/src/api/`。

- 后合并的人在 PR 页面点 Update branch 即可；目录不重叠，基本自动通过。

### 1\.4 提交信息

采用 Conventional Commits：`feat(auth): ...`、`fix(upload): ...`、`docs(api): ...`、`chore(deps): ...`。一个提交只做一件事，方便回滚。

### 1\.5 PR 要求

- 标题写清改了什么，正文按 `.github/pull_request_template.md` 填写。

- 只改自己负责的目录；共享文件变动要在正文里说明。

- 至少 1 个非作者的 approve 后合并，合并后删除源分支。

- 提交前必须跑通各自的自检项，见 2\.3 与 3\.3。



## 2 前端规范

### 2\.1 分支前缀与目录范围

只使用 `frontend/feat/*` 与 `frontend/fix/*` 两个前缀，改动范围限定在 `frontend/`；涉及共享文件按 1\.3 处理。

|前缀|示例|
|---|---|
|frontend/feat/\*（新功能）|frontend/feat/login|
|frontend/fix/\*（修复）|frontend/fix/401\-redirect|

### 2\.2 日常流程（可直接复制）

```bash
git switch main
git pull origin main
git switch -c frontend/feat/xxx
git add .
git commit -m "feat(auth): 登录页与 token 拦截"
git push -u origin frontend/feat/xxx
```

在 GitHub 开 PR：base 选 `main`，compare 选功能分支 → 后端同学 approve → Merge → 删除源分支。

```bash
git switch main
git pull origin main
git branch -d frontend/feat/xxx
```

```bash
git fetch origin
git rebase origin/main
```

### 2\.3 提交前自检

- 跑 `npm run build`（vue\-tsc 类型检查 \+ 生产构建）通过后再提交。

- 契约变更按 1\.3 顺序同步 `src/types/index.ts`、`src/api/`，不要口头约定。

- `.env.development` / `.env.production` 不入库，只提交 `.env.example`；联调时把 `VITE_USE_MOCK` 置为 false。

- 后端未启动时用 Mock 自测；联调只改 `vite.config.ts` 的 proxy target，业务代码不动。

- 重点验证：401 清登录态、multipart 上传、blob 下载、错误码映射。

## 3 后端规范

### 3\.1 分支前缀与目录范围

只使用 `backend/feat/*` 与 `backend/fix/*` 两个前缀，改动范围限定在 `backend/`（`deploy/` 属共享目录，按 1\.3 处理）。

|前缀|示例|
|---|---|
|backend/feat/\*（新功能）|backend/feat/task\-crud|
|backend/fix/\*（修复）|backend/fix/deadline\-check|

### 3\.2 日常流程（可直接复制）

```bash
git switch main
git pull origin main
git switch -c backend/feat/xxx
git add .
git commit -m "feat(task): 任务 CRUD 与截止时间校验"
git push -u origin backend/feat/xxx
```

在 GitHub 开 PR：base 选 `main`，compare 选功能分支 → 前端同学 approve → Merge → 删除源分支。

```bash
git switch main
git pull origin main
git branch -d backend/feat/xxx
```

```bash
git fetch origin
git rebase origin/main
```

### 3\.3 提交前自检

- 跑通对应测试或构建（如 `mvn test` / `mvn package`）后再提交。

- 接口路径、字段、状态码与飞书「接口文档」逐条对齐；统一 `Result<T>` / `PageBean<T>` 包装，HTTP status 与 `Result.code` 双轨判定。

- 初始账号由 `db/init.sql` 预置并用 BCrypt 存储，token 有效期 24 小时；不要把账号密码硬编码进代码。

- 重点实现并自测：任务截止时间校验、作品状态机、删除与级联、老师服务器资源未配置时返回空列表。

- 联调前启动本地服务（默认 `http://localhost:8080`），确认前端 `/api` 代理可达。

- 契约有歧义先改飞书文档，再通知前端，不要口头约定。

> （注：部分内容由豆包工作 AI 生成）
