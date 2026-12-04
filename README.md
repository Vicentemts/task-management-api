# Task Management API

REST API built with **Java 17 and Spring Boot 3** for managing personal tasks. Each user registers, logs in, and receives a **JWT token**; with that token they can create, list, update, and delete **only their own tasks**.

This is a portfolio project meant to show the basics of a real backend: authentication, validation, error handling, a database, tests, and Docker.

## What's included

- Registration and login with BCrypt-hashed passwords and JWT tokens.
- Task CRUD (title, description, status, due date) with an optional status filter.
- Each user can only access their own tasks (another user gets `404`).
- Input validation (`@Valid`) with English messages.
- Global error handling: every error response uses the same JSON shape.
- Interactive docs with **Swagger UI** (OpenAPI).
- In-memory **H2** by default, or **PostgreSQL** via Docker Compose.
- Unit tests (JUnit 5 + Mockito) and integration tests (`@SpringBootTest` + MockMvc).
- Multi-stage `Dockerfile` and `docker-compose.yml`.

## Tech stack

Java 17 · Spring Boot 3.5 · Spring Web · Spring Security · Spring Data JPA (Hibernate) · Bean Validation · JJWT · springdoc-openapi · H2 · PostgreSQL · Maven · JUnit 5 · Mockito · Docker

## How to run it

### Option 1: locally (you only need Java 17)

```bash
git clone https://github.com/Vicentemts/task-management-api.git
cd task-management-api
./mvnw spring-boot:run
```

The API is available at `http://localhost:8080`. It uses in-memory H2, so data is lost when you stop it.

### Option 2: with Docker (API + PostgreSQL)

```bash
docker compose up --build
```

### Documentation (Swagger UI)

Open <http://localhost:8080/swagger-ui.html>. Steps: `POST /api/auth/register` → copy the `token` → click **Authorize** → paste the token → try the task endpoints.

### Tests

```bash
./mvnw test
```

## Endpoints

| Method | Path | Description | Requires token |
|--------|------|-------------|:--------------:|
| POST | `/api/auth/register` | Creates a user and returns a token | No |
| POST | `/api/auth/login` | Logs in and returns a JWT token | No |
| GET | `/api/tasks?status=PENDING` | Lists my tasks (optional filter) | Yes |
| GET | `/api/tasks/{id}` | Gets a task | Yes |
| POST | `/api/tasks` | Creates a task | Yes |
| PUT | `/api/tasks/{id}` | Updates a task | Yes |
| DELETE | `/api/tasks/{id}` | Deletes a task | Yes |

Possible statuses: `PENDING`, `IN_PROGRESS`, `COMPLETED`.

## Usage example

```bash
# 1. Register
curl -X POST localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"vicente@correo.cl","password":"password123"}'
# {"token":"eyJhbGciOiJIUzM4NCJ9...","type":"Bearer"}

# 2. Create a task (use the token you received)
curl -X POST localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Study Spring Boot","description":"Review JWT","dueDate":"2026-12-20"}'
# {"id":1,"title":"Study Spring Boot","description":"Review JWT","status":"PENDING","dueDate":"2026-12-20"}
```

Example validation error (`400`):

```json
{
  "timestamp": "2026-12-04T17:21:31.668375326Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid input",
  "details": ["title: Title is required"]
}
```

## Project structure

```
src/main/java/cl/vicente/tasks
├── config/        # SecurityConfig, OpenApiConfig
├── controller/    # REST endpoints (AuthController, TaskController)
├── dto/           # Input/output records with validation
├── exception/     # Custom exceptions and GlobalExceptionHandler
├── model/         # JPA entities (User, Task)
├── repository/    # Spring Data JPA interfaces
├── security/      # JwtService and JwtAuthFilter
└── service/       # Business logic
```

## Configuration

| Variable | Description | Default |
|----------|-------------|---------|
| `JWT_SECRET` | Key used to sign tokens (min. 32 characters) | development key |
| `SPRING_PROFILES_ACTIVE` | `postgres` to use PostgreSQL | in-memory H2 |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | PostgreSQL connection | see `application-postgres.yml` |

> Change `JWT_SECRET` before deploying for real.

## License

[MIT](LICENSE)
