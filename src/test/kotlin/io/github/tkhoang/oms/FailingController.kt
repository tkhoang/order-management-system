package io.github.tkhoang.oms

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/** Exists in tests only: endpoints that fail in different ways. */
@RestController
class FailingController {
    @GetMapping("/failure")
    fun fail(): Nothing = error(INTERNAL_DETAIL)

    @GetMapping("/failure/with-caller-text")
    fun failWithCallerText(
        @RequestParam text: String,
    ): Nothing = error("Cannot handle $text")

    @PostMapping("/quantity")
    fun readQuantity(
        @RequestBody body: Quantity,
    ) = body

    data class Quantity(
        val quantity: Int,
    )

    companion object {
        const val INTERNAL_DETAIL = "internal detail that callers must not see"
    }
}
