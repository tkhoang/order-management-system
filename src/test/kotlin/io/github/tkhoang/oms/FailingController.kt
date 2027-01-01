package io.github.tkhoang.oms

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/** Exists in tests only: an endpoint with a bug. */
@RestController
class FailingController {
    @GetMapping("/failure")
    fun fail(): Nothing = error(INTERNAL_DETAIL)

    companion object {
        const val INTERNAL_DETAIL = "internal detail that callers must not see"
    }
}
