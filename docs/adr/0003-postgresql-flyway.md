---
status: accepted
date: 2026-12-12
---

# PostgreSQL with Flyway migrations

## Context and problem statement
Orders, stock and reservations need transactional consistency and constraints (e.g. stock never negative).

## Considered options
- PostgreSQL + Flyway
- PostgreSQL + Liquibase
- A document database

## Decision outcome
Chosen option: "PostgreSQL 17 + Flyway SQL migrations", because plain SQL migrations are simple to review and PostgreSQL enforces the integrity rules we need.
Local development uses `compose.yaml`; tests use Testcontainers against the same image.

### Consequences
- Good, because tests run against the real database engine.
- Bad, because Docker is required to run the test suite.
