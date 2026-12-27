---
description: Implement one Gherkin scenario with BDD then TDD
argument-hint: <feature file> <scenario name>
---
Implement the scenario: $ARGUMENTS

Follow the workflow in CLAUDE.md strictly, and pause after each step so I can follow the changes:
1. Remove `@wip` from this scenario only. Write its step definitions. Run it and show the failure.
2. Write a failing unit test for the first piece of behaviour. Show the failure.
3. Write the minimum code to pass. Show the green run.
4. Repeat 2–3 until the scenario passes, then refactor.
5. Run `./gradlew ktlintFormat build`.

Never modify an existing test from `main`. If a technical choice is needed, propose an ADR first.
