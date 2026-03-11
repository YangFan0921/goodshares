# goodshares-frontend 前端说明

## 1. 前端简介
`goodshares-frontend` 是 `goodshares` 项目的 Vue 3 前端应用，负责用户界面、页面路由、状态管理、后台管理页以及与后端 API / WebSocket 的交互。

## 2. 技术栈
依赖来源：
- [`package.json`](./package.json)

当前主要技术栈：
- Vue `3`
- Vite `7`
- TypeScript
- Pinia
- Vue Router
- Element Plus
- Axios
- ECharts
- wangEditor

## 3. 目录结构
```text
goodshares-frontend/
├─ public/
├─ src/
│  ├─ api/            # 接口封装
│  ├─ assets/         # 全局样式与资源
│  ├─ components/     # 通用组件与布局组件
│  ├─ router/         # 路由配置
│  ├─ stores/         # Pinia 状态管理
│  ├─ utils/          # 请求封装、图片查看器、通知工具等
│  └─ views/          # 页面视图
├─ .env.example
├─ package.json
├─ vite.config.js
└─ README.md
```

## 4. 安装依赖
进入前端目录：

```bash
cd goodshares-frontend
```

安装依赖：

```bash
npm install
```

## 5. 开发启动
开发启动命令：

```bash
npm run dev
```

默认前端地址：
- `http://localhost:5181`

如果要覆盖端口：

```bash
VITE_PORT=5190 npm run dev
```

## 6. 页面联调测试账号
以下账号可用于前端页面登录、角色验证和后台入口验证：

| 用户名 | 建议用途 | 密码 |
| --- | --- | --- |
| `tc1` | 教师测试账号 | `888888` |
| `tc2` | 教师测试账号 | `888888` |
| `st2` | 学生测试账号 | `888888` |

说明：
- 这些账号仅用于本地开发和联调说明，不代表系统会自动初始化这些账号。
- 教师测试账号可用于验证教师端能力与后台只读权限。
- 学生测试账号可用于验证普通用户页面和非后台入口。
- 若本地数据库账号数据被重置或替换，应以本地数据库实际数据为准。

## 7. 构建与预览

### 构建
```bash
npm run build
```

### 预览
```bash
npm run preview
```

默认 `preview` 也使用和开发环境相同的端口规则。

## 8. 环境变量说明
示例文件：
- [`.env.example`](./.env.example)

当前支持：

```env
VITE_PORT=5181
```

说明：
- 不设置时默认使用 `5181`
- 设置后同时影响 `vite dev` 和 `vite preview`

## 9. 页面模块说明
页面目录位于：
- `src/views`

当前主要模块包括：

### `auth`
- 登录
- 注册
- 重置密码

### `home`
- 首页
- 知识专区
- 后台总览页面

### `question`
- 创建问题
- 编辑问题
- 问题详情
- 状态分类问题页

### `article`
- 文章列表
- 文章详情
- 文章发布

### `notice`
- 全部通知列表

### `personal`
- 个人资料
- 我的问题
- 我的收藏
- 关注与粉丝
- 私信消息中心
- 修改密码
- 教师任务页

### `admin`
当前后台页包括：
- `AdminOverview.vue`
- `AdminContent.vue`
- `AdminUsers.vue`
- `AdminMessages.vue`
- `ReportAudit.vue`

### `search`
- 搜索结果页

### `tag`
- 标签问题页

## 10. 后台页面说明
后台路由以 `/admin/*` 开头，当前包括：

- `/admin/overview`
- `/admin/content`
- `/admin/users`
- `/admin/messages`
- `/admin/reports`

权限规则：
- 老师：可进入后台，只读
- 管理员：可进入后台并执行治理操作

后台导航组件：
- `src/components/admin/AdminPageNav.vue`

## 11. 代理与接口访问说明
Vite 配置文件：
- [`vite.config.js`](./vite.config.js)

当前代理规则：
- `/api -> http://localhost:8899`
- `/ws -> ws://localhost:8899`
- `/upload -> http://localhost:8899`

说明：
- 前端业务代码统一请求相对路径
- 无需在页面里写死后端域名
- 更换前端端口不会影响 API 调用

## 12. 常见问题

### 1）前端能打开但接口全部失败
检查：
- 后端是否已启动在 `8899`
- Vite 代理是否仍保留 `/api`、`/ws`、`/upload`

### 2）上传图片后不显示
检查：
- 后端上传目录解析是否正确
- `/upload/<filename>` 是否可直接访问
- 页面中是否使用了旧图片 URL

### 3）后台页面无法进入
检查：
- 当前登录用户是否具备 `ROLE_ADMIN` 或 `ROLE_TEACHER`
- 本地存储中的 `user.roles` 是否正确

### 4）构建成功但 chunk 很大
当前构建可能出现 Vite 的 chunk size 提示，这是现有项目体积现状，不影响构建成功。若后续需要优化，可再做代码分包。
