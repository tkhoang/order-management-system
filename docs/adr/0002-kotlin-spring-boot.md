---
status: accepted
date: 2026-12-12
---

# Kotlin and Spring Boot for the backend

## Context and problem statement
We need a backend stack for a REST API with a relational database, that is pleasant to write and relevant on a public portfolio.

## Considered options
- Kotlin + Spring Boot
- TypeScript + NestJS

## Decision outcome
Chosen option: "Kotlin + Spring Boot (Spring Boot 4, Kotlin 2, JDK 21, Gradle Kotlin DSL)", because it is widely used in industry, strongly typed, and has first-class testing support (Testcontainers, MockMvc).

### Consequences
- Good, because of a mature ecosystem for security, persistence and OpenAPI.
- Bad, because a future web front-end will be in a different language. The front-end stack is still open.
