# Order Management System

Projet personnel : une API de gestion de commandes (droits d'accès, emplacements, produits, commandes), développée en codage assisté par IA avec intégration continue.

## Statut
🚧 Étape 2 – Socle technique et CI. Spécification : [docs/SPEC-V1.md](docs/SPEC-V1.md).

## Stack
Kotlin · Spring Boot 4 · PostgreSQL 17 · Flyway · Gradle · Testcontainers · ktlint · GitHub Actions

## Démarrer en local
Prérequis : JDK 21 et Docker.

```bash
docker compose up -d          # PostgreSQL sur le port 5432
./gradlew bootRun             # API sur http://localhost:8080
curl localhost:8080/actuator/health
```

## Tests et lint
```bash
./gradlew ktlintCheck         # lint (ktlintFormat pour corriger)
./gradlew build               # compilation + tests (Docker requis pour Testcontainers)
```

## Feuille de route
1. Spécification V1 et dépôt
2. Socle de l'API, PostgreSQL via Docker Compose, CI GitHub Actions
3. V1 fonctionnelle et tests
4. Documentation OpenAPI, badges CI, image Docker sur GHCR

## Licence
MIT
