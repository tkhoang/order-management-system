# Functional documentation

The functional specification lives in **executable Gherkin files**: [`src/test/resources/features/`](../../src/test/resources/features).
Each `.feature` file is both the requirement and its acceptance test, so the documentation cannot drift from the code.

| File | Scope |
|---|---|
| [`access-control.feature`](../../src/test/resources/features/access-control.feature) | Authentication, roles, location restrictions, audit |
| [`locations.feature`](../../src/test/resources/features/locations.feature) | Warehouse → zone → bin hierarchy |
| [`products-and-stock.feature`](../../src/test/resources/features/products-and-stock.feature) | Catalogue, stock levels, movements |
| [`order-lifecycle.feature`](../../src/test/resources/features/order-lifecycle.feature) | CREATED → SHIPPED → DELIVERED, CANCELLED |
| [`request-log.feature`](../../src/test/resources/features/request-log.feature) | Request log and trace IDs |
| [`health.feature`](../../src/test/resources/features/health.feature) | Service health |

Scenarios tagged `@wip` are agreed but not implemented yet; they are excluded from the build until the tag is removed.

Supporting documents:
- [Product overview](overview.md): goal, scope, out of scope.
- [Glossary](glossary.md): the ubiquitous language used in scenarios and code.
