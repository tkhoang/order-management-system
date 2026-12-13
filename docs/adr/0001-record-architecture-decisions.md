---
status: accepted
date: 2026-12-13
---

# Record architecture decisions

## Context and problem statement
The project is built with AI coding agents. Agents and humans need the reasons behind technical choices, not only the code, to avoid reopening settled questions.

## Considered options
- Architecture Decision Records (MADR) in the repository
- A wiki outside the repository
- No formal record

## Decision outcome
Chosen option: "MADR files in `docs/adr/`", because they are versioned with the code, reviewed in pull requests, and readable by agents.

### Consequences
- Good, because every significant choice has a short, findable rationale.
- Bad, because it adds a small writing step to each structural decision.
