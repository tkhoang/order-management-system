package io.github.tkhoang.oms.bdd

import com.nimbusds.jwt.JWTClaimsSet
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.tkhoang.oms.KeycloakContainer
import org.hamcrest.Matchers.startsWith
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import tools.jackson.databind.ObjectMapper
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.Date
import kotlin.test.assertEquals

class AccessControlSteps(
    private val mockMvc: MockMvc,
    private val keycloak: KeycloakContainer,
    private val objectMapper: ObjectMapper,
) {
    private val omsRoles = setOf("ADMIN", "MANAGER", "OPERATOR", "VIEWER")
    private val tokens = mutableMapOf<String, String>()
    private lateinit var result: ResultActionsDsl

    @Given("the following users exist:")
    fun usersExist(users: List<Map<String, String>>) {
        users.forEach { user ->
            val username = user.getValue("username")
            assertEquals(setOf(user.getValue("role")), rolesIn(keycloak.accessTokenFor(username)), "Roles of $username")
        }
    }

    @Given("{string} has a valid access token")
    fun hasValidAccessToken(username: String) {
        tokens[username] = keycloak.accessTokenFor(username)
    }

    @When("{string} asks who they are")
    fun asksWhoTheyAre(username: String) {
        result = askWith(tokens.getValue(username))
    }

    @When("someone asks who they are without an access token")
    fun asksWithoutAccessToken() {
        result = mockMvc.get("/me")
    }

    @When("someone asks who they are with an access token that {}")
    fun asksWithUntrustedToken(defect: String) {
        // Same token without the defect: proves that the defect alone causes the refusal.
        askWith(keycloak.sign(trustedClaims().build())).andExpect { status { isOk() } }

        val token =
            when (defect) {
                "has expired" -> keycloak.sign(trustedClaims().expirationTime(minutesFromNow(-5)).build())
                "has been tampered with" -> promoteToAdmin(keycloak.accessTokenFor("olga"))
                "was issued by another provider" -> keycloak.sign(trustedClaims().issuer("https://other.example.com").build())
                "was issued for another application" -> keycloak.sign(trustedClaims().audience("another-application").build())
                else -> error("Unknown defect: $defect")
            }
        result = askWith(token)
    }

    @Then("the request is refused as unauthenticated")
    fun refusedAsUnauthenticated() {
        result.andExpect {
            status { isUnauthorized() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")) }
        }
    }

    @Then("the API answers with username {string} and role {word}")
    fun answersWithIdentity(
        username: String,
        role: String,
    ) {
        result.andExpect {
            status { isOk() }
            jsonPath("$.username") { value(username) }
            jsonPath("$.role") { value(role) }
        }
    }

    private fun askWith(accessToken: String) = mockMvc.get("/me") { headers { setBearerAuth(accessToken) } }

    private fun trustedClaims() =
        JWTClaimsSet
            .Builder()
            .issuer(keycloak.issuerUri)
            .audience("oms-api")
            .subject("olga-id")
            .issueTime(minutesFromNow(-10))
            .expirationTime(minutesFromNow(5))
            .claim("preferred_username", "olga")
            .claim("realm_access", mapOf("roles" to listOf("OPERATOR")))

    private fun minutesFromNow(minutes: Long) = Date.from(Instant.now().plus(Duration.ofMinutes(minutes)))

    /** Rewrites the role but keeps the original signature. */
    private fun promoteToAdmin(accessToken: String): String {
        val (header, payload, signature) = accessToken.split(".")
        val original = String(Base64.getUrlDecoder().decode(payload))
        val forged = original.replace("\"OPERATOR\"", "\"ADMIN\"")
        check(forged != original) { "The token was not altered" }
        return listOf(header, Base64.getUrlEncoder().withoutPadding().encodeToString(forged.toByteArray()), signature).joinToString(".")
    }

    private fun rolesIn(accessToken: String): Set<String> {
        val payload = objectMapper.readTree(Base64.getUrlDecoder().decode(accessToken.split(".")[1]))
        return payload
            .path("realm_access")
            .path("roles")
            .values()
            .map { it.asString() }
            .filter { it in omsRoles }
            .toSet()
    }
}
