# Architecture Decision Records

Technical and architectural choices are recorded as ADRs using the [MADR](https://adr.github.io/madr/) template.

- One decision per file: `NNNN-title-in-kebab-case.md`.
- An accepted ADR is never rewritten. To change a decision, write a new ADR that supersedes it and update the old one's status.
- Copy [`template.md`](template.md) to start a new one, or run `/adr` in Claude Code.

| ADR | Decision | Status |
|---|---|---|
| [0001](0001-record-architecture-decisions.md) | Record architecture decisions | Accepted |
| [0002](0002-kotlin-spring-boot.md) | Kotlin and Spring Boot for the backend | Accepted |
| [0003](0003-postgresql-flyway.md) | PostgreSQL with Flyway migrations | Accepted |
| [0004](0004-bdd-tdd-immutable-tests.md) | Gherkin as living spec, TDD, immutable tests | Accepted |
| [0005](0005-keycloak-identity-provider.md) | Keycloak as identity provider | Accepted |
| [0007](0007-opentelemetry-observability.md) | OpenTelemetry for observability, standard output for logs | Accepted |
