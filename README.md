# CampusOS Backend

CampusOS is the Java backend project paired with Agent Researcher. It owns student accounts and product APIs; a later AI worker can call Agent Researcher's HTTP/SSE API instead of duplicating its agent runtime.

## Foundation milestone

- T01: Java 17 target with Spring Boot 3
- T02: Controller / Service / Mapper / Entity modules
- T03: MySQL profile for integration and H2 for local development
- T04: User schema with a unique normalized email
- T05: Registration and login with BCrypt password hashing
- T06: Stateless JWT authentication for protected APIs

## Requirements

- Java 17 or newer
- Maven 3.9+
- MySQL 8.4 for the MySQL profile (optional for local H2 development)

## Run locally

```powershell
mvn spring-boot:run
```

The default profile uses an in-memory H2 database. For MySQL, start the database with `docker compose up -d mysql`, then run:

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
mvn spring-boot:run
```

Set `CAMPUSOS_JWT_SECRET` to a Base64-encoded key of at least 32 bytes outside local development. The checked-in fallback key is only for local use.

## API

- `GET /api/health`
- `POST /api/auth/register` with `email`, `password` (8-72 characters), and `displayName`
- `POST /api/auth/login` with `email` and `password`
- `GET /api/users/me` with `Authorization: Bearer <accessToken>`

## Verify

```powershell
mvn test
```

The API uses camelCase JSON fields. Password hashes are BCrypt encoded and never included in response DTOs.

## T07-T24 capability map

| Tasks | Delivered capability |
| --- | --- |
| T07-T10 | Knowledge documents, tags, multipart upload, local/MinIO storage, ranked database search with optional Elasticsearch health probe |
| T11-T12 | Research projects, job descriptions, interviews, and versioned resumes |
| T13-T17 | Typed AI task API, study summary, JD analysis, resume optimization, Agent Researcher SSE adapter |
| T18 | Cache Aside service with Redis and an in-process fallback; project list caching and invalidation |
| T19-T20 | Persisted AI task state machine, async Worker, RabbitMQ consumer switch, binary document processing state flow |
| T21-T22 | Redis-backed AI rate limit, atomic counters, and JDBC batch event writes |
| T23-T24 | Docker Compose infrastructure, non-root application image, log rotation, health/metrics endpoints, interview docs |

## AI task flow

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

The default local profile is self-contained. Set `AGENT_RESEARCHER_URL` to the Agent Researcher API to switch from the deterministic fallback to the real SSE adapter. Set `CAMPUSOS_RABBITMQ_ENABLED=true` only when RabbitMQ is available.

## Docker deployment and operations

```powershell
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

The stack starts MySQL, Redis, RabbitMQ, MinIO, Elasticsearch, and the API. Readiness endpoints are `/api/health` and `/actuator/health`; container logs use a three-file, 10 MB rotation policy. For local development without the full stack, keep the default H2/local-storage profile.

## Interview evidence

See [docs/INTERVIEW_PREPARATION.md](docs/INTERVIEW_PREPARATION.md) for design answers and [docs/RESUME_PROJECT.md](docs/RESUME_PROJECT.md) for concise resume wording.
