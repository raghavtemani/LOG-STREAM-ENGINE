<<<<<<< HEAD
# LogStream Engine — PROD-184

A full-stack log aggregation and observability prototype built to the supplied PRD.

## Stack
- Frontend: React + TypeScript + Vite
- Backend: Java 21, Spring Boot 3.4, Spring Security, JWT, Spring Data JPA
- Metadata: PostgreSQL
- Search/indexing: Elasticsearch
- Cache: Redis
- Processing: bounded Spring `@Async` thread pool (no Kafka)
- Delivery: Docker Compose

## Start
Requirements: Docker Desktop / Docker Engine with Compose.

```bash
docker compose up --build
```

Open:
- Dashboard: http://localhost:5173
- API + Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

Demo account:
- email: `admin@logstream.local`
- password: `LogStream@123`

The demo account is created on first backend startup. Change credentials and JWT secret before any non-local deployment.

## Main workflow
1. Sign in using the demo account.
2. Open **Sources** and create a log source.
3. Use **Ingest** to submit a JSON log or a batch.
4. Logs are validated, normalized, sampled, queued to a bounded async executor, persisted to PostgreSQL and indexed in Elasticsearch.
5. Use **Explorer** to search and filter logs.
6. Use **Live** to receive new indexed log events over Server-Sent Events.
7. Use **Analytics** to view severity counts and ingestion statistics.

## Ingest API
`POST /api/v1/logs/ingest` (JWT required)

```json
{
  "sourceName": "checkout-api",
  "service": "checkout",
  "environment": "development",
  "level": "ERROR",
  "message": "Payment gateway timeout",
  "traceId": "trace-123",
  "timestamp": "2026-11-20T12:00:00Z",
  "metadata": {"region": "ap-south-1"}
}
```

Batch:
`POST /api/v1/logs/ingest/batch` with a JSON array of the same shape.

## API overview
- `POST /api/auth/login`
- `GET /api/v1/logs`
- `POST /api/v1/logs/ingest`
- `POST /api/v1/logs/ingest/batch`
- `GET /api/v1/logs/stats`
- `GET /api/v1/logs/stream` (SSE)
- `GET/POST /api/v1/sources`
- `GET/PUT /api/v1/settings/sampling`
- `GET /api/v1/alerts`
- `GET /api/v1/health`

Swagger provides request/response schemas.

## Important prototype limitations
This is a functional educational prototype, not an enterprise-scale distributed logging service. It uses a single Spring Boot process and bounded in-memory queue. It does not claim Kafka-level durability or distributed ingestion. If the process stops before queued work is persisted, queued records can be lost. Elasticsearch is the search index; PostgreSQL is the metadata and durable log record store. Production deployment needs TLS, secret management, backups, retention policy enforcement, rate limits, audit logging, and hardened account provisioning.

## Sampling
Sampling is configurable by severity. ERROR and FATAL records are always retained by default. Other severities use a percentage probability. A dropped-by-sampling counter is exposed in stats.

## Thread pool / backpressure
The async executor has a fixed worker count and bounded queue (configurable in `application.yml`). When the queue is full, ingestion returns HTTP 429 rather than silently accepting unlimited work. Tune `core-pool-size`, `max-pool-size`, and `queue-capacity` under measured load.

## Development without Docker
Run PostgreSQL, Elasticsearch 8.15, and Redis locally, then:
```bash
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev
```
Set the environment variables documented in `docker-compose.yml`.
=======
# LOG-STREAM-ENGINE
Log Stream Engine is a real-time log processing and monitoring system designed to collect, process, analyze, and stream application logs efficiently. It helps developers monitor system activities, identify errors, detect anomalies, and gain actionable insights through structured log data.
>>>>>>> fcb3c2f34e6898844f0e67871af2e9bbcf0a1669
