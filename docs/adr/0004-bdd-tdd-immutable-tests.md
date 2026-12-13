---
status: accepted
date: 2026-12-13
---

# Gherkin as living spec, TDD, and immutable tests

## Context and problem statement
Functional documentation is the most important artefact of the project, and AI agents write most of the code. We need a spec that agents can read, that is verified automatically, and tests that agents cannot weaken to make code pass.

## Considered options
- Gherkin `.feature` files run by Cucumber, plus unit tests written test-first
- Prose specification in Markdown plus unit tests
- Unit tests only

## Decision outcome
Chosen option: "Gherkin + Cucumber (BDD) for behaviour, JUnit test-first (TDD) for units, existing tests immutable".

- Every feature starts as scenarios in `src/test/resources/features/`, reviewed before any code.
- Each scenario is implemented outside-in: failing scenario → failing unit test → code → green → refactor.
- Unimplemented scenarios carry `@wip` and are excluded from the build.
- Once merged, files in `src/test/kotlin` are never modified, renamed or deleted. CI enforces it (`scripts/check-test-immutability.sh`); only the owner can bypass it with the `test-change-approved` label.

### Consequences
- Good, because the spec is executable and cannot drift from the code.
- Good, because agents cannot "fix" a failing test by rewriting it.
- Bad, because a badly designed test stays forever unless explicitly approved; tests must be reviewed carefully before merge.
