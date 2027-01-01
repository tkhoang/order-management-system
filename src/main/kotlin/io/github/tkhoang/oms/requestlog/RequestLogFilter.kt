package io.github.tkhoang.oms.requestlog

import io.github.tkhoang.oms.access.CurrentUser
import io.micrometer.tracing.Tracer
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Duration

/** Runs after the trace is started, and before security so that refused requests are logged too. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
class RequestLogFilter(
    private val tracer: Tracer,
) : OncePerRequestFilter() {
    private val requestLog = LoggerFactory.getLogger(RequestLogFilter::class.java)
    private val securityContexts = RequestAttributeSecurityContextRepository()

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        // Set first: headers can no longer change once the answer has started.
        tracer.currentSpan()?.let { response.setHeader("X-Trace-Id", it.context().traceId()) }
        val start = System.nanoTime()
        filterChain.doFilter(request, response)
        val entry =
            RequestLogEntry(
                method = request.method,
                path = request.requestURI,
                status = response.status,
                username = usernameOf(request),
                duration = Duration.ofNanos(System.nanoTime() - start),
            )
        requestLog.info(entry.toLine())
    }

    /** Security has already cleared its thread by now, but leaves the authenticated user on the request. */
    private fun usernameOf(request: HttpServletRequest): String? {
        val authentication = securityContexts.loadDeferredContext(request).get().authentication
        return (authentication as? JwtAuthenticationToken)?.let { CurrentUser.from(it.token).username }
    }
}
