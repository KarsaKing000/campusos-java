# CampusOS 任务矩阵

| 任务 | 实现依据 | 验证方式 |
| --- | --- | --- |
| T07 | `knowledge` 包和 `/api/knowledge/documents` | 带认证的 CRUD 冒烟测试 |
| T08 | `ObjectStorageService`、本地和 MinIO 实现 | Multipart 上传；通过配置切换存储提供方 |
| T09 | `knowledge_tags` 和标签接口 | 按所有者隔离的唯一标签创建 |
| T10 | `KnowledgeSearchService` | 标题/正文排序搜索备用方案；可选 ES 探测 |
| T11 | `project` 包 | 按所有者隔离的项目创建/列表查询 |
| T12 | `career` 包 | 职位、面试和简历版本 |
| T13 | `ai_tasks` 和类型化 API | HTTP 202 以及持久化状态 |
| T14 | `AgentResearcherClient` | 确定性备用实现和 SSE 解析 |
| T15-T17 | 三个助手接口 | 任务类型路由和结果文本 |
| T18 | `CacheAsideService` | 优先 Redis，失败时使用本地备用方案，并支持失效 |
| T19 | Rabbit 队列和 Worker | `CAMPUSOS_RABBITMQ_ENABLED` 开关 |
| T20 | `DocumentProcessingService` | `PROCESSING -> READY/FAILED` 状态转换 |
| T21 | `AiRateLimitFilter` | 达到配置窗口配额后返回 429 |
| T22 | Redis 计数器和 JDBC `batchUpdate` | 计数接口和 `counter_events` 批量插入 |
| T23 | `Dockerfile`、`docker-compose.yml`、Actuator | Compose 服务和健康接口 |
| T24 | README、部署配置与运行手册 | `docker compose up` 启动、健康检查与日志轮转 |
