# Glossary

Use these terms, and only these, in scenarios, code, and API.

| Term | Definition |
|---|---|
| **User** | A person who authenticates to the API. Has one or more roles. |
| **Role** | `ADMIN`, `MANAGER`, `OPERATOR` or `VIEWER`. Defines allowed actions. |
| **User account** | A user's identity, credentials and roles, held by the identity provider. Created only by an `ADMIN`. |
| **Identity provider** | The service that holds user accounts, handles login and issues access tokens (Keycloak). |
| **Access token** | Short-lived signed proof of a user's identity and roles, sent with each API request. |
| **Location** | A place that can hold stock. Identified by a unique code. Type `WAREHOUSE`, `ZONE` or `BIN`, with an optional parent. |
| **Product** | A stocked item identified by a unique **SKU**. |
| **Stock level** | Quantity of a product in a location. Never negative. |
| **Stock movement** | A recorded change of stock: receipt, removal or transfer. |
| **Reservation** | Stock set aside for a CREATED order. Not available for other orders. |
| **Order** | A request to ship products from one location to a recipient. |
| **Order line** | A product and a positive quantity within an order. |
| **Recipient** | Name and delivery address of an order. |
| **Order status** | `CREATED`, `SHIPPED`, `DELIVERED` (final) or `CANCELLED` (final). |
| **Audit log** | Permanent business record of who did which write action, on what, and when. |
| **Request log** | Temporary technical record of each request: who, what, result and duration. Not a business record. |
| **Trace ID** | Identifier shared by everything logged while handling one request. |

## Role permissions

User accounts are managed in the identity provider, not through this API.
A user with several roles may do anything that at least one of them allows. A user without a role is refused.

| Role | User accounts | Locations | Products & stock | Orders |
|---|---|---|---|---|
| ADMIN | CRUD | CRUD | CRUD | All |
| MANAGER | – | CRUD | CRUD | All |
| OPERATOR | – | Read | Read + stock movements | Create, ship, deliver, cancel |
| VIEWER | – | Read | Read | Read |
