package io.github.tkhoang.oms.bdd

import com.nimbusds.jwt.JWTClaimsSet
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.tkhoang.oms.KeycloakContainer
import org.hamcrest.Matchers.containsInAnyOrder
import org.hamcrest.Matchers.startsWith
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import tools.jackson.databind.ObjectMapper
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.Date
import java.util.UUID
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class AccessControlSteps(
    private val mockMvc: MockMvc,
    private val keycloak: KeycloakContainer,
    private val objectMapper: ObjectMapper,
) {
    private val omsRoles = setOf("ADMIN", "MANAGER", "OPERATOR", "VIEWER")
    private val tokens = mutableMapOf<String, String>()
    private lateinit var result: ResultActionsDsl
    private var accountCreation: AccountCreation? = null
    private lateinit var loginPage: ResponseEntity<String>
    private lateinit var registrationPage: ResponseEntity<String>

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

    @Given("a user {string} has the roles {word} and {word}")
    fun hasTwoRoles(
        username: String,
        firstRole: String,
        secondRole: String,
    ) {
        tokens[username] = keycloak.sign(trustedClaims(username, listOf(firstRole, secondRole)).build())
    }

    @Given("a user {string} has no role")
    fun hasNoRole(username: String) {
        // Keycloak gives every new account technical roles, which are not ours.
        tokens[username] = keycloak.sign(trustedClaims(username, listOf("default-roles-oms", "offline_access")).build())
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

    @When("{string} tries to create a user account")
    fun triesToCreateAccount(actor: String) {
        val newUsername = "new-${UUID.randomUUID()}"
        val status = keycloak.createAccount(actor, newUsername)
        accountCreation = AccountCreation(status, keycloak.accountExists(newUsername))
    }

    @When("a visitor looks for a way to sign up")
    fun looksForSignUp() {
        loginPage = keycloak.openLoginPage()
        registrationPage = keycloak.openRegistrationPage()
    }

    @Then("self-registration is not available")
    fun selfRegistrationUnavailable() {
        val login = loginPage.body.orEmpty()
        assertContains(login, "kc-form-login", message = "The login page should be displayed")
        assertFalse("login-actions/registration" in login, "The login page should not offer to sign up")
        assertEquals(HttpStatus.BAD_REQUEST, registrationPage.statusCode, "Registration page")
    }

    @Then("the request is accepted")
    fun accepted() {
        assertEquals(AccountCreation(status = 201, accountExists = true), accountCreation)
    }

    @Then("the request is forbidden")
    fun forbidden() {
        accountCreation?.let { assertEquals(AccountCreation(status = 403, accountExists = false), it) }
            ?: result.andExpect { status { isForbidden() } }
    }

    @Then("the API answers with username {string} and role {word}")
    fun answersWithOneRole(
        username: String,
        role: String,
    ) = assertIdentity(username, listOf(role))

    @Then("the API answers with username {string} and roles {word} and {word}")
    fun answersWithTwoRoles(
        username: String,
        firstRole: String,
        secondRole: String,
    ) = assertIdentity(username, listOf(firstRole, secondRole))

    private fun assertIdentity(
        username: String,
        roles: List<String>,
    ) {
        result.andExpect {
            status { isOk() }
            jsonPath("$.username") { value(username) }
            jsonPath("$.roles", containsInAnyOrder(*roles.toTypedArray()))
        }
    }

    private fun askWith(accessToken: String) = mockMvc.get("/me") { headers { setBearerAuth(accessToken) } }

    private fun trustedClaims(
        username: String = "olga",
        roles: List<String> = listOf("OPERATOR"),
    ) = JWTClaimsSet
        .Builder()
        .issuer(keycloak.issuerUri)
        .audience("oms-api")
        .subject("$username-id")
        .issueTime(minutesFromNow(-10))
        .expirationTime(minutesFromNow(5))
        .claim("preferred_username", username)
        .claim("realm_access", mapOf("roles" to roles))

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

    private data class AccountCreation(
        val status: Int,
        val accountExists: Boolean,
    )
}
