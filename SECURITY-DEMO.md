# Security demo

## Missing authentication (API2:2023 · Require authentication on protected operations and check that the API rejects requests without a valid identity.)
Spec declares that GET /products requires auth but implementation doesn't honor that. Specmatic can find such issues with its
automatic contract tests that checks that the implementation is faithful to the specification.

See @spec/order-api-with-auth_v2_examples/get-products-unauthorized.json. Fails on `security-demo`. Fixed in `security-demo-fixed`.

## Broken authentication (API2:2023 · Validate credentials and token lifetime and integrity so a caller cannot assume another identity.)
Spec declares that DELETE /orders requires an api key based auth. A bug is introduced where any non empty api key is allowed.

See @spec/order-api-with-auth_v2_examples/delete-orders-invalid-api-key.json. On `security-demo`, `DELETE /orders/10` accepts `X-API-Key: INVALID_KEY` and returns `200 OK` because it only checks for a nonblank key. On `security-demo-fixed`, the API checks the key's value and returns `401 Unauthorized`.

## Broken function-level authorisation (API5:2023 · Require explicit permission to create products.)

[POST /products](spec/order-api-with-auth_v2.yaml) requires the OAuth scope `product:create`. The [customer example](spec/order-api-with-auth_v2_examples/post-products-create-forbidden.json) requests that scope as `user1`. Keycloak authenticates the customer but omits the scope because the customer can only create orders.

Compare the `POST /products` entries in the two reports. On [security-demo](demo-reports/security-demo/test/html/index.html), the API checks only that the caller is authenticated, so the customer gets `201 Created`. On [security-demo-fixed](demo-reports/security-demo-fixed/test/html/index.html), the API checks `SCOPE_product:create` and returns `403 Forbidden`. The [authorised service account](spec/order-api-with-auth_v2_examples/post-products-create.json) gets `201 Created` on both branches.
