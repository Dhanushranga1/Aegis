# Aegis System Design

## Overview

Aegis is a shadow API discovery platform that detects undocumented HTTP endpoints by comparing Kong Gateway traffic logs against uploaded OpenAPI specifications in real time.

---

## Component Architecture

```
Client (Browser / Postman / SDK)
    |
    | HTTP requests
    v
Kong Gateway (port 8000)
    |                   |
    | Proxied request   | HTTP Log Plugin (metadata only)
    v                   v
Backend API          Aegis Backend (Spring Boot, port 8080)
                        |
                        +-- TrafficController  POST /api/traffic
                        |       |
                        |       v
                        |   TrafficIngestionService
                        |       |-- normalizePath()
                        |       |-- save TrafficLog
                        |       |-- @Async: ReconciliationService.reconcile()
                        |       +-- @Async: SampleCaptureService.captureSampleIfNeeded()
                        |
                        +-- ReconciliationService (async thread pool)
                        |       |-- findActiveByMethodAndPath()
                        |       |-- if NOT found -> upsert ShadowApi
                        |       |-- if found + deprecated -> create DeprecatedUsage
                        |       +-- AlertService.broadcast()
                        |
                        +-- AlertService
                        |       +-- SimpMessagingTemplate -> /topic/alerts (STOMP)
                        |
                        +-- SpecController   POST /api/specs
                        |       +-- SpecParserService (swagger-parser)
                        |
                        +-- DashboardController  GET /api/dashboard/*
                        |
                        +-- SpecGenerationController  POST /api/shadow-apis/*
                                +-- SpecGeneratorService (json-schema-inferrer)
                                +-- LLMService (optional AI)
                        |
                        v
                    PostgreSQL (port 5432)
                        |
                    Next.js Frontend (port 3000)
                        |-- REST polling/fetch for dashboard data
                        +-- WebSocket (STOMP /ws) for real-time alerts
```

---

## Data Model

### Core Tables

| Table | Purpose |
|---|---|
| `users` | Dashboard authentication |
| `api_specs` | Uploaded OpenAPI specifications (raw YAML/JSON) |
| `endpoints` | Parsed endpoints from specs (method + path + deprecated flag) |
| `traffic_logs` | Kong HTTP log entries (raw + normalized path) |
| `shadow_apis` | Detected undocumented endpoints (upserted on each hit) |
| `deprecated_usage` | Traffic events matching deprecated endpoints |

### Auto-Documentation Tables

| Table | Purpose |
|---|---|
| `shadow_api_samples` | Request/response samples captured from shadow API traffic (max 5 per shadow API) |
| `pending_specs` | Auto-generated OpenAPI fragments awaiting user review |

---

## Key Data Flows

### 1. Shadow API Detection

```
Kong logs request -> POST /api/traffic
-> TrafficIngestionService.ingest()
   -> normalizePath (/users/123 -> /users/{id})
   -> save TrafficLog
   -> @Async: ReconciliationService.reconcile()
      -> EndpointRepository.findActiveByMethodAndPath()
      -> NOT FOUND: ShadowApiRepository.upsert()
                    AlertService.broadcastShadowApi()
                    -> WebSocket /topic/alerts
      -> FOUND + deprecated: DeprecatedUsageRepository.save()
                             AlertService.broadcastDeprecatedUsage()
                             -> WebSocket /topic/alerts
```

### 2. OpenAPI Spec Upload

```
User uploads file -> POST /api/specs (multipart)
-> SpecParserService.parseAndStore()
   -> swagger-parser: parse YAML/JSON
   -> save ApiSpec
   -> save Endpoint for each path+method combination
   -> return SpecUploadResponse {endpointsCount, deprecatedCount}
```

### 3. Auto-Documentation

```
Traffic captured for shadow API
-> SampleCaptureService.captureSampleIfNeeded()
   -> if shadow API exists and sample count < 5: save ShadowApiSample

User clicks "Document" -> POST /api/shadow-apis/{id}/generate-spec
-> SpecGeneratorService.generateSpec()
   -> load up to 5 samples
   -> json-schema-inferrer: infer request/response JSON schemas
   -> optional: LLMService.generateDescription() (1-sentence AI description)
   -> save PendingSpec
   -> return PendingSpecResponse

User approves -> POST /api/shadow-apis/pending/{id}/approve
-> SpecGeneratorService.approveSpec()
   -> mark PendingSpec.approved = true
   -> mark ShadowApi.resolved = true
```

---

## Technology Choices

| Decision | Choice | Rationale |
|---|---|---|
| API Gateway | Kong 3.x | Industry standard, excellent HTTP log plugin, declarative config |
| Backend Framework | Spring Boot 3.5 | Mature ecosystem, WebSocket support, JPA integration |
| Database | PostgreSQL 15 | Reliable, JSONB support, excellent indexing |
| Migrations | Flyway | Version-controlled, repeatable, safe |
| OpenAPI Parsing | swagger-parser 2.1.x | Battle-tested, handles YAML/JSON/refs |
| Schema Inference | json-schema-inferrer | No AI required, library-based, fast |
| WebSocket Protocol | STOMP | Supported by Spring and all major JS clients |
| Frontend | Next.js 14 | App router, TypeScript, SSR-ready |
| AI Integration | Optional (Claude/OpenAI/Ollama) | Provider-agnostic, disabled by default |

---

## Performance Considerations

- **Async reconciliation:** `@Async` prevents Kong from waiting for reconciliation to complete
- **Configurable thread pool:** `AsyncConfig` sets core=4, max=16, queue=500
- **Database indexes:** Optimized for path lookups (`normalized_path`) and timestamp ordering
- **Sample cap:** 5 samples per shadow API prevents unbounded storage growth
- **Upsert pattern:** Shadow API records are updated rather than duplicated on repeat hits

---

## Security Model

| Endpoint | Auth Required | Reason |
|---|---|---|
| `POST /api/traffic` | No | Kong calls this from the internal Docker network |
| `POST /api/auth/login` | No | Login endpoint |
| `GET /ws/**` | No | WebSocket handshake (MVP; add auth in V2) |
| All other endpoints | JWT Bearer | Dashboard access requires authentication |
