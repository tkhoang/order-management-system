package io.github.tkhoang.oms.requestlog

import org.junit.jupiter.api.Test
import java.time.Duration
import kotlin.test.assertEquals

class RequestLogEntryTest {
    @Test
    fun `a line tells who did what, with which result and how fast`() {
        val entry = RequestLogEntry("GET", "/me", 200, "olga", Duration.ofMillis(6))

        assertEquals("GET /me -> 200 user=olga 6ms", entry.toLine())
    }

    @Test
    fun `a line without a user says so`() {
        val entry = RequestLogEntry("GET", "/me", 401, null, Duration.ofMillis(1))

        assertEquals("GET /me -> 401 user=- 1ms", entry.toLine())
    }
}
