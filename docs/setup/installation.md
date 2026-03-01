# Installation Guide

## Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| Java | 17+ | Required for local development |
| Maven | 3.8+ | Required for local development |
| Node.js | 18+ | Required for local frontend development |
| Docker | 24+ | Required for the one-command setup |
| Docker Compose | 2.x | Included with Docker Desktop |

---

## One-Command Setup (Recommended)

The fastest way to run Aegis is with Docker Compose, which starts all four services automatically.

### Step 1: Configure environment

```bash
cd aegis
cp infrastructure/.env.example .env
```

Open `.env` and set at minimum:
- `DB_PASSWORD` — a strong password for PostgreSQL
- `JWT_SECRET` — a random 64-character string for signing JWT tokens

### Step 2: Start all services

```bash
docker compose -f infrastructure/docker-compose.yml up
```

Services start in dependency order:
1. PostgreSQL (Flyway runs migrations automatically)
2. Aegis Backend (waits for PostgreSQL health check)
3. Kong Gateway (waits for backend health check)
4. Aegis Frontend (waits for backend health check)

### Step 3: Verify everything is running

```bash
docker compose -f infrastructure/docker-compose.yml ps
```

All four services should show `healthy` status within 60 seconds.

### Step 4: Access the dashboard

Open your browser at http://localhost:3000.

Default login credentials (first-time setup requires creating a user — see below).

---

## Creating the First User

Aegis does not ship with a default user. Create one directly in the database:

```bash
docker exec -it aegis-postgres psql -U aegis -d aegis -c \
  "INSERT INTO users (username, password_hash) VALUES ('admin', '\$2a\$10\$YOUR_BCRYPT_HASH');"
```

To generate a BCrypt hash for your chosen password, use any online BCrypt generator or:

```bash
# Using Spring Security's CLI tool
java -cp ~/.m2/repository/org/springframework/security/spring-security-crypto/6.x.x/spring-security-crypto-6.x.x.jar \
  org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
```

---

## Local Development Setup

### Backend

```bash
# Start PostgreSQL only
docker compose -f infrastructure/docker-compose.yml up postgres

# Run the Spring Boot backend
cd backend
mvn spring-boot:run
```

The backend starts at http://localhost:8080.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend starts at http://localhost:3000.

### Kong Gateway (optional for local dev)

```bash
docker compose -f infrastructure/docker-compose.yml up kong
```

Route test traffic through Kong at http://localhost:8000.

---

## Sending Test Traffic

### Direct to Aegis (bypassing Kong)

```bash
curl -X POST http://localhost:8080/api/traffic \
  -H "Content-Type: application/json" \
  -d '{
    "request": {"method": "GET", "uri": "/api/internal/debug"},
    "response": {"status": 200},
    "client_ip": "127.0.0.1",
    "started_at": '"$(date +%s000)"'
  }'
```

### Through Kong Gateway

Configure your API client to send requests to `http://localhost:8000/api/v1/...` — Kong will automatically log each request to Aegis.

---

## Uploading Your First Spec

```bash
# Get a JWT token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"yourpassword"}' \
  | jq -r .token)

# Upload an OpenAPI spec
curl -X POST http://localhost:8080/api/specs \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@your-openapi.yaml" \
  -F "name=My API" \
  -F "version=v1"
```

---

## Troubleshooting

| Problem | Solution |
|---|---|
| Backend fails to start | Check `DB_HOST`, `DB_USER`, `DB_PASSWORD` in `.env` match PostgreSQL config |
| Flyway migration error | Ensure PostgreSQL is running and the database exists; check `docker logs aegis-postgres` |
| Kong cannot reach backend | Verify backend is healthy with `docker compose ps`; check `aegis-backend` hostname in `kong.yml` |
| 401 on dashboard endpoints | Ensure JWT token is included: `Authorization: Bearer <token>` |
| WebSocket not connecting | Ensure SockJS is not blocked by a proxy; check browser console for CORS errors |
| No alerts appearing | Verify Kong's HTTP log plugin is pointing to `http://aegis-backend:8080/api/traffic` |
