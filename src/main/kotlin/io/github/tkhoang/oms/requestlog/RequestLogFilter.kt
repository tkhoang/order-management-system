package io.github.tkhoang.oms.requestlog

import io.micrometer.tracing.Tracer
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import tools.jackson.databind.ObjectMapper
import java.time.Duration

/** Runs after the trace is started, and before security so that refused requests are logged too. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
class RequestLogFilter(
    private val tracer: Tracer,
    private val objectMapper: ObjectMapper,
) : OncePerRequestFilter() {
    private val requestLog = LoggerFactory.getLogger(RequestLogFilter::class.java)
    private val securityContexts = RequestAttributeSecurityContextRepository()

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val traceId = tracer.currentSpan()?.context()?.traceId()
        // Set first: headers can no longer change once the answer has started.
        traceId?.let { response.setHeader("X-Trace-Id", it) }
        val start = System.nanoTime()
        try {
            filterChain.doFilter(request, response)
        } catch (failure: Exception) {
            requestLog.error("Unexpected error", failure)
            if (response.isCommitted) throw failure
            answerWithGeneralError(response, traceId)
        } finally {
            val duration = Duration.ofNanos(System.nanoTime() - start)
            val entry = RequestLogEntry(request.method, request.requestURI, response.status, usernameOf(request), duration)
            if (!isHealthCheck(request)) requestLog.info(entry.toLine())
        }
    }

    /** The details are in the logs only: they could help an attacker. */
    private fun answerWithGeneralError(
        response: HttpServletResponse,
        traceId: String?,
    ) {
        val status = HttpStatus.INTERNAL_SERVER_ERROR
        response.resetBuffer()
        response.status = status.value()
        response.contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
        val problem =
            mapOf(
                "title" to status.reasonPhrase,
                "status" to status.value(),
                "detail" to "An unexpected error occurred. Please report it with the trace ID.",
                "traceId" to traceId,
            )
        val body = objectMapper.writeValueAsString(problem)
        try {
            response.outputStream.write(body.toByteArray())
        } catch (_: IllegalStateException) {
            // The failed code had already chosen the writer, and a response accepts only one of the two.
            response.writer.write(body)
        }
    }

    /** Called every few seconds once deployed: logging them would hide the real requests. */
    private fun isHealthCheck(request: HttpServletRequest) =
        request.requestURI == "/actuator/health" || request.requestURI.startsWith("/actuator/health/")

    /** Security has already cleared its thread by now, but leaves the authenticated user on the request. */
    private fun usernameOf(request: HttpServletRequest): String? {
        val authentication = securityContexts.loadDeferredContext(request).get().authentication
        return (authentication as? JwtAuthenticationToken)?.token?.getClaimAsString("preferred_username")
    }
}
