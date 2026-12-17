# Security demo

Each scenario is a bug planted on `security-demo` and fixed on `security-demo-fixed`. The [OpenAPI spec](spec/order-api-with-auth_v2.yaml) describes the secure behaviour, so Specmatic's contract tests fail wherever the implementation departs from it. [AGENTS.md](AGENTS.md) explains how to run both branches and check the results.

Reports: [security-demo](demo-reports/security-demo/test/html/index.html) · [security-demo-fixed](demo-reports/security-demo-fixed/test/html/index.html)

| OWASP | Scenario | Request | security-demo | security-demo-fixed |
| --- | --- | --- | --- | --- |
| API1 | Broken object-level authorisation | `PATCH /orders/20` as `user1` | 200 | 403 |
| API2 | Missing authentication | `GET /products` without credentials | 200 | 401 |
| API2 | Broken authentication | `DELETE /orders/10` with an invalid API key | 200 | 401 |
| API3 | Excessive data exposure | `GET /products/10` as a customer | 200 with `costPrice` | 200 without `costPrice` |
| API3 | Mass assignment | `PATCH /products/10` with `costPrice` | 200 | 400 |
| API5 | Broken function-level authorisation | `POST /products` as a customer | 201 | 403 |
| API9 | Shadow API | `GET /v1/products` | Served, not in spec | Removed |

Each example file is under `spec/order-api-with-auth_v2_examples/`. A control example, where present, shows the legitimate request still works on both branches.

## API1: Broken object-level authorisation

- **Spec:** `PATCH /orders/{id}` requires `order:create`. Each order belongs to the Keycloak user who created it. Order 10 belongs to `user1` and order 20 belongs to `user2`.
- **Bug:** The API checks only the scope, so `user1` can cancel order 20.
- **Fix:** The API loads the order in the path, requires the body ID to match, and checks that the caller owns it.
- **Example:** `patch-orders-update-other-customer.json` (expects 403).
- **Control:** `patch-orders-update.json`, where `user1` updates order 10 (200).

Only this operation identifies individual customers. `GET /orders/{id}` uses a shared Basic Auth user and `DELETE /orders/{id}` uses an API key.

## API2: Missing authentication

- **Spec:** `GET /products` requires Basic Auth.
- **Bug:** The endpoint accepts requests without credentials.
- **Fix:** The endpoint requires credentials.
- **Example:** `get-products-unauthorized.json` (expects 401).

## API2: Broken authentication

- **Spec:** `DELETE /orders/{id}` requires a valid `X-API-Key`.
- **Bug:** The API accepts any non-blank key.
- **Fix:** The API checks the key's value.
- **Example:** `delete-orders-invalid-api-key.json` (expects 401).

## API3: Excessive data exposure

- **Spec:** The customer product response allows `sellingPrice` but not the internal `costPrice`, because it sets `additionalProperties: false` ([common.yaml](spec/common_v1.yaml)).
- **Bug:** The controller returns the whole Product, including `costPrice`. The status is still 200, but Specmatic reports the extra field.
- **Fix:** The controller returns only `id`, `name`, `type`, `inventory` and `sellingPrice`.
- **Where to look:** `GET /products/{id}` → 200 (`API3:Excessive data exposure:GET /products/{id} should not reveal the costPrice`) in both reports.

## API3: Mass assignment

- **Spec:** `ProductUpdate` allows only `id`, `name`, `type` and `inventory`, and rejects other properties.
- **Bug:** The controller binds the body directly to Product, so `"costPrice": 0.01` overwrites the stored cost price.
- **Fix:** The controller binds to a request type that contains only the writable fields.
- **Example:** `patch-products-cost-price-mass-assignment.json`, sent as the service account (expects 400).
- **Control:** `patch-products-update.json` (200).

## API5: Broken function-level authorisation

- **Spec:** `POST /products` requires the `product:create` scope. Keycloak omits that scope for customers.
- **Bug:** The API checks only that the caller is authenticated.
- **Fix:** The API requires `SCOPE_product:create`.
- **Example:** `post-products-create-forbidden.json`, sent as `user1` (expects 403).
- **Control:** `post-products-create.json`, sent as the service account (201).

## API9: Shadow API

- **Spec:** Only `GET /products` is documented.
- **Bug:** The retired `GET /v1/products` route still works.
- **Fix:** The retired route is removed.
- **Check:** [specmatic.yaml](specmatic.yaml) compares `/actuator/mappings` with the spec and sets `maxMissedOperationsInSpec: 0`. The demo's [CTRF report](demo-reports/security-demo/test/ctrf/ctrf-report.json) lists `/v1/products` as `missing in spec`. The [fixed report](demo-reports/security-demo-fixed/test/ctrf/ctrf-report.json) does not list it.

This is a coverage check, not an example, so it doesn't change the pass/fail counts. It sees only routes on the running service.
