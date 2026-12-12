# CampusOS 后端

[![CI](https://github.com/KarsaKing000/campusos-java/actions/workflows/ci.yml/badge.svg)](https://github.com/KarsaKing000/campusos-java/actions/workflows/ci.yml)

CampusOS 是与 Agent Researcher 配套的 Java 后端项目，负责学生账户和产品 API。后续的 AI Worker 可以调用 Agent Researcher 的 HTTP/SSE API，不需要重复实现 Agent Researcher 的运行时。

## 架构概览

```mermaid
flowchart LR
  CLIENT["前端 / 客户端"] -->|"JWT Bearer"| API["Spring Boot API<br/>Controller 层"]
  API --> SVC["Service 层<br/>业务规则 / 事务"]
  SVC --> MAP["MyBatis-Plus Mapper"]
  MAP --> DB[("MySQL 8.4<br/>本地开发: H2")]
  SVC -->|"Cache Aside"| REDIS[("Redis<br/>缓存 + 限流计数")]
  SVC -->|"AI 任务"| MQ["RabbitMQ<br/>campusos.ai.tasks"]
  MQ --> WORKER["AiTaskWorker"]
  WORKER -->|"SSE"| AGENT["Agent Researcher<br/>Python Agent API"]
  SVC --> OSS[("MinIO / 本地存储<br/>知识文档")]
```

分层约束：Controller 只做参数校验和响应组装；Service 持有事务边界；Mapper 只暴露数据访问。AI 任务通过状态机（`PENDING → RUNNING → SUCCEEDED/FAILED`）持久化，RabbitMQ 不可用时退回进程内有界线程池。

## 基础里程碑

- T01：以 Java 17 为目标版本，使用 Spring Boot 3
- T02：Controller / Service / Mapper / Entity 分层模块
- T03：用于集成的 MySQL profile，以及用于本地开发的 H2
- T04：用户表和规范化邮箱唯一约束
- T05：使用 BCrypt 密码哈希的注册和登录
- T06：受保护 API 的无状态 JWT 认证

## 环境要求

- Java 17 或更高版本
- Maven 3.9 或更高版本
- MySQL 8.4（MySQL profile 使用；本地 H2 开发时可不安装）

## 本地运行

```powershell
mvn spring-boot:run
```

默认 profile 使用内存 H2 数据库。使用 MySQL 时，先执行 `docker compose up -d mysql` 启动数据库，再执行：

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
mvn spring-boot:run
```

在本地开发之外的环境中，应将 `CAMPUSOS_JWT_SECRET` 设置为至少 32 字节的 Base64 编码密钥。仓库中的备用密钥仅用于本地开发。

## API 接口

- `GET /api/health`
- `POST /api/auth/register`：参数为 `email`、`password`（8-72 个字符）和 `displayName`
- `POST /api/auth/login`：参数为 `email` 和 `password`
- `GET /api/users/me`：请求头使用 `Authorization: Bearer <accessToken>`

## 验证

```powershell
mvn test
```

API 使用 camelCase JSON 字段。密码哈希经过 BCrypt 编码，并且不会出现在响应 DTO 中。

## T07-T24 能力清单

| 任务 | 已交付能力 |
| --- | --- |
| T07-T10 | 知识文档、标签、multipart 上传、本地/MinIO 存储、带可选 Elasticsearch 健康探测的数据库排序搜索 |
| T11-T12 | 研究项目、职位描述、面试记录和版本化简历 |
| T13-T17 | 类型化 AI 任务 API、学习总结、JD 分析、简历优化、Agent Researcher SSE 适配器 |
| T18 | 使用 Redis 的 Cache Aside 服务和进程内备用方案；项目列表缓存与失效 |
| T19-T20 | 持久化 AI 任务状态机、异步 Worker、RabbitMQ 消费者开关、二进制文档处理状态流转 |
| T21-T22 | 基于 Redis 的 AI 限流、原子计数器和 JDBC 批量事件写入 |
| T23-T24 | Docker Compose 基础设施、非 root 应用镜像、日志轮转、健康检查/指标接口 |

## AI 任务流程

```text
POST /api/ai/tasks
        |
        v
   ai_tasks: PENDING
        |
        +--> RabbitMQ campusos.ai.tasks (when enabled)
        |          |
        |          v
        +--> local bounded Executor (default)
                   |
                   v
       AgentResearcherClient -> SSE run.completed
                   |
                   v
       ai_tasks: SUCCEEDED / FAILED
```

默认本地 profile 可以独立运行。设置 `AGENT_RESEARCHER_URL` 指向 Agent Researcher API 后，会从确定性备用实现切换到真实 SSE 适配器。只有在 RabbitMQ 可用时，才设置 `CAMPUSOS_RABBITMQ_ENABLED=true`。

## Docker 部署与运维

```powershell
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

该服务栈会启动 MySQL、Redis、RabbitMQ、MinIO、Elasticsearch 和 API。就绪接口为 `/api/health` 和 `/actuator/health`；容器日志采用最多 3 个文件、每个文件 10 MB 的轮转策略。如果不启动完整服务栈进行本地开发，请保留默认的 H2/本地存储 profile。
