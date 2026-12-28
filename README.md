# PLMS Backend — Personal Loan Management System

Spring Cloud microservices for a role-aware personal-loan lifecycle: onboarding, products,
applications, eligibility, synthetic credit, document verification, maker-checker approval,
simulated disbursement, EMI schedule, repayments, notifications and audit.

Stack: Java 21, Spring Boot 4.1.2, Spring Security 7, Spring Cloud 2025.1.5 (Eureka, Gateway,
OpenFeign), Spring Data JPA / Hibernate 7, MySQL 8, Flyway, JWT (HS256).

> Training reference. Uses synthetic data and simulated financial integrations. Not a production
> lending or compliance system.

## Services and ports

| Module | Port | Database | Owns |
|---|---|---|---|
| eureka-server | 8761 | - | Service registry |
| api-gateway | 8080 | - | Single entry point, routing, CORS |
| auth-service | 8081 | auth_db | Users, roles, JWT, refresh rotation, password reset |
| customer-service | 8082 | customer_db | Customer profile and income data |
| product-service | 8083 | product_db | Loan products, EMI quote |
| application-service | 8084 | application_db | Application lifecycle, state machine, history |
| eligibility-service | 8085 | eligibility_db | Versioned, configurable eligibility rules |
| credit-service | 8086 | credit_db | Synthetic credit bureau adapter |
| document-service | 8087 | document_db | Private document upload, verification |
| approval-service | 8088 | approval_db | Recommendations, maker-checker decisions |
| disbursement-service | 8089 | disbursement_db | Idempotent simulated transfer |
| loan-account-service | 8090 | loan_account_db | Loan account, EMI schedule, repayments, overdue, closure |
| notification-service | 8091 | notification_db | Customer inbox, mock delivery |
| audit-service | 8092 | audit_db | Append-only audit events, reports |

`plms-common` is a shared library (JWT validation, error handling, correlation id, EMI calculator).

## Prerequisites

- JDK 21, Maven 3.9+
- MySQL 8 (HeidiSQL works as a client).
- Node 20+ (for the frontend, shipped separately)

## Run option A — Docker Compose (everything)

```bash
cp .env.example .env            # adjust secrets
mvn -q clean package -DskipTests
docker compose build
docker compose up
```

MariaDB, Eureka, the gateway and all 12 services start together. The MariaDB container creates the
12 schemas on first boot (see `docker/initdb`). Gateway is on http://localhost:8080, Eureka
dashboard on http://localhost:8761.

## Run option B — Local (your own MariaDB)

1. Create the 12 databases (the names in the case study), e.g. in HeidiSQL run
   `docker/initdb/01-create-databases.sql`.
2. Set credentials if not root/root:
   ```bash
   export DB_HOST=localhost DB_PORT=3306 DB_USER=root DB_PASSWORD=yourpass
   export JWT_SECRET=change-me-at-least-32-bytes-long-secret-0123456789
   ```
3. Start Eureka, then the gateway, then the services (each in its own terminal):
   ```bash
   mvn -q -pl eureka-server spring-boot:run
   mvn -q -pl api-gateway spring-boot:run
   mvn -q -pl auth-service spring-boot:run
   # ...repeat for the other services
   ```
   Flyway creates each service's tables and seed data on startup.

The same `JWT_SECRET` must be set for every service (auth signs tokens; each service validates them).

## Seeded accounts

Flyway seeds staff/admin in `auth_db`. Demo password for all: `Password@123`.

| Email | Role |
|---|---|
| admin@plms.local | ADMIN |
| officer@plms.local | LOAN_OFFICER |
| analyst@plms.local | CREDIT_ANALYST |
| verifier@plms.local | DOCUMENT_VERIFIER |
| approver@plms.local | LOAN_APPROVER |
| finance@plms.local | FINANCE_OFFICER |

Register customers through `POST /api/v1/auth/register`. Change the seeded hashes before any shared use.

## Security model

- Stateless JWT. Access token (15 min) carries subject, email and roles; refresh token is opaque,
  stored hashed, rotated on every refresh, revoked on logout and password change.
- Every service validates the token independently and enforces role **and** resource-ownership
  checks server-side. The gateway routes and applies CORS; it is not the only line of defence.
- Passwords are BCrypt-hashed and never logged. Documents are stored in a private directory, never
  under a web-served path.

## End-to-end flow (how the services compose)

Cross-service orchestration is driven by the client (the React app) calling each service through
the gateway; the only backend-to-backend call is application-service → product-service (Feign) to
validate and snapshot product terms at submit. This keeps services decoupled and is called out as a
deliberate training choice.

1. Customer registers, logs in, completes profile (`customer-service`).
2. Customer browses products and previews EMI (`product-service`).
3. Customer creates a draft, fills the wizard, submits — terms are snapshotted (`application-service`).
4. Staff request eligibility (`eligibility-service`) and synthetic credit (`credit-service`).
5. Customer uploads documents; a verifier decides (`document-service`).
6. An officer/analyst recommends; a different approver decides — maker-checker (`approval-service`),
   then the application status is advanced (`application-service` `POST /applications/{id}/status`).
7. Finance runs an idempotent disbursement (`disbursement-service`), then creates the loan account
   and EMI schedule (`loan-account-service`).
8. Customer makes idempotent repayments; finance tracks overdue and closes the loan
   (`loan-account-service`). Events can be recorded in `audit-service`; the customer inbox lives in
   `notification-service`.

## Key endpoints (through the gateway, base `http://localhost:8080`)

- Auth: `POST /api/v1/auth/register|login|refresh|logout`, `POST /api/v1/auth/password-reset/request|confirm`
- Customer: `GET|PUT /api/v1/customers/me`
- Product: `GET /api/v1/loan-products`, `GET /api/v1/loan-products/{id}`, `POST /api/v1/emi/quote`
- Application: `POST /api/v1/applications`, `PATCH /api/v1/applications/{id}`,
  `POST /api/v1/applications/{id}/submit|withdraw|status`, `GET /api/v1/applications/{id}`,
  `GET /api/v1/applications?mine=true|status=SUBMITTED`, `GET /api/v1/applications/{id}/history`
- Eligibility: `POST /api/v1/eligibility/evaluations`, `GET /api/v1/eligibility/assessments?applicationId=`
- Credit: `POST /api/v1/credit-assessments`, `GET /api/v1/credit-assessments?applicationId=`
- Documents: `POST /api/v1/documents` (multipart), `POST /api/v1/documents/{id}/decision`,
  `GET /api/v1/documents?applicationId=`, `GET /api/v1/documents/queue`, `GET /api/v1/documents/{id}/download`
- Approval: `POST /api/v1/approvals/{applicationId}/recommendation|decision`, `GET /api/v1/approvals/{applicationId}`
- Disbursement: `POST /api/v1/disbursements` (Idempotency-Key header), `GET /api/v1/disbursements?applicationId=`
- Loan account: `POST /api/v1/loan-accounts`, `GET /api/v1/loan-accounts/{id}`,
  `GET /api/v1/loan-accounts/{id}/schedule`, `GET /api/v1/loan-accounts/mine`,
  `GET /api/v1/loan-accounts/overdue`, `POST /api/v1/loan-accounts/{id}/closure`
- Repayment: `POST /api/v1/repayments` (Idempotency-Key header)
- Notifications: `POST /api/v1/notifications`, `GET /api/v1/notifications`, `GET /api/v1/notifications/unread-count`
- Audit: `POST /api/v1/audit-events`, `GET /api/v1/audit-events`, `GET /api/v1/reports/audit`

## Error shape

```json
{ "timestamp": "...", "status": 409, "code": "INVALID_STATE_TRANSITION",
  "message": "...", "correlationId": "...", "fieldErrors": [] }
```

## Notes and deliberate scope choices

- Flyway owns the schema; Hibernate `ddl-auto` is `none`.
- Idempotency is enforced with unique keys on disbursement and repayment.
- The synthetic credit bureau and bank/payment adapters are deterministic per id and include
  simulated failure and timeout outcomes so reconciliation and manual-review paths are exercisable.
- Resilience4j is on the classpath for the one Feign path; the call also fails safe with a clear error.
- Client-driven orchestration (rather than a saga) is used for cross-service flows, by design, for a
  training-grade capstone.
