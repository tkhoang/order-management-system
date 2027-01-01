# Product overview

## Goal
A REST API to manage products stored in locations and to track orders until delivery, with role-based access control.

## In scope (V1)
- Access control: authentication (JWT issued by Keycloak), user accounts managed in Keycloak, four roles, per-location restrictions, audit log.
- Locations: warehouse → zone → bin hierarchy.
- Products and stock: catalogue, stock per (product, location), movements history.
- Orders: lifecycle CREATED → SHIPPED → DELIVERED, or CREATED → CANCELLED; stock reservation.

## Out of scope (V1)
Payment, invoicing, front-end, multi-currency, carriers.

## Open questions
- Reusable **Customer** entity, or a plain **recipient** (name + delivery address) per order? Scenarios currently assume a recipient.

## Non-functional requirements
- REST/JSON API documented with OpenAPI.
- PostgreSQL with versioned migrations.
- Pagination and filters (status, dates, location) on every list.
- Every request can be followed through a request log and a trace ID.
