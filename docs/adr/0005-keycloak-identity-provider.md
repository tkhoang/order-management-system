---
status: accepted
date: 2026-12-27
---

# Keycloak as identity provider

## Context and problem statement
The API needs authenticated users with one or more of four roles. We must decide who stores credentials, handles login and issues tokens. The project is also a security demonstrator, and may later gain a front-end or a second application sharing the same login.

## Considered options
- Keycloak issues tokens; the API is an OAuth2 resource server (Spring Security)
- Spring Security only: the API stores password hashes and issues its own JWTs
- A hosted identity provider (e.g. Auth0)

## Decision outcome
Chosen option: "Keycloak + Spring Security resource server", because credentials never reach our code, it relies on standard protocols (OAuth2, OpenID Connect), and it runs locally and in tests without a third-party account.

- Keycloak owns user accounts, credentials, login, tokens and role assignment. V1 has no `/users` endpoint: an `ADMIN` manages accounts in the Keycloak admin console. Self-registration is disabled.
- The API validates each access token (signature, expiry, issuer, audience), keeps no session, and denies every endpoint by default. Only the health endpoint is public.
- A user may have several roles, and their permissions add up. Keycloak allows accounts without any of our roles, so the API refuses those users.
- The API owns authorisation: role permissions, and later location restrictions and the audit log.
- The realm configuration is versioned in the repository. Its demo users and passwords are for local development and tests only.

### Consequences
- Good, because password storage, reset, lockout and multi-factor authentication are not ours to write.
- Good, because the API is stateless and can run as several instances.
- Good, because another application can share the same login.
- Bad, because there is an extra server to run, configure, secure and upgrade. This is more than V1 strictly needs.
- Bad, because tests need a Keycloak container and will be slower.
- Bad, because a disabled user or changed role only takes effect in the API when the current access token expires. Access tokens therefore live 5 minutes.
