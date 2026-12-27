package io.github.tkhoang.oms.access

import org.springframework.security.oauth2.jwt.Jwt

/** The authenticated user, as described by their access token. */
data class CurrentUser(
    val username: String,
    val roles: Set<Role>,
) {
    companion object {
        fun from(accessToken: Jwt): CurrentUser =
            CurrentUser(
                username = checkNotNull(accessToken.getClaimAsString("preferred_username")) { "Access token has no username" },
                roles = rolesIn(accessToken),
            )

        /** Keycloak also lists technical roles in the token (e.g. `offline_access`): only ours count. */
        fun rolesIn(accessToken: Jwt): Set<Role> {
            val names = accessToken.getClaimAsMap("realm_access")?.get("roles") as? Collection<*> ?: emptyList<Any>()
            return Role.entries.filter { it.name in names }.toSet()
        }
    }
}
