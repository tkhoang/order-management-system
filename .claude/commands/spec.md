---
description: Write Gherkin scenarios for a feature, then stop for review
argument-hint: <feature description>
---
Write the functional specification for: $ARGUMENTS

1. Read `docs/functional/glossary.md`, `docs/functional/overview.md` and the existing `.feature` files.
2. Add or update scenarios in `src/test/resources/features/`, tagged `@wip`, using only glossary terms. Cover the happy path, business rules and refusals.
3. If a new term is needed, add it to the glossary.
4. Do not write any Kotlin code. Show the scenarios and list open questions, then stop and wait for my review.
