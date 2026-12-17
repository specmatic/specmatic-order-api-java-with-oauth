# Security demo

## Missing authentication (API2:2023 · Require authentication on protected operations and check that the API rejects requests without a valid identity.)
Spec declares that GET /products requires auth but implementation doesn't honor that. Specmatic can find such issues with its
automatic contract tests that checks that the implementation is faithful to the specification.

See @spec/order-api-with-auth_v2_examples/get-products-unauthorized.json. Fails on `security-demo`. Fixed in `security-demo-fixed`.

## Broken authentication (API2:2023 · Validate credentials and token lifetime and integrity so a caller cannot assume another identity.)
Spec declares that DELETE /orders requires an api key based auth. A bug is introduced where any non empty api key is allowed.

See @spec/order-api-with-auth_v2_examples/delete-orders-invalid-api-key.json. On `security-demo`, `DELETE /orders/10` accepts `X-API-Key: INVALID_KEY` and returns `200 OK` because it only checks for a nonblank key. On `security-demo-fixed`, the API checks the key's value and returns `401 Unauthorized`.

## Broken object-level authorisation (API1:2023 · Check that the authenticated caller may act on the specific object, every time an operation uses a caller-supplied object ID.)

Each order has an owner, recorded from the caller's Keycloak username when the order is created. Order 10 belongs to `user1`. Order 20 belongs to another customer, `user2`. The owner is never read from or written to JSON.

[PATCH /orders/{id}](spec/order-api-with-auth_v2.yaml) requires `order:create`, and `user1` has that scope. The [example](spec/order-api-with-auth_v2_examples/patch-orders-update-other-customer.json) has `user1` cancel order 20 and expects `403 Forbidden`. An order that does not exist returns `404 Not Found`.

Open the `PATCH /orders/{id}` → `403` entry for that example in both reports. On [security-demo](demo-reports/security-demo/test/html/index.html), the API checks only the scope, then updates whichever order the body names, so `user1` changes `user2`'s order and gets `200 OK`. On [security-demo-fixed](demo-reports/security-demo-fixed/test/html/index.html), the service loads the order named in the path, requires the body id to match, and compares the order's owner with the caller. The API returns `403 Forbidden` and order 20 is unchanged. The [update of user1's own order 10](spec/order-api-with-auth_v2_examples/patch-orders-update.json) returns `200 OK` on both branches.

Only this operation has a per-customer identity. `GET /orders/{id}` uses one shared Basic Auth user and `DELETE /orders/{id}` uses an API key, so neither can tell customers apart.


## Broken function-level authorisation (API5:2023 · Require explicit permission to create products.)

[POST /products](spec/order-api-with-auth_v2.yaml) requires the OAuth scope `product:create`. The [customer example](spec/order-api-with-auth_v2_examples/post-products-create-forbidden.json) requests that scope as `user1`. Keycloak authenticates the customer but omits the scope because the customer can only create orders.

Compare the `POST /products` entries in the two reports. On [security-demo](demo-reports/security-demo/test/html/index.html), the API checks only that the caller is authenticated, so the customer gets `201 Created`. On [security-demo-fixed](demo-reports/security-demo-fixed/test/html/index.html), the API checks `SCOPE_product:create` and returns `403 Forbidden`. The [authorised service account](spec/order-api-with-auth_v2_examples/post-products-create.json) gets `201 Created` on both branches.

## Excessive data exposure (API3:2023 · Return only the properties the caller is allowed to see.)

Open the `GET /products/{id}` → `200` entry for `GET_DETAILS` in both reports. The [customer response schema](spec/common.yaml) requires `sellingPrice` and sets `additionalProperties: false`. The store's internal `costPrice` is outside that contract.

On [security-demo](demo-reports/security-demo/test/html/index.html), the controller returns the entire Product for `GET /products/10`. The customer sees both the selling price (499.99) and the cost price (350.00). Specmatic flags the unexpected `costPrice` even though the status is 200.

On [security-demo-fixed](demo-reports/security-demo-fixed/test/html/index.html), the controller maps the product to a customer response containing only `id`, `name`, `type`, `inventory` and `sellingPrice`. Compare the response bodies to confirm that the selling price remains visible.

## Mass assignment (API3:2023 · Allow writes only to properties the caller is permitted to change; do not automatically bind arbitrary client fields to the domain object.)

[PATCH /products/{id}](spec/order-api-with-auth_v2.yaml) accepts a [ProductUpdate](spec/common.yaml) containing `id`, `name`, `type` and `inventory`, and sets `additionalProperties: false`. The store sets the cost price internally, so a client cannot write it. The [example](spec/order-api-with-auth_v2_examples/patch-products-cost-price-mass-assignment.json) uses the authorised service account to send `"costPrice": 0.01` and expects `400 Bad Request`.

Open the `PATCH /products/{id}` → `400` entry for that example in both reports. On [security-demo](demo-reports/security-demo/test/html/index.html), the controller binds the request body directly to Product, so the client's `costPrice` overwrites the stored value and the API returns `200 OK`. On [security-demo-fixed](demo-reports/security-demo-fixed/test/html/index.html), the controller binds to a ProductRequest that lists only the writable fields and rejects other properties. The API returns `400 Bad Request` and the stored cost price is unchanged. The service account's ordinary [product update](spec/order-api-with-auth_v2_examples/patch-products-update.json) returns `200 OK` on both branches.

## Forgotten and shadow APIs (API9:2023 · Improper inventory management)

On `security-demo`, product search still accepts the retired `GET /v1/products` alongside `GET /products`. Only the current route appears in [OpenAPI](spec/order-api-with-auth_v2.yaml). On `security-demo-fixed`, the controller drops the old route.

On both branches, [Specmatic](specmatic.yaml) compares Spring Boot's `/actuator/mappings` with OpenAPI and enforces `maxMissedOperationsInSpec: 0`. Search the [demo CTRF report](demo-reports/security-demo/test/ctrf/ctrf-report.json) for `/v1/products`. Its coverage status is `missing in spec`. The [fixed report](demo-reports/security-demo-fixed/test/ctrf/ctrf-report.json) has no such operation.

This is a coverage check, so it adds no request example or sixth failed test. It checks routes on the running service. Other hosts and deployments need their own inventory checks.
