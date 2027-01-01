<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/jef-logo-dark.svg">
  <img src="docs/assets/jef-logo-light.svg" alt="JËF" height="110">
</picture>

# Jëf – Order Management System

[![CI](https://github.com/tkhoang/order-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/tkhoang/order-management-system/actions/workflows/ci.yml)

*Jëf* means "to act" in Wolof. A personal project: an order management REST API (access control, storage locations, products and stock, orders), built with AI-assisted coding, behaviour-driven development and continuous integration.

## Documentation
- **Functional spec**: executable Gherkin scenarios, see [docs/functional](docs/functional/README.md).
- **Technical decisions**: [Architecture Decision Records](docs/adr/README.md).
- **Agent instructions**: [CLAUDE.md](CLAUDE.md).

## Stack
Kotlin · Spring Boot 4 · PostgreSQL 17 · Flyway · Cucumber · JUnit · Testcontainers · ktlint · GitHub Actions

## Getting started
Requirements: JDK 21 and Docker.

```bash
docker compose up -d          # PostgreSQL on port 5432, Keycloak on http://localhost:8081
./gradlew bootRun             # API on http://localhost:8080
curl localhost:8080/actuator/health
```

To run the API in Docker instead, with live logs in [Dozzle](https://dozzle.dev) on http://localhost:8082:

```bash
./gradlew bootJar
docker compose --profile app up -d --build
```

## Tests and lint
```bash
./gradlew ktlintCheck         # lint (ktlintFormat to fix)
./gradlew build               # compile + unit tests + BDD scenarios (Docker required)
```

## Development workflow
Every feature goes through **spec → BDD → TDD**, one scenario at a time. With Claude Code (terminal or VS Code extension):

| Command | Purpose |
|---|---|
| `/spec <feature>` | Write `@wip` Gherkin scenarios, then stop for review |
| `/implement <file> <scenario>` | Implement one scenario test-first, pausing at each step |
| `/adr <decision>` | Draft an Architecture Decision Record |

Existing tests are immutable: CI fails if a test from `main` is modified or deleted.

## Roadmap
1. ✅ Specification and repository
2. 🚧 API skeleton, PostgreSQL, CI, BDD/TDD tooling
3. V1 features and tests
4. OpenAPI docs, Docker image on GHCR

## License
MIT
