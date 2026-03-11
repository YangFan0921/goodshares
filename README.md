# goodshares 项目说明

## 1. 项目简介
`goodshares` 是一个前后端分离的校园问答与内容分享项目，覆盖用户注册登录、提问答疑、文章发布、收藏关注、私信消息、通知提醒以及后台管理等完整业务流程。

当前工作区按前后端分目录协作：

- `goodshares-backend`：Spring Boot 后端服务
- `goodshares-frontend`：Vue 3 前端应用
- `upload`：运行时上传文件目录

## 2. 功能概览
当前仓库已实现的主要能力包括：

- 认证注册：登录、注册、重置密码、个人资料维护
- 问答系统：问题发布、编辑、删除、回答、评论、采纳、点赞、收藏
- 内容系统：文章发布、文章列表、文章详情、文章评论
- 互动系统：关注、粉丝、私信消息中心、通知中心
- 搜索与分类：搜索页、标签页、知识专区
- 内容治理：敏感词过滤、举报、审核、后台可见性管理
- 后台管理：
  - 总览
  - 内容管理
  - 用户管理
  - 消息管理
  - 举报审核

## 3. 技术栈

### 后端
- Spring Boot `2.7.9`
- Java `8`
- Spring Security
- JWT
- WebSocket
- MyBatis Plus
- PageHelper
- MySQL
- Redis
- Lombok

### 前端
- Vue `3`
- Vite `7`
- Pinia
- Vue Router
- Element Plus
- Axios
- ECharts
- wangEditor

## 4. 仓库结构
```text
goodshares/
├─ goodshares-backend/      # Spring Boot 后端
│  ├─ src/
│  ├─ docs/
│  ├─ pom.xml
│  └─ README.md
├─ goodshares-frontend/     # Vue + Vite 前端
│  ├─ src/
│  ├─ public/
│  ├─ package.json
│  ├─ vite.config.js
│  └─ README.md
├─ upload/                  # 上传文件目录，运行时自动创建和使用
└─ README.md
```

## 5. 快速开始
建议的本地启动顺序：

1. 启动 MySQL
2. 启动 Redis
3. 启动后端 `goodshares-backend`
4. 启动前端 `goodshares-frontend`

默认访问地址：

- 前端开发地址：`http://localhost:5181`
- 后端接口地址：`http://localhost:8899`
- 后台管理入口：`http://localhost:5181/admin/overview`

## 6. 常用测试账号
以下账号仅用于本地开发、联调和功能验证：

| 用户名 | 建议用途 | 密码 |
| --- | --- | --- |
| `tc1` | 教师测试账号 | `888888` |
| `tc2` | 教师测试账号 | `888888` |
| `st2` | 学生测试账号 | `888888` |

说明：
- README 只记录常用账号信息，不代表系统会自动初始化这些账号。
- 若本地数据库数据被重置、替换或与默认演示数据不一致，应以本地数据库中的实际账号为准。
- 这些账号信息仅用于本地开发和联调，不应视为生产环境默认账号。

## 7. 本地开发环境要求

### 基础环境
- JDK `8`
- Maven `3.8+` 或直接使用项目内置 `mvnw`
- Node.js `18+`
- npm
- MySQL `8.x` 推荐
- Redis

### 数据与文件目录
- 数据库名默认是 `online`
- 上传目录由后端运行时动态解析为工作区根目录下的 `upload`

## 8. 启动顺序

### 7.1 启动后端
进入目录：

```bash
cd goodshares-backend
```

运行：

```bash
./mvnw spring-boot:run
```

Windows PowerShell 也可使用：

```powershell
.\mvnw.cmd spring-boot:run
```

如果本机已安装 Maven，也可以：

```bash
mvn spring-boot:run
```

### 7.2 启动前端
进入目录：

```bash
cd goodshares-frontend
```

安装依赖：

```bash
npm install
```

开发启动：

```bash
npm run dev
```

前端默认端口是 `5181`，可通过环境变量覆盖：

```bash
VITE_PORT=5190 npm run dev
```

## 9. 前后端配置说明

### 后端关键配置
配置文件位置：
- [`goodshares-backend/src/main/resources/application.properties`](./goodshares-backend/src/main/resources/application.properties)

关键项：
- `spring.datasource.*`：MySQL 数据源
- `server.port=8899`：后端端口
- `spring.redis.*`：Redis 配置
- `jwt.secret`：JWT 密钥
- `jwt.expiration`：JWT 过期时间
- `app.base-url=http://localhost:8899`：上传文件 URL 前缀

### 前端关键配置
文件位置：
- [`goodshares-frontend/vite.config.js`](./goodshares-frontend/vite.config.js)
- [`goodshares-frontend/.env.example`](./goodshares-frontend/.env.example)

当前规则：
- 前端默认端口：`5181`
- 支持 `VITE_PORT` 覆盖
- Vite 代理：
  - `/api -> http://localhost:8899`
  - `/ws -> ws://localhost:8899`
  - `/upload -> http://localhost:8899`

## 10. 核心模块说明

### 认证与用户
- 登录、注册、密码找回
- 用户资料维护
- 公开用户主页
- 关注 / 粉丝

### 问答
- 发布问题
- 编辑问题
- 回答问题
- 评论回答
- 采纳回答
- 问题点赞与收藏

### 文章
- 发布文章
- 浏览文章
- 文章评论

### 消息与通知
- 私信消息中心
- 顶部消息提醒
- 通知列表
- 实时 WebSocket 通知

### 后台管理
- 总览：平台基础指标和趋势
- 内容管理：问题 / 回答 / 评论 / 文章 / 文章评论
- 用户管理：状态、角色
- 消息管理：私信与通知归档治理
- 举报审核：举报列表与审核动作

## 11. 后台管理说明
后台页面位于前端 `src/views/admin`，当前包括：

- `AdminOverview.vue`
- `AdminContent.vue`
- `AdminUsers.vue`
- `AdminMessages.vue`
- `ReportAudit.vue`

权限规则：
- 老师：可进入后台，只读查看
- 管理员：可进入后台并执行治理操作

后台路由统一以 `/admin/*` 开头。

## 12. 上传与静态资源说明
上传相关逻辑由后端动态解析当前工作区根目录下的 `upload` 目录。

关键文件：
- [`UploadPathResolver.java`](./goodshares-backend/src/main/java/com/graduation/config/UploadPathResolver.java)
- [`ImageConversionConfig.java`](./goodshares-backend/src/main/java/com/graduation/config/ImageConversionConfig.java)

说明：
- 上传目录会自动创建
- 对外访问 URL 保持 `/upload/<filename>`
- 前端无需感知磁盘实际存储路径

## 13. 消息与通知说明

### 私信
- 用户侧消息中心：`/messages`
- 后端数据表：`private_message`
- 后台可对私信做归档 / 恢复 / 按会话清空

### 通知
- 用户侧通知页：`/notice`
- 后端数据表：`notice`
- 后台可对通知做归档 / 恢复 / 批量标已读 / 按用户清空

说明：
- “归档”表示前台不再展示，但数据仍保留在数据库中

## 14. 敏感词与内容治理说明
项目内置敏感词过滤能力，核心资源文件：

- [`goodshares-backend/src/main/resources/moderation/sensitive-words.txt`](./goodshares-backend/src/main/resources/moderation/sensitive-words.txt)

当前治理能力包括：
- 富文本 / 文本内容净化
- 举报提交
- 举报审核
- 后台内容可见性控制
- 后台消息归档治理

## 15. 常见问题

### 1）前端启动后打不开接口
检查：
- 后端是否已启动在 `8899`
- 前端代理是否正常
- 浏览器控制台是否出现 `/api` 或 `/ws` 代理错误

### 2）上传的图片无法访问
检查：
- 后端启动日志中解析出的 upload 目录
- 工作区根目录下是否存在 `upload`
- 返回 URL 是否为 `/upload/<filename>`

### 3）登录后被强制跳回登录页
检查：
- JWT 是否过期
- 后端 `jwt.secret` 是否被修改
- 前端本地存储里的 `token` / `user` 是否失效

### 4）消息或通知看不到
检查：
- 是否被后台归档
- 是否因为消息已读 / 前台筛选导致未显示
- 后台消息管理页中对应记录是否仍为可见

## 16. 相关子文档
- [后端 README](./goodshares-backend/README.md)
- [前端 README](./goodshares-frontend/README.md)
- [后端 API 对齐审计](./goodshares-backend/docs/online-api-audit.md)
- [交互相关 SQL 迁移说明](./goodshares-backend/docs/sql/migration-note.md)

## 17. 后续维护建议
- 为前后端分别补充接口变更记录
- 将常见启动命令沉淀为脚本
- 如需部署到其他环境，可单独补充生产部署文档
- 后续若引入 Swagger 或 OpenAPI，可在后端 README 中补充接口浏览方式
