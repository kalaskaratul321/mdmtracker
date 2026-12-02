# MDM Tracker

Multi-tenant MDM control plane: a React console (`apps/web`) on a Spring Boot +
PostgreSQL API (`apps/api`), per ADR-009 ("Technology stack decision (v1.1)").

| Part | Stack |
| --- | --- |
| `apps/web` | React 19, React Router, Vite, Tailwind, shadcn/Radix. Typed client generated from the API's OpenAPI spec (`openapi-fetch`), OIDC login (`oidc-client-ts`, code + PKCE) |
| `apps/api` | Java 21, Spring Boot 3.5, Spring Security (OAuth2 resource server), Spring Data JPA, Flyway, PostgreSQL 16 |
| `infra/keycloak` | Dev realm `mdm` with the `mdm-console` public client |
| `tools/pocketbase-import` | One-off import of the retired PocketBase prototype data |

## Run locally

```bash
docker compose up -d postgres keycloak   # PostgreSQL :5432, Keycloak :8081
MDM_BOOTSTRAP_OWNER_EMAIL=owner@example.com MDM_BOOTSTRAP_TENANT="Demo organization" \
  mvn -f apps/api/pom.xml spring-boot:run   # API :8080
bun install && npm run dev --prefix apps/web # console :3000
```

Sign in as `owner@example.com` / `ChangeMe-123` (Keycloak asks for a new password).
Other users are provisioned by an owner or admin (`POST /api/v1/users`) and then
created in the IdP with the same verified email.

## API contract

The console's types come from `apps/web/src/api/openapi.json`. After changing the API:

```bash
mvn -f apps/api/pom.xml test -Dtest=OpenApiSpecTest -Dopenapi.out=../web/src/api/openapi.json
npm run api:generate --prefix apps/web
```

See `apps/api/README.md` for roles, security and configuration.
