# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project rules

- Do not write comments or Javadoc in code, including class-level docblocks. This overrides any global rule that asks for them.

## What this repository is

Rangiffler: a travel-photo app used as the system under test in the QA.GURU Java Advanced (Playwright) course. The services are given; the lessons build the E2E test suite in `rfr-e2e`. Module documentation is in Russian: before changing a module, read the files linked in its Docs column. This file holds only what spans several modules.

| Module | Role | Port | Docs |
|---|---|---|---|
| `rfr-auth` | Spring Authorization Server (OAuth 2.1 / OIDC), Thymeleaf login and register pages | 9001 | [README](rfr-auth/README.md), [CLAUDE.md](rfr-auth/CLAUDE.md) |
| `rfr-api` | Spring for GraphQL backend, OAuth 2.0 resource server | 8081 (`/graphql`, `/graphiql`) | [README](rfr-api/README.md), [CLAUDE.md](rfr-api/CLAUDE.md) |
| `rfr-gql-client` | React 19 + Vite + Apollo + MUI SPA (npm project, not part of the Gradle build) | 3001 | [README](rfr-gql-client/README.md) |
| `rfr-e2e` | JUnit 6 + Playwright Java + Allure 3 tests (UI tests with page objects and database fixtures) | — | [CLAUDE.md](rfr-e2e/CLAUDE.md) |

Stack: Java 25 toolchain, Gradle 9.7.1 wrapper, Spring Boot 4.1.1 (Jackson 3, package `tools.jackson`), MySQL 8.4, Lombok.

## Commands

Local environment (`rfr-api` has no JWT decoder of its own, so Spring Boot fetches the JWKS from `rfr-auth` on the first request rather than at startup):

```bash
docker compose up -d --wait         # MySQL 8.4 in Docker on 3306, root/secret; waits for the healthcheck
./gradlew runAll                    # rfr-auth (9001) and rfr-api (8081) together; needs org.gradle.parallel=true from gradle.properties
./gradlew :rfr-auth:bootRun         # or one backend at a time: 9001
./gradlew :rfr-api:bootRun          # 8081
cd rfr-gql-client && npm i && npm run dev   # 3001
bash ports.sh                       # kill -9 whatever listens on 9001, 8081, 3001
```

Build all Gradle modules: `./gradlew build`. Run all E2E tests against the running stack: `./gradlew e2e` (always reruns, no `--rerun-tasks` needed). Module-specific commands are in the module docs.

## Architecture

### Authentication flow across services

1. The SPA runs Authorization Code + PKCE against `rfr-auth` as the public client `client` (no secret; with `scope=openid` there is no consent screen). The redirect URI `http://localhost:3001/authorized` is fixed in `rfr-auth/src/main/resources/application.yaml`, so the front must stay on port 3001.
2. `AccessTokenCustomizer` in `rfr-auth` adds `aud=rangiffler-api` and an `authorities` claim to the access token.
3. The SPA keeps tokens in `localStorage` and sends only the access token to `rfr-api` as `Authorization: Bearer`. No refresh token is issued; on 401 the client clears the session.
4. `rfr-api` (`RangifflerApiConfiguration`) validates the JWT against issuer `http://localhost:9001` and audience `rangiffler-api`, maps the `authorities` claim to authorities without a prefix, and enforces access with `@PreAuthorize("hasAuthority('read'|'write')")` on controllers (users get both from the `authority` table in `rfr-auth`). `POST /graphql` itself is `permitAll` at the HTTP layer.
5. Logout revokes the access token via `/oauth2/revoke` (custom public-client revocation provider in `rfr-auth`) and then calls OIDC `/connect/logout`.

There is no user sync between services: `rfr-api` creates its own user profile on the first `Query.user` for the JWT subject.

### Data

Each service owns its own MySQL schema (`rangiffler-auth`, `rangiffler-api`), created on connect (`createDatabaseIfNotExist=true`) and migrated by Flyway from `db/migration/<schema>`. Hibernate `ddl-auto` is `none`: schema changes go through a new Flyway migration.
