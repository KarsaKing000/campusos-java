# CampusOS Task Matrix

| Task | Evidence | Verification |
| --- | --- | --- |
| T07 | `knowledge` package and `/api/knowledge/documents` | Authenticated CRUD smoke test |
| T08 | `ObjectStorageService`, local and MinIO implementations | Multipart upload; provider switch by config |
| T09 | `knowledge_tags` and tag endpoints | Owner-scoped unique tag creation |
| T10 | `KnowledgeSearchService` | Ranked title/content fallback; optional ES probe |
| T11 | `project` package | Owner-scoped project create/list |
| T12 | `career` package | Jobs, interviews, resume versions |
| T13 | `ai_tasks` and typed API | HTTP 202 plus persisted state |
| T14 | `AgentResearcherClient` | Deterministic fallback and SSE parsing |
| T15-T17 | Three assistant endpoints | Task type routing and result text |
| T18 | `CacheAsideService` | Redis first, local fallback, invalidation |
| T19 | Rabbit queue and Worker | `CAMPUSOS_RABBITMQ_ENABLED` switch |
| T20 | `DocumentProcessingService` | `PROCESSING -> READY/FAILED` transition |
| T21 | `AiRateLimitFilter` | 429 after configured window quota |
| T22 | Redis counters and JDBC `batchUpdate` | Counter API and `counter_events` batch insert |
| T23 | `Dockerfile`, `docker-compose.yml`, Actuator | Compose services and health endpoints |
| T24 | README, interview, resume docs | Interview walkthrough and runbook |
