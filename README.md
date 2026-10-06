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
