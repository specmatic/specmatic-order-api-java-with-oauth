# Security demo

## Missing authentication (API2:2023 · Require authentication on protected operations and check that the API rejects requests without a valid identity.)
See @spec/order-api-with-auth_v2_examples/get-products-unauthorized.json. Fails on `security-demo`. Fixed in `security-demo-fixed`.

## Invalid API key (API2:2023 · Validate credentials and token lifetime and integrity so a caller cannot assume another identity.)
See @spec/order-api-with-auth_v2_examples/delete-orders-invalid-api-key.json. On `security-demo`, `DELETE /orders/10` accepts `X-API-Key: INVALID_KEY` and returns `200 OK` because it only checks for a nonblank key. On `security-demo-fixed`, the API checks the key's value and returns `401 Unauthorized`.
