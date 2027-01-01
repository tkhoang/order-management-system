# Order Management System – agent instructions

## Read before coding
1. `docs/functional/` – overview and glossary. Use glossary terms in code, API and scenarios.
2. `src/test/resources/features/*.feature` – the functional spec. Code exists only to make a scenario pass.
3. `docs/adr/` – accepted technical decisions. Do not contradict an accepted ADR; propose a new one instead.

## Workflow: one scenario at a time (BDD → TDD)
1. **Spec**: write or update scenarios in a `.feature` file. Stop and ask the owner to review them before writing code.
2. **Red (BDD)**: remove `@wip` from the scenario, write step definitions in `src/test/kotlin/.../bdd/`, run it, see it fail.
3. **Red (TDD)**: write a failing unit test for the smallest piece of behaviour needed.
4. **Green**: write the minimum code to pass it. Repeat 3–4 until the scenario passes.
5. **Refactor**: clean up with all tests green.
6. Run `./gradlew ktlintFormat build` before committing.

## Rules
- **Never modify, rename or delete an existing test** in `src/test/kotlin` that exists on `main`. Add a new test instead. CI fails otherwise.
- Tests you created in the current branch may still change until merged.
- Never weaken an assertion, skip, or `@Disabled` a test to get green.
- A significant technical choice (library, pattern, schema strategy) requires a new ADR in `docs/adr/` from `template.md`.
- All documentation, code, comments and commit messages are in English.
- Keep each change small: one scenario or one module per commit.

## Commands
- `docker compose up -d` – local PostgreSQL and Keycloak
- `./gradlew bootRun` – run the API
- `./gradlew bootJar && docker compose --profile app up -d --build` – run the API in Docker, with live logs in Dozzle on port 8082
- `./gradlew build` – lint is separate: `./gradlew ktlintCheck`
- `./gradlew test --tests '*CucumberSuite'` – BDD scenarios only

## Stack
Kotlin 2.5 · Spring Boot 4.2 · JDK 21 · PostgreSQL 17 · Flyway · Cucumber 8 · JUnit · Testcontainers · ktlint
