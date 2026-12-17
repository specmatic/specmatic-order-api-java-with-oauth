# Security demo

## Missing authentication (API2:2023 · Require authentication on protected operations and check that the API rejects requests without a valid identity.)
Spec declares that GET /products requires auth but implementation doesn't honor that. Specmatic can find such issues with its
automatic contract tests that checks that the implementation is faithful to the specification.

See @spec/order-api-with-auth_v2_examples/get-products-unauthorized.json. Fails on `security-demo`. Fixed in `security-demo-fixed`.

## Broken authentication (API2:2023 · Validate credentials and token lifetime and integrity so a caller cannot assume another identity.)
Spec declares that DELETE /orders requires an api key based auth. A bug is introduced where any non empty api key is allowed.

See @spec/order-api-with-auth_v2_examples/delete-orders-invalid-api-key.json. On `security-demo`, `DELETE /orders/10` accepts `X-API-Key: INVALID_KEY` and returns `200 OK` because it only checks for a nonblank key. On `security-demo-fixed`, the API checks the key's value and returns `401 Unauthorized`.

