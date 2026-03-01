# Aegis: Shadow API Discovery Platform

A real-time API governance platform that detects undocumented endpoints by analyzing Kong Gateway traffic logs and comparing them against OpenAPI specifications.

## Overview

Aegis addresses the security and governance challenges created by AI-generated and ad-hoc code that bypasses API documentation. It provides:

- Real-time shadow API detection via Kong Gateway traffic analysis
- Deprecated endpoint usage tracking
- Automatic OpenAPI specification generation from captured traffic samples
- WebSocket-based real-time alerting dashboard

## Architecture

```
Client → Kong Gateway → (proxied to your API)
                     → (HTTP log plugin) → Aegis Backend (Spring Boot)
                                               → Reconciliation Engine
                                               → WebSocket Broadcast
                                               → PostgreSQL
                                               ← Next.js Dashboard
```

Components:
- **Kong Gateway**: Traffic interception and log forwarding via HTTP log plugin
- **Spring Boot Backend**: Traffic analysis, OpenAPI reconciliation, alert broadcasting
- **PostgreSQL**: Persistent storage for traffic logs, specs, and shadow API records
- **Next.js Frontend**: Real-time dashboard with WebSocket alert integration

For detailed architecture documentation, see [docs/architecture/system-design.md](docs/architecture/system-design.md).

## Quick Start

### Prerequisites

- Java 17+
- Node.js 18+
- Docker and Docker Compose
- Maven 3.8+

### One-Command Setup (Docker)

```bash
cp infrastructure/.env.example .env
# Edit .env with your preferred credentials
docker compose -f infrastructure/docker-compose.yml up
```

Services will be available at:
- Dashboard: http://localhost:3000
- Backend API: http://localhost:8080
- Kong Gateway: http://localhost:8000
- PostgreSQL: localhost:5432

### Local Development Setup

See [docs/setup/installation.md](docs/setup/installation.md) for the full local development setup guide.

## Usage

### 1. Upload an OpenAPI Specification

Upload your existing OpenAPI 3.0 spec (YAML or JSON) via the dashboard or API:

```bash
curl -X POST http://localhost:8080/api/specs \
  -H "Authorization: Bearer <token>" \
  -F "file=@openapi.yaml" \
  -F "name=My API" \
  -F "version=v1"
```

### 2. Route Traffic Through Kong

Configure your API clients to send requests through Kong Gateway on port 8000. Kong's HTTP log plugin automatically forwards traffic metadata to Aegis.

### 3. Monitor the Dashboard

Open http://localhost:3000 to view:
- Real-time shadow API alerts
- Deprecated endpoint usage statistics
- Full traffic summary

### 4. Document Shadow APIs

When Aegis detects an undocumented endpoint, click "Document" in the dashboard to automatically generate an OpenAPI spec fragment from captured traffic samples. Review and approve it to add it to your official specification.

## API Reference

| Endpoint | Method | Description |
|---|---|---|
| `/api/traffic` | POST | Kong HTTP log plugin destination (internal) |
| `/api/specs` | POST | Upload an OpenAPI specification |
| `/api/dashboard/summary` | GET | Traffic and alert summary statistics |
| `/api/dashboard/shadow-apis` | GET | List of detected shadow APIs |
| `/api/dashboard/deprecated-usage` | GET | Deprecated endpoint usage records |
| `/api/shadow-apis/{id}/generate-spec` | POST | Generate OpenAPI fragment for a shadow API |
| `/api/shadow-apis/pending/{id}/approve` | POST | Approve and merge a generated spec |
| `ws://localhost:8080/ws` | WebSocket | STOMP endpoint for real-time alerts |

## Development

See [docs/guides/development.md](docs/guides/development.md) for the development workflow, testing strategy, and coding standards.

## Testing

```bash
# Backend unit and integration tests
cd backend && mvn test

# Frontend tests
cd frontend && npm test
```

## Deployment

See [docs/guides/deployment.md](docs/guides/deployment.md) for production deployment procedures.

## Contributing

Please read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting pull requests.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
