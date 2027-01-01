package io.github.tkhoang.oms.requestlog

import io.micrometer.tracing.Tracer
import jakarta.servlet.FilterChain
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import tools.jackson.databind.json.JsonMapper
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RequestLogFilterTest {
    private val filter = RequestLogFilter(Tracer.NOOP, JsonMapper())
    private val request = MockHttpServletRequest("GET", "/failure")
    private val response = MockHttpServletResponse()

    @Test
    fun `an unfinished answer is replaced by a general error`() {
        val failing =
            FilterChain { _, response ->
                response.writer.write("half an answer")
                error("bug")
            }

        filter.doFilter(request, response, failing)

        assertEquals(500, response.status)
        assertEquals("application/problem+json", response.contentType)
        assertEquals("Internal Server Error", JsonMapper().readTree(response.contentAsString).get("title").asString())
    }

    @Test
    fun `an error after the answer was sent is passed on to the server`() {
        val failing =
            FilterChain { _, response ->
                response.flushBuffer()
                error("bug")
            }

        val failure = assertFailsWith<IllegalStateException> { filter.doFilter(request, response, failing) }

        assertEquals("bug", failure.message)
    }
}
