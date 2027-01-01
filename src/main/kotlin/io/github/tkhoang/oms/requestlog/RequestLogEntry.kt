package io.github.tkhoang.oms.requestlog

import java.time.Duration

/** What the request log tells about one request. Never add tokens, query strings or bodies here. */
data class RequestLogEntry(
    val method: String,
    val path: String,
    val status: Int,
    val username: String?,
    val duration: Duration,
) {
    fun toLine(): String = "$method $path -> $status user=${username ?: "-"} ${duration.toMillis()}ms"
}
