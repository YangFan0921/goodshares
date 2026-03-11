# 交互相关 SQL 迁移说明

## 执行前说明

在部署启用交互能力的后端之前，需要先对当前数据库执行 `interaction-schema.sql`。

## 必需执行的 SQL

执行：

```sql
SOURCE interaction-schema.sql;
```

或者在 `online` 数据库中手动执行该文件中的 SQL 内容。

## 本次迁移新增内容

本次迁移会补充以下交互相关表或字段：

- `question_like`
- `answer_like`
- `user_follow`
- `notice.answer_id`
- `notice.comment_id`

## 验证方式

执行迁移后，可通过以下 SQL 检查结果：

```sql
USE online;
DESC notice;
SHOW TABLES LIKE 'question_like';
SHOW TABLES LIKE 'answer_like';
SHOW TABLES LIKE 'user_follow';
```

## 未迁移时的运行表现

如果未执行这些 SQL，后端会进入安全降级模式：

- 问题详情页仍然可以正常打开
- 点赞、关注、通知摘要等读取能力会回退到安全默认值
- 点赞和关注相关写操作会返回明确的初始化提示错误

这种降级模式只是兼容兜底方案。只有在 SQL 迁移执行完成后，真实的交互数据才会被完整写入和持久化。
