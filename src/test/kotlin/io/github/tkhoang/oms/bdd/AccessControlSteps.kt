package io.github.tkhoang.oms.bdd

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
import java.util.Base64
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
        result = mockMvc.get("/me") { headers { setBearerAuth(tokens.getValue(username)) } }
    }

    @When("someone asks who they are without an access token")
    fun asksWithoutAccessToken() {
        result = mockMvc.get("/me")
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
