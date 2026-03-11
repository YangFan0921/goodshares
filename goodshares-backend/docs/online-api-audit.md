# 后端 API 对齐审计

## 范围

本审计仅覆盖业务能力和 API 能力是否对齐。

不在本次审计范围内的内容包括：

- `Online/src/main/resources/static` 下的旧版 HTML 页面
- Spring Security 表单登录与基于 Session 的流程
- `/login.html`、`/register`、`/fail`、`/logout` 等旧兼容路由

## 能力映射

| 模块 | Online | goodshares-backend |
| --- | --- | --- |
| 认证 | `/register`、表单登录 | `/api/auth/register`、`/api/auth/login`、JWT |
| 用户 | `/users/me`、`/users/myInfo`、密码重置 | `/api/users/me`、`/api/users/myInfo`、`/api/users/resetPassword`、`/api/users/resetPasswordByPhone` |
| 公开主页 | 无 | `/api/users/{id}/profile` |
| 问题 | `/questions`、`/questions/my`、`/questions/teacher`、`/questions/{id}`、`/questions/delete/{id}` | `/api/questions`、`/api/questions/my`、`/api/questions/teacher`、`/api/questions/{id}`、`/api/questions/delete/{id}` |
| 回答 | `/answers`、`/answers/question/{id}`、`/answers/{answerId}/solved` | `/api/answers`、`/api/answers/question/{id}`、`/api/answers/{answerId}/solved` |
| 评论 | `/comments`、`/comments/{id}/delete`、`/comments/{id}/update` | `/api/comments`、`/api/comments/{id}/delete`、`/api/comments/{id}/update` |
| 通知 | `/notice/*` | `/api/notice/*` |
| 标签 | `/tags` | `/api/tags` |
| 上传 | `/upload/file`、`/user/upload/avatar` | `/api/upload/file`、`/api/upload/avatar` |

## 已补齐的缺口

### API 契约兼容性

- 为 `QuestionVo` 增加对 `teacherNickNames` 的向后兼容绑定
- 为 `AnswerVo` 增加对 `questId` 的向后兼容绑定
- 允许在未选择教师时也能创建和更新问题，以匹配当前 Vue 前端的实际行为

### 缺失的问题编辑流程

- 新增 `POST /api/questions/{id}/update`
- 新增 `IQuestionService.updateQuestion(...)`
- 实现问题标题、内容、标签和修改时间的持久化更新
- 更新前端编辑页，使其调用新的更新接口，而不是重新创建问题

### 校验与可靠性修复

- 为注册、登录后改密、手机号重置密码增加密码确认校验
- 修复个人资料生日解析逻辑，改为使用提交值而不是旧存储值
- 移除头像上传处理中共享可变上传 URL 状态的问题
- 为文件上传和头像上传增加文件名合法性校验
- 为回答与问题流程增加空值和“问题已删除”保护
- 在创建和更新问题时增加标签与教师存在性校验

### 通知分页

- 在通知列表和任务列表服务中启用 PageHelper 分页，确保前端分页按预期工作

## 明确未迁移的内容

以下内容不是当前 `goodshares-backend` 的迁移目标：

- `Online` 项目的静态页面和静态资源
- `/` 与 `/index.html` 的旧页面跳转行为
- 基于 Session 的登录 / 退出体验
- 未带 `/api` 前缀的旧兼容路由

## 验证基线

建议的基础验证命令：

- `goodshares-backend`：
  - `mvn -q -DskipTests package`
- `goodshares-frontend`：
  - `npm run build`
