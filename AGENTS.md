# Security demo

Read [SECURITY-DEMO.md](SECURITY-DEMO.md) for the scenarios and examples. Use these branches locally. Never deploy `security-demo`, which intentionally weakens production security.

## Run both branches

Run from the repository root with Docker running, port 8443 free, and `CI` unset. The Gradle wrapper starts the app and Testcontainers starts Keycloak and Specmatic. The test uses `specmatic/enterprise:latest`. The verified local image was Enterprise 1.31.0.

Check `git status -sb` first. Preserve local edits and note the starting branch. Run each block separately. The first Gradle command should exit nonzero, so continue to the fixed branch after checking the failures.

```sh
git switch security-demo
./gradlew test --tests com.store.ContractTestUsingTestContainerTest --rerun-tasks
```

```sh
git switch security-demo-fixed
./gradlew test --tests com.store.ContractTestUsingTestContainerTest --rerun-tasks
```

Return to the starting branch after comparing results. Use the container test for this demo because it exercises the production security configuration. Keep the contract examples, this file and SECURITY-DEMO.md identical on both branches.

## Compare reports

| Branch | HTML | CTRF JSON | Expected contract results |
| --- | --- | --- | --- |
| security-demo | [Open report](demo-reports/security-demo/test/html/index.html) | [Results](demo-reports/security-demo/test/ctrf/ctrf-report.json) | 173 passed, 6 failed |
| security-demo-fixed | [Open report](demo-reports/security-demo-fixed/test/html/index.html) | [Results](demo-reports/security-demo-fixed/test/ctrf/ctrf-report.json) | 179 passed, 0 failed |

Both directories are gitignored and survive branch switches and Gradle clean. Each run replaces its own report. Confirm the files were refreshed before relying on them, especially if startup failed. With `CI=true`, reports go under `build/reports/specmatic/test/` instead.

In each HTML report, select the operation and expected response code to inspect the request and actual response. Verify these exact differences. A startup failure or a different status code does not demonstrate the intended defect.

| Request | security-demo | security-demo-fixed |
| --- | --- | --- |
| GET /products without Basic credentials | 200 | 401 |
| DELETE /orders/10 with an invalid API key | 200 | 401 |
| POST /products as a customer without product:create | 201 | 403 |
| POST /products as the authorised service account | 201 | 201 |
| GET /products/10 as a customer | 200 with unexpected costPrice | 200 with sellingPrice only among prices |
| PATCH /products/10 with costPrice as the authorised service account | 200 | 400 |
| PATCH /orders/20 as user1, whose order is 10 | 200 | 403 |

If the HTML view omits request or response details, inspect the matching CTRF entry under `results.tests` using `extra.input` and `extra.outputs`. Redact credentials and tokens when sharing results.

For API9, inspect each CTRF report under `results.summary.extra.executionDetails[].operations[]`. Filter by `coverageStatus == "missing in spec"`. Expect only `GET /v1/products` on `security-demo` and none on `security-demo-fixed`. Check the Gradle test XML after each run for Actuator warnings. Failed discovery can hide missing operations. The demo log should include `Total missed operations: 1 is greater than the maximum threshold of 0.` This check is separate from the contract test counts.
