# Production Orders API

A production-order management REST API built with **Java 21 and Spring Boot 3**, modelled on real
factory workflows: products and stock, multi-item production orders, an audited status workflow and
role-based access for the people who run production.

## Features

- **Authentication & authorisation** — registration/login with BCrypt-hashed passwords, stateless JWT
  bearer tokens, and role-based access (`ADMIN`, `MANAGER`, `OPERATOR`, `VIEWER`) enforced with
  Spring Security method security. The first registered account becomes `ADMIN`; later
  self-registrations are read-only `VIEWER`s.
- **Products & stock** — CRUD with unique SKUs, search + pagination, soft deactivation, manual stock
  adjustments, and optimistic locking (`@Version`) so concurrent edits cannot silently overwrite
  each other.
- **Production orders** — multi-item orders with duplicate lines merged, unit-price snapshots and a
  computed total; filtering by status, priority, free text and overdue flag via JPA Specifications.
- **Status workflow (state machine)** — `DRAFT → CONFIRMED → IN_PRODUCTION → QUALITY_CHECK →
  COMPLETED`, with `ON_HOLD` (resumes to the exact stage it came from), rework
  (`QUALITY_CHECK → IN_PRODUCTION`) and `CANCELLED`. Illegal transitions are rejected with `422`.
- **Stock reservation** — confirming an order atomically reserves stock (insufficient stock blocks
  confirmation), completing consumes the reservation, cancelling releases it.
- **Audit trail** — every status change is recorded with who, when and why.
- **Dashboard** — order counts by status, overdue orders, low-stock products, inventory value.
- **API quality** — Bean Validation, RFC 7807 `ProblemDetail` error responses, OpenAPI/Swagger UI,
  Flyway database migrations, Actuator health endpoint.
- **Delivery** — multi-stage Dockerfile (non-root runtime), Docker Compose with PostgreSQL and a
  healthcheck, GitHub Actions CI running the full test suite on every push/PR.

## Tech stack

Java 21 · Spring Boot 3.3 · Spring Web · Spring Data JPA / Hibernate · Spring Security · JWT (JJWT) ·
PostgreSQL · Flyway · Bean Validation · springdoc-openapi · JUnit 5 · MockMvc · Docker · GitHub Actions

## Run it

With Docker (API + PostgreSQL, seeded demo data in the `dev` profile):

```bash
docker compose up --build
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Seeded admin: `admin` / `admin123` (dev profile only — change before any real deployment)

Or locally with Maven against your own PostgreSQL:

```bash
DB_URL=jdbc:postgresql://localhost:5432/production_orders \
DB_USERNAME=production DB_PASSWORD=production \
JWT_SECRET=a-long-random-secret-at-least-32-characters \
mvn spring-boot:run
```

## Tests

```bash
mvn verify
```

Unit tests cover the status state machine and JWT handling; MockMvc integration tests run the full
workflow against an in-memory database: authentication, role enforcement, stock reservation/release/
consumption, illegal transitions, validation and duplicate-SKU handling.

## Example flow

```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | jq -r .token)

curl -X POST localhost:8080/api/products -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"sku":"PANEL-OAK","name":"Oak Panel","unitPrice":100.00,"initialStock":50}'

curl -X POST localhost:8080/api/orders -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Kitchen doors","customerName":"Hotel Aegean","priority":"HIGH",
       "dueDate":"2027-01-15","items":[{"productId":1,"quantity":10}]}'

curl -X POST localhost:8080/api/orders/1/transitions -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"targetStatus":"CONFIRMED","reason":"Materials available"}'
```

## Architecture

Layered design: `web` (controllers + DTO records) → `service` (business rules, transactions) →
`repository` (Spring Data JPA) → `domain` (JPA entities and the status state machine), with
`security` (JWT filter, security filter chain) and `config` (OpenAPI, dev seed data) alongside.
Entities are never exposed directly over the API; DTOs define the contract.
