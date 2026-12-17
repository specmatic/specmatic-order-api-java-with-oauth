# Catch security gaps during linting

Find security gaps in an API contract before the service even starts.

## 1. Show the gaps

From the repo root:

```sh
specmatic-enterprise lint order-api-with-auth_v1.yaml
```

**10 errors → FAILED.** Open [the HTML report](build/reports/specmatic/lint/openapi/html/index.html): each finding points to the rule and spec location.

| Fix | Rule                                 | Security gap                                               | OWASP | OWASP API Top 10 (2023)                          |
|-----|--------------------------------------|------------------------------------------------------------|-------|--------------------------------------------------|
| 1   | `hosts-https-only`                   | API traffic uses HTTP.                                     | true  | API8 – Security Misconfiguration                 |
| 2   | `no-empty-security`                  | Order creation disables inherited auth.                    | true  | API2 – Broken Authentication                     |
| 3   | `array-max-items`                    | Product list has no size bound.                            | true  | API4 – Unrestricted Resource Consumption         |
| 4   | `no-http-basic`                      | Basic authentication remains enabled.                      | true  | API2 – Broken Authentication                     |
| 5   | `parameter-length-required`          | String inputs lack maximum length and pattern constraints. | true  | API4 – Unrestricted Resource Consumption         |
| 6   | `oauth-authorization-url-https-only` | OAuth authorization URL uses HTTP.                         | true  | API8 – Security Misconfiguration                 |
| 7   | `oauth-token-url-https-only`         | OAuth token URL uses HTTP.                                 | true  | API8 – Security Misconfiguration                 |
| 8   | `no-apikey-in-query-parameters`      | API key travels in URL query.                              | true  | API2 – Broken Authentication                     |
| 9   | `require-oauth-scopes`               | Product update declares no OAuth scope.                    | true  | API5 – Broken Function Level Authorization       |
| 10  | `define-401-response`                | Protected product lookup omits 401 response.               | true  | API2 – Broken Authentication (401 documentation) |

Categories indicate related [OWASP risks](https://api-security.owasp.org/editions/2023/en/0x11-t10/); findings flag contract gaps, not confirmed runtime vulnerabilities.

## 2. Fix, rerun, show green

Rerun the lint on the fixed spec:

```sh
specmatic-enterprise lint order-api-with-auth_v2.yaml
```

**0 errors → PASSED.** Refresh the report: all ten findings are gone.

The same command becomes a CI gate: violations exit **1**, a clean run exits **0**. Set your team's rules in `specmatic-linter.yaml`.

This demo checks ten contract policies; runtime security requires separate validation.
