package io.github.tkhoang.oms.access

import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.jwt.Jwt
import kotlin.test.assertEquals

class CurrentUserTest {
    @Test
    fun `username and role are read from the access token`() {
        val user = CurrentUser.from(accessToken(username = "olga", roles = listOf("OPERATOR")))

        assertEquals(CurrentUser("olga", Role.OPERATOR), user)
    }

    @Test
    fun `technical Keycloak roles are ignored`() {
        val user = CurrentUser.from(accessToken(username = "marc", roles = listOf("offline_access", "MANAGER", "default-roles-oms")))

        assertEquals(CurrentUser("marc", Role.MANAGER), user)
    }

    private fun accessToken(
        username: String,
        roles: List<String>,
    ): Jwt =
        Jwt
            .withTokenValue("token")
            .header("alg", "RS256")
            .claim("preferred_username", username)
            .claim("realm_access", mapOf("roles" to roles))
            .build()
}
