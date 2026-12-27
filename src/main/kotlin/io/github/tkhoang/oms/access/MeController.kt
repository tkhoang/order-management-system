package io.github.tkhoang.oms.access

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class MeController {
    @GetMapping("/me")
    fun me(
        @AuthenticationPrincipal accessToken: Jwt,
    ): CurrentUser = CurrentUser.from(accessToken)
}
