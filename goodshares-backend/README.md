# goodshares-backend 后端说明

## 1. 后端简介
`goodshares-backend` 是 `goodshares` 项目的 Spring Boot 服务端，负责认证鉴权、业务接口、文件上传、消息通知、后台治理以及静态资源映射。

启动入口：
- [`src/main/java/com/graduation/OnlineApplication.java`](./src/main/java/com/graduation/OnlineApplication.java)

## 2. 技术栈与依赖
核心依赖来源：
- [`pom.xml`](./pom.xml)

当前主要技术栈：
- Spring Boot `2.7.9`
- Java `8`
- Spring Security
- JWT
- Spring WebSocket
- MyBatis Plus
- PageHelper
- MySQL 驱动 `8.0.15`
- Redis / Jedis
- Lombok

## 3. 目录结构
```text
goodshares-backend/
├─ src/main/java/com/graduation/
│  ├─ config/         # 安全、JWT、上传目录、Schema 初始化等配置
│  ├─ controller/     # 各业务控制器与后台控制器
│  ├─ mapper/         # MyBatis / MyBatis Plus Mapper
│  ├─ model/          # 数据模型
│  ├─ service/        # 服务接口与实现
│  ├─ utils/          # JWT、通知装配、Schema 支撑、敏感词等工具
│  └─ vo/             # 视图对象 / 请求对象
├─ src/main/resources/
│  ├─ application.properties
│  ├─ mapper/
│  └─ moderation/
├─ docs/
│  └─ sql/
├─ pom.xml
└─ README.md
```

## 4. 运行环境要求
- JDK `8`
- Maven `3.8+` 或项目自带 `mvnw`
- MySQL
- Redis

推荐数据库：
- MySQL `8.x`

## 5. 配置项说明
配置文件：
- [`src/main/resources/application.properties`](./src/main/resources/application.properties)

当前关键配置：

```properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/online?characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&rewriteBatchedStatements=true
spring.datasource.username=root
spring.datasource.password=123456

server.port=8899

spring.redis.host=localhost
spring.redis.port=6379

jwt.secret=GoodSharesSecretKeyForJwtTokenGeneration2024!@#
jwt.expiration=86400000

app.base-url=http://localhost:8899
```

建议按本地环境修改：
- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `spring.redis.host`
- `spring.redis.port`
- `jwt.secret`
- `app.base-url`

## 6. 数据库与 Redis 依赖

### MySQL
默认数据库名：
- `online`

后端依赖 MySQL 存储：
- 用户与角色
- 问题 / 回答 / 评论
- 文章 / 文章评论
- 私信与通知
- 后台治理状态

### Redis
Redis 主要用于：
- 标签缓存
- 热门问题缓存
- 实时通知相关能力的支撑

如果 Redis 未启动，部分缓存与实时能力可能异常或退化。

## 7. 启动方式

### 使用 Maven Wrapper
Linux / macOS：

```bash
./mvnw spring-boot:run
```

Windows PowerShell：

```powershell
.\mvnw.cmd spring-boot:run
```

### 使用本地 Maven
```bash
mvn spring-boot:run
```

### 打包
```bash
./mvnw -DskipTests package
```

打包完成后可在 `target/` 看到生成的 jar。

## 8. 联调测试账号
以下账号可用于本地接口联调、登录验证和权限验证：

| 用户名 | 建议用途 | 密码 |
| --- | --- | --- |
| `tc1` | 教师测试账号 | `888888` |
| `tc2` | 教师测试账号 | `888888` |
| `st2` | 学生测试账号 | `888888` |

说明：
- README 中的测试账号信息不代表系统会自动创建这些账号。
- 若登录失败，请先检查本地数据库是否包含对应用户。
- 若本地数据库数据与团队默认演示数据不一致，应以本地数据库实际账号为准。

## 9. 认证与权限模型

### JWT
项目采用 JWT 无状态鉴权：
- 登录成功后由后端签发 token
- 后续请求通过 `Authorization: Bearer <token>` 携带

相关文件：
- [`AuthController.java`](./src/main/java/com/graduation/controller/AuthController.java)
- [`JwtUtils.java`](./src/main/java/com/graduation/utils/JwtUtils.java)
- [`JwtAuthenticationFilter.java`](./src/main/java/com/graduation/config/JwtAuthenticationFilter.java)

### 权限控制
安全配置见：
- [`SecurityConfig.java`](./src/main/java/com/graduation/config/SecurityConfig.java)

当前策略：
- 无状态会话
- CORS 已开放
- 以下路由不需要登录：
  - `/api/auth/**`
  - `/api/users/resetPasswordByPhone`
  - `/ws/**`
  - `/upload/**`
  - `/upload_file/**`
- 其余接口默认需要认证

后台权限分层：
- `ROLE_ADMIN`：后台写操作
- `ROLE_TEACHER`：后台只读访问
- `ROLE_STUDENT`：普通业务用户

## 10. 上传机制
上传目录解析组件：
- [`UploadPathResolver.java`](./src/main/java/com/graduation/config/UploadPathResolver.java)

资源映射：
- [`ImageConversionConfig.java`](./src/main/java/com/graduation/config/ImageConversionConfig.java)

上传接口：
- [`SystemController.java`](./src/main/java/com/graduation/controller/SystemController.java)
- [`UserServiceImpl.java`](./src/main/java/com/graduation/service/impl/UserServiceImpl.java)

说明：
- 上传目录运行时动态解析到工作区根目录下的 `upload`
- 目录不存在时会自动创建
- 返回 URL 仍然是：
  - `http://localhost:8899/upload/<filename>`

## 11. 消息 / 通知机制

### 私信
控制器：
- [`PrivateMessageController.java`](./src/main/java/com/graduation/controller/PrivateMessageController.java)

服务：
- [`PrivateMessageServiceImpl.java`](./src/main/java/com/graduation/service/impl/PrivateMessageServiceImpl.java)

能力：
- 最近联系人
- 会话历史
- 发送消息
- 未读数
- 后台可归档与清空会话

### 通知
控制器：
- [`NoticeController.java`](./src/main/java/com/graduation/controller/NoticeController.java)

服务：
- [`NoticeServiceImpl.java`](./src/main/java/com/graduation/service/impl/NoticeServiceImpl.java)

能力：
- 未读数
- 通知摘要
- 全部通知
- 标记已读
- 老师任务视图
- 后台可归档、批量标已读、按用户清空

## 12. 后台管理接口概览
当前后台控制器包括：

- `AdminOverviewController`
- `AdminContentController`
- `AdminUserController`
- `AdminMessageController`
- `AdminReportController`

后台模块说明：
- 总览：平台指标、趋势、隐藏内容统计
- 内容管理：问题、回答、评论、文章、文章评论
- 用户管理：启用、锁定、角色调整
- 消息管理：私信与通知治理
- 举报审核：举报列表、审核与封禁

## 13. SQL 与 docs 目录说明
文档目录：
- [`docs/online-api-audit.md`](./docs/online-api-audit.md)
- [`docs/sql/article-schema.sql`](./docs/sql/article-schema.sql)
- [`docs/sql/interaction-schema.sql`](./docs/sql/interaction-schema.sql)
- [`docs/sql/migration-note.md`](./docs/sql/migration-note.md)

用途说明：
- `online-api-audit.md`
  - 记录从旧项目到当前后端 API 的能力映射与修复项
- `article-schema.sql`
  - 文章与文章评论相关表结构
- `interaction-schema.sql`
  - 点赞、关注、私信、举报等交互表结构
- `migration-note.md`
  - 交互表迁移与运行时降级说明

## 14. 常见故障排查

### 1）后端能启动但前端请求失败
检查：
- `server.port` 是否为 `8899`
- 数据库是否可连接
- 前端代理目标是否仍指向 `8899`

### 2）上传成功但图片无法访问
检查：
- 启动日志中的 upload 目录解析结果
- `upload/` 目录是否存在
- `/upload/**` 映射是否正常
- `app.base-url` 是否正确

### 3）登录成功后接口仍返回 401
检查：
- `jwt.secret` 是否被改动
- 前端是否正确携带 `Bearer token`
- token 是否过期

### 4）通知、点赞、关注功能异常
检查：
- 是否已执行 `docs/sql/interaction-schema.sql`
- 是否处于后端兼容降级模式

### 5）构建失败
优先执行：

```bash
./mvnw -DskipTests package
```

如果失败，再结合：
- `compile_error.txt`
- `err.txt`
- `error.log`

进行排查
