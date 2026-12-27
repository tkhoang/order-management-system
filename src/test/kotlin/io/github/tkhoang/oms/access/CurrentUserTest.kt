package io.github.tkhoang.oms.access

import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.jwt.Jwt
import kotlin.test.assertEquals

class CurrentUserTest {
    @Test
    fun `username and role are read from the access token`() {
        val user = CurrentUser.from(accessToken("olga", mapOf("roles" to listOf("OPERATOR"))))

        assertEquals(CurrentUser("olga", setOf(Role.OPERATOR)), user)
    }

    @Test
    fun `a user can have several roles`() {
        val user = CurrentUser.from(accessToken("nina", mapOf("roles" to listOf("VIEWER", "OPERATOR"))))

        assertEquals(CurrentUser("nina", setOf(Role.OPERATOR, Role.VIEWER)), user)
    }

    @Test
    fun `technical Keycloak roles are ignored`() {
        val user = CurrentUser.from(accessToken("marc", mapOf("roles" to listOf("offline_access", "MANAGER", "default-roles-oms"))))

        assertEquals(CurrentUser("marc", setOf(Role.MANAGER)), user)
    }

    @Test
    fun `a token without role information gives no role`() {
        val user = CurrentUser.from(accessToken("nina", realmAccess = null))

        assertEquals(CurrentUser("nina", emptySet()), user)
    }

    private fun accessToken(
        username: String,
        realmAccess: Map<String, List<String>>?,
    ): Jwt =
        Jwt
            .withTokenValue("token")
            .header("alg", "RS256")
            .claim("preferred_username", username)
            .apply { realmAccess?.let { claim("realm_access", it) } }
            .build()
}
