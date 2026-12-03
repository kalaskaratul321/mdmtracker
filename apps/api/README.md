# mdm-api

Spring Boot 3 / Java 21 control-plane API for MDM Tracker, backed by PostgreSQL.
It replaces the PocketBase prototype backend (see ADR-009 in the Solution Architecture
Document v2, "Technology stack decision (v1.1)").

## What maps to what

| PocketBase prototype | Spring Boot |
| --- | --- |
| `pb_migrations/*` collections | Flyway `src/main/resources/db/migration` |
| Collection API rules (`listRule`, `createRule`, …) | Spring Security `@PreAuthorize` (`security/Roles`) + tenant-scoped repositories |
| `users.tenant`, `users.role` | `app_user` table; tenant and role come from our DB, never from the browser |
| `users.createRule = null` (closed signup) | Only provisioned users get a principal; `POST /api/v1/users` for admins |
| `mdm-audit.pb.js` hook | `AuditService.record(...)` in the same transaction (`Propagation.MANDATORY`) |
| Published policy immutability (hook) | `Policy.publish()/edit()` domain rule + DB trigger backstop |
| Command approval (state update rule) | `POST /api/v1/commands/{id}/approve` |
| Device registration | `POST /api/v1/devices`, `PUT /api/v1/devices/{id}` |
| `mdm_audit` has no update/delete rule | No update/delete in the repository + append-only DB trigger |

## Roles

| Role | Read tenant data | Create / change | Tenant settings |
| --- | --- | --- | --- |
| owner | yes | yes | yes |
| admin | yes | yes (cannot grant owner) | no |
| security, helpdesk, auditor | yes | no | no |
| employee | own profile and tenant name only | no | no |

## API

Base path `/api/v1`. OpenAPI at `/v3/api-docs`, Swagger UI at `/swagger-ui.html`.
Errors use `{ code, message, fieldErrors, correlationId }`. Every response carries
`X-Correlation-Id`, which is also stored on the audit events it produced.
`POST /api/v1/commands` honours an `Idempotency-Key` header.

## Authentication

The API is an OAuth2 resource server. It validates JWTs from the OIDC issuer in
`MDM_OIDC_ISSUER_URI` (audience `MDM_OIDC_AUDIENCE`). On first sign-in the token's
`sub` is bound to the provisioned user with the same email, but only when the IdP
reports `email_verified = true`. After that, only that subject can act as the user.

The first owner is created on an empty database from `MDM_BOOTSTRAP_OWNER_EMAIL`
and `MDM_BOOTSTRAP_TENANT`.

## Run locally

```bash
docker compose -f ../../docker-compose.yml up -d postgres keycloak
mvn spring-boot:run
```

## Tests

`mvn test` runs integration tests against PostgreSQL with Testcontainers. Without
Docker, point them at a database you own (it is truncated between tests):

```bash
MDM_TEST_DB_URL=jdbc:postgresql://localhost:5432/mdm_test MDM_TEST_DB_USER=postgres mvn test
```

Regenerate the OpenAPI document used by the web console:

```bash
mvn test -Dtest=OpenApiSpecTest -Dopenapi.out=../web/src/api/openapi.json
```

## Configuration

| Variable | Default |
| --- | --- |
| `MDM_DB_URL`, `MDM_DB_USER`, `MDM_DB_PASSWORD` | `jdbc:postgresql://localhost:5432/mdm`, `mdm`, `mdm` |
| `MDM_OIDC_ISSUER_URI` | `http://localhost:8081/realms/mdm` |
| `MDM_OIDC_AUDIENCE` | `mdm-api` |
| `MDM_CORS_ORIGINS` | `http://localhost:3000` |
| `MDM_BOOTSTRAP_TENANT`, `MDM_BOOTSTRAP_OWNER_EMAIL`, `MDM_BOOTSTRAP_OWNER_NAME` | empty (no bootstrap) |
| `MDM_REQUIRE_INDEPENDENT_APPROVER` | `false` (requester may approve, as in the prototype) |
