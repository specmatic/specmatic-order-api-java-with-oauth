# Specmatic Lint Rules for Security

Rules from the [Specmatic rule reference](https://docs.specmatic.io/features/linter/specification-formats/openapi/rules). OWASP grouping indicates relevance to [OWASP API Security risks](https://api-security.owasp.org/editions/2023/en/0x11-t10/), including injection and logging concerns from the 2019 edition; it is not an official Specmatic classification. Non-OWASP rules are supporting conventions or policies without a direct risk mapping here.

## OWASP-Related Security Rules

| Rule | Checks |
|---|---|
| `hosts-https-only` | Server URLs use HTTPS. |
| `no-apikey-in-query-parameters` | API keys absent from query params. |
| `no-credentials-in-path-parameters` | Credential-like params absent from URL paths. |
| `no-empty-security` | Operations don’t explicitly disable inherited security. |
| `security-defined` | Every operation declares valid security. |
| `security-scheme-missing` | Referenced security schemes exist. |
| `security-property-redefined` | Credentials aren’t duplicated as ordinary params. |
| `no-http-basic` | HTTP Basic auth absent. |
| `no-insecure-http-auth-schemes` | HTTP auth excludes `negotiate`, `oauth`. |
| `security-scheme-no-outdated-auth` | HTTP auth excludes `basic`, `digest`, `oauth`. |
| `oauth-authorization-url-https-only` | OAuth authorization URLs use HTTPS. |
| `oauth-token-url-https-only` | OAuth token URLs use HTTPS. |
| `openid-connect-url-https-only` | OpenID discovery URLs use HTTPS. |
| `define-401-response` | Protected operations document 401 responses. |
| `protect-safe-operations` | Safe HTTP operations require auth. |
| `protect-unsafe-operations` | State-changing operations require auth. |
| `require-oauth-scopes` | OAuth security requirements specify scopes. |
| `string-parameter-pattern-required` | String params declare pattern or format. |
| `no-eval-in-markdown` | Title/description text contains no `eval` calls. |
| `no-script-tags-in-markdown` | Title/description text contains no script tags. |
| `additional-properties-false` | Flags object schemas explicitly allowing arbitrary properties. |
| `no-unconstrained-additional-properties` | Objects allowing extra properties declare property-count limit. |
| `array-max-items` | Arrays declare maximum item count. |
| `string-max-length-or-enum` | Strings bounded by `maxLength`, `enum`, or `const`. |
| `integer-schema-must-define-minimum` | Numeric component schemas declare lower bounds. |
| `integer-schema-must-define-maximum` | Numeric component schemas declare upper bounds. |
| `integer-bounds-required` | Integer schemas declare both bounds. |
| `parameter-length-required` | String params/direct component properties declare `maxLength` + nonblank `pattern`. |
| `string-schema-format-required` | String component properties/params declare format unless enum-constrained. |
| `required-string-property-missing-min-length` | Required string properties declare explicit minimum length. |
| `missing-schema-fallback` | Media types, headers, arrays avoid implicit empty schemas. |
| `define-429-response` | Every operation documents schema-backed 429 response. |
| `rate-limit-headers` | 2xx/4xx responses declare recognized rate-limit headers. |
| `retry-after-for-429` | 429 responses declare `Retry-After`. |
| `define-validation-error-response` | Operations document validation-error response. |
| `request-mime-type` | Request media types match configured allowlist. |
| `response-mime-type` | Response media types match configured allowlist. |
| `response-contains-header` | Selected responses declare configured headers; usable for security headers. |
| `x-request-id-parameter` | Every operation declares request ID. |

## Other Security Rules and Conventions

| Rule | Checks |
|---|---|
| `security-scheme-oauth2` | Security schemes use OAuth2. |
| `jwt-rfc8725-declared` | OAuth2/JWT scheme descriptions contain exact `RFC8725`. |
| `no-numeric-ids` | Identifier params avoid predictable numeric types. |
| `id-format` | Properties named `id` use string type. |
| `x-request-id-uuid-format` | Request IDs use UUID when format declared. |

Lint checks inspect the specification; they do not prove runtime security. String identifiers do not replace object-level authorization.
