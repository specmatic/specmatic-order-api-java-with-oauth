package com.store.security

import com.store.model.User
import org.springframework.http.HttpMethod
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken
import org.springframework.web.filter.OncePerRequestFilter
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.time.OffsetDateTime

class DummySecurityFilter : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        if (request.requestURI == "/health") {
            filterChain.doFilter(request, response)
            return
        }

        when (request.method) {
            HttpMethod.POST.name(), HttpMethod.PATCH.name() -> {
                val authResult = authorizeOAuth2(request)
                if (authResult == AuthResult.UNAUTHORIZED) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication failed")
                    return
                }
                if (authResult == AuthResult.FORBIDDEN) {
                    sendForbidden(response)
                    return
                }
            }
            HttpMethod.GET.name() -> (bearerToken(request) != null)
                .takeIf { it } ?: run {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication failed")
                    return
                }
            HttpMethod.DELETE.name() -> authenticateApiKey(request)
                .takeIf { it } ?: run {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication failed")
                    return
                }
            else -> {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication failed")
                return
            }
        }

        // Mock tokens carry no identity, so act as the demo customer who owns order 10.
        SecurityContextHolder.getContext().authentication = PreAuthenticatedAuthenticationToken(
            User("user1"),
            null,
            emptyList()
        ).apply { isAuthenticated = true }

        filterChain.doFilter(request, response)
    }

    private fun authorizeOAuth2(request: HttpServletRequest): AuthResult {
        val token = bearerToken(request) ?: return AuthResult.UNAUTHORIZED

        val hasOrderCreateScope = token.contains("scope-order:create")
        val hasProductCreateScope = token.contains("scope-product:create")
        val path = request.requestURI
        return when {
            path.startsWith("/products") && hasProductCreateScope -> AuthResult.AUTHORIZED
            path.startsWith("/orders") && hasOrderCreateScope -> AuthResult.AUTHORIZED
            path.startsWith("/products") || path.startsWith("/orders") -> AuthResult.FORBIDDEN
            else -> AuthResult.AUTHORIZED
        }
    }

    private fun bearerToken(request: HttpServletRequest): String? =
        request.getHeader("Authorization")
            ?.takeIf { it.startsWith("Bearer mock-token-") }
            ?.removePrefix("Bearer ")

    private fun authenticateApiKey(request: HttpServletRequest): Boolean {
        val apiKey = request.getHeader("X-API-Key")
        return apiKey == ApiKeyAuthenticationFilter.VALID_API_KEY
    }

    private fun sendForbidden(response: HttpServletResponse) {
        response.status = HttpServletResponse.SC_FORBIDDEN
        response.contentType = "application/json"
        response.writer.write("""{"timestamp":"${OffsetDateTime.now()}","status":403,"error":"Forbidden","message":"Forbidden"}""")
    }

    private enum class AuthResult {
        AUTHORIZED,
        FORBIDDEN,
        UNAUTHORIZED
    }
}
