# Development Guide

## Local Development Workflow

### Start the development environment

```bash
# Start only the database
docker compose -f infrastructure/docker-compose.yml up postgres -d

# Start the backend (hot reload enabled in dev)
cd backend && mvn spring-boot:run

# Start the frontend (hot reload enabled)
cd frontend && npm run dev
```

### Make code changes

- Backend changes: Spring Boot DevTools reloads automatically
- Frontend changes: Next.js fast refresh applies changes instantly
- Database schema changes: Add a new Flyway migration (`V3__description.sql`)

---

## Running Tests

### Backend

```bash
cd backend

# Run all tests
mvn test

# Run with coverage report
mvn verify

# View coverage report
open target/site/jacoco/index.html
```

### Frontend

```bash
cd frontend

# Run tests
npm test

# Run in watch mode
npm test -- --watch
```

---

## Database Migrations

All schema changes must be applied via Flyway migrations. Never modify existing migration files.

### Adding a new migration

1. Create `backend/src/main/resources/db/migration/V{N}__{snake_case_description}.sql`
2. Write idempotent SQL (use `CREATE TABLE IF NOT EXISTS`, `ADD COLUMN IF NOT EXISTS`)
3. Restart the backend — Flyway applies the new migration automatically

### Naming convention

```
V1__initial_schema.sql
V2__add_sample_capture.sql
V3__add_endpoint_tags.sql      <- New migration
```

---

## Code Standards Summary

Full standards are defined in [CLAUDE.md](../../CLAUDE.md) at the project root. Key rules:

### Java

- All public classes require Javadoc with `@author` and `@since`
- All public methods require `@param`, `@return`, and `@throws`
- Use `@Slf4j` (Lombok) for logging; never use `System.out.println`
- Services throw custom exceptions (`ReconciliationException`, `SpecParsingException`)
- All `@Async` methods have `try/catch` — they must not crash silently

### TypeScript

- `strict: true` — no `any` types
- All exported functions have JSDoc comments
- Components use function declarations (not arrow functions at the top level)
- API calls include `Authorization: Bearer <token>` header

### Commit Messages

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
feat(reconciliation): implement shadow API upsert with hit_count tracking
fix(traffic): handle null URI from Kong log payload
test(spec-parser): add test for deprecated endpoint extraction
docs(setup): add troubleshooting section to installation guide
```

---

## Project Structure Reference

```
backend/src/main/java/com/aegis/
├── config/         # Spring configuration (Async, Security, WebSocket)
├── controller/     # REST endpoints
├── dto/            # Request/Response DTOs
├── exception/      # Custom exceptions + GlobalExceptionHandler
├── model/          # JPA entities
├── repository/     # Spring Data JPA repositories
├── service/        # Business logic
└── util/           # Stateless utilities (JwtUtil)

frontend/
├── app/            # Next.js pages (App Router)
├── components/     # Reusable React components
└── lib/            # Utilities (api.ts, websocket.ts, types.ts)

infrastructure/
├── docker-compose.yml
└── kong/kong.yml

docs/
├── architecture/system-design.md
├── setup/installation.md
└── guides/development.md
```

---

## Adding a New API Endpoint

1. Add the DTO in `backend/src/main/java/com/aegis/dto/`
2. Add the service method in the appropriate `*Service.java`
3. Add the controller method in the appropriate `*Controller.java`
4. Write a unit test in `src/test/java/com/aegis/`
5. Add the API client function in `frontend/lib/api.ts`
6. Add the TypeScript type in `frontend/lib/types.ts`

---

## Environment Variables Reference

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL hostname |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `aegis` | Database name |
| `DB_USER` | `aegis` | Database username |
| `DB_PASSWORD` | — | Database password (required) |
| `JWT_SECRET` | — | JWT signing secret (required, min 64 chars) |
| `AEGIS_AI_ENABLED` | `false` | Enable AI description generation |
| `AEGIS_AI_PROVIDER` | `none` | AI provider: claude, openai, ollama, none |
| `AEGIS_AI_KEY` | — | API key for the chosen AI provider |
| `NEXT_PUBLIC_API_URL` | `http://localhost:8080` | Backend API URL for the frontend |
| `NEXT_PUBLIC_WS_URL` | `ws://localhost:8080/ws` | WebSocket URL for the frontend |
