---
status: accepted
date: 2027-01-01
---

# OpenTelemetry for observability, standard output for logs

## Context and problem statement
The API logs its startup but leaves no trace of the requests it handles or refuses. We need to follow what happens during development now, and to be ready for real monitoring (logs, metrics, traces, alerts) without rewriting the application or committing to one monitoring product.

## Considered options
- Spring Boot's OpenTelemetry starter, logs on standard output, monitoring tools added at the first deployment
- The same, with Grafana, Loki, Tempo and Prometheus installed from the start
- Elastic and Kibana, as used in many companies
- Plain logs with a home-made request ID

## Decision outcome
Chosen option: "Spring Boot's OpenTelemetry starter, logs on standard output, tools added later", because OpenTelemetry is an open standard accepted by most monitoring products, and nothing has to be operated before there is something to monitor.

- Each request has a trace ID. It appears on every log line of that request and is returned to the caller in the `X-Trace-Id` header.
- One log line per request: method, path, status, duration and username. Health checks are not logged.
- Access tokens, passwords, query strings and request bodies are never logged. Neither are personal data such as a recipient's name or address.
- Logs go to standard output only: readable text in development, JSON through a Spring Boot setting once deployed. In development, they are read in a terminal, or in Dozzle once the API runs in Docker.
- Nothing is exported until a monitoring tool exists.
- The database is the record of business facts (order history, audit log, batch runs). Telemetry only helps to watch them: it can be sampled, lost or deleted.
- Metrics are never labelled with values that grow without limit, such as an order number.

### Consequences
- Good, because logs, metrics and traces can share one trace ID.
- Good, because changing monitoring product is mostly configuration.
- Good, because other programs can send their own trace ID and be followed across systems.
- Bad, because it adds a dependency before its full benefit is visible.
- Bad, because logs have no search or history until a tool collects them.
- Bad, because usernames in logs are personal data: access and retention must be limited once deployed.
