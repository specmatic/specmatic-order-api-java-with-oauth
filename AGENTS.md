# Security demo

[SECURITY-DEMO.md](SECURITY-DEMO.md) describes each scenario, its example and the expected result on each branch. This file explains how to run the demo and check its results. Use these branches only on your machine. Never deploy `security-demo`, because it deliberately weakens production security.

Keep this file, SECURITY-DEMO.md and the contract examples identical on both branches.

## Run both branches

Run from the repository root with Docker running, port 8443 free and `CI` unset. Gradle starts the app, and Testcontainers starts Keycloak and Specmatic (`specmatic/enterprise:latest`, last verified with 1.31.0). Use the container test because it exercises the production security configuration.

Run `git status -sb` first, keep any local edits, and note the starting branch. Run each block separately. The first block should exit nonzero. Check its failures, then continue.

```sh
git switch security-demo
./gradlew test --tests com.store.ContractTestUsingTestContainerTest --rerun-tasks
```

```sh
git switch security-demo-fixed
./gradlew test --tests com.store.ContractTestUsingTestContainerTest --rerun-tasks
```

Return to the starting branch when you finish.

## Check the results

| Branch | HTML | CTRF JSON | Contract tests |
| --- | --- | --- | --- |
| security-demo | [Report](demo-reports/security-demo/test/html/index.html) | [Results](demo-reports/security-demo/test/ctrf/ctrf-report.json) | 174 passed, 6 failed |
| security-demo-fixed | [Report](demo-reports/security-demo-fixed/test/html/index.html) | [Results](demo-reports/security-demo-fixed/test/ctrf/ctrf-report.json) | 180 passed, 0 failed |

The six failures are the example-based scenarios in SECURITY-DEMO.md: API1, both API2 scenarios, both API3 scenarios and API5. API9 is a coverage check and is not counted.

Report directories are gitignored, so they survive branch switches and `gradle clean`. Each run overwrites its own branch's report. Check that the files were refreshed, especially after a startup failure. With `CI=true`, reports go to `build/reports/specmatic/test/` instead.

**Status codes.** Each status code must match the summary table in SECURITY-DEMO.md, and each scenario's control example must pass on both branches. In the HTML report, select the operation and expected status to see the request and the actual response. If the HTML omits details, read the matching CTRF entry under `results.tests` (`extra.input` and `extra.outputs`). A startup failure or a different status code does not demonstrate the intended defect. Redact credentials and tokens when you share results.

**API9.** In each CTRF report, filter `results.summary.extra.executionDetails[].operations[]` by `coverageStatus == "missing in spec"`. Expect only `GET /v1/products` on `security-demo` and nothing on `security-demo-fixed`. The `security-demo` log should include `Total missed operations: 1 is greater than the maximum threshold of 0.` Check the Gradle test XML for Actuator warnings, because a failed route discovery can hide missing operations.
