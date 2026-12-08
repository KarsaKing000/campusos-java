# CampusOS

面向大学生课程资料、科研项目和求职记录的 Java 后端项目。

## 项目概览

CampusOS 提供知识文档、科研项目、职位、面试记录和简历版本等 REST API，并把学习总结、岗位分析和简历建议交给异步任务处理。

## 核心实现

- AI 请求先写入任务记录，事务提交后交给有界线程池处理，并支持按任务 ID 查询状态和结果。
- 通过 SSE 消费 Agent Researcher 的完成或失败事件，再将结果或错误写回任务记录。未配置服务地址时可用本地模板独立联调。
- 使用 BCrypt 保存密码哈希，通过 JWT 认证和资源归属校验隔离账户数据。
- 使用 Redis 按用户缓存项目列表并控制 AI 接口访问频次，超出限额时返回 HTTP 429。
- 按 Controller、Service、Mapper 分层组织接口，并统一处理参数校验与异常响应。

## 技术栈

Java 17、Spring Boot 3、MyBatis-Plus、MySQL、Redis、Docker Compose

## 验证

简历记录的 4 项集成测试覆盖注册登录、鉴权、资料管理，以及异步任务的提交和查询。

## 本地运行

需要 Java 17 和 Maven。默认配置可通过以下命令启动：

```powershell
mvn spring-boot:run
```

Docker Compose 启动前需在本地设置 `CAMPUSOS_DB_PASSWORD`、`MYSQL_ROOT_PASSWORD`、`MINIO_ACCESS_KEY`、`MINIO_SECRET_KEY` 和 `CAMPUSOS_JWT_SECRET`。JWT 密钥使用 Base64 编码且至少 32 字节。运行 Maven 集成 MySQL 配置时也需设置 `CAMPUSOS_DB_PASSWORD` 和 `CAMPUSOS_JWT_SECRET`。这些凭据只保存在本地环境中，不要提交到仓库。
