package io.github.tkhoang.oms.bdd

import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.tkhoang.oms.KeycloakContainer
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import kotlin.test.assertContains
import kotlin.test.assertEquals

class RequestLogSteps(
    private val mockMvc: MockMvc,
    private val keycloak: KeycloakContainer,
    private val logs: CapturedLogs,
) {
    private lateinit var line: String

    @When("{string} sends a request to view their identity")
    fun viewsIdentity(username: String) {
        val accessToken = keycloak.accessTokenFor(username)
        mockMvc.get("/me") { headers { setBearerAuth(accessToken) } }
    }

    @When("someone sends a request to view their identity without an access token")
    fun viewsIdentityAnonymously() {
        mockMvc.get("/me")
    }

    @Then("the request log has one line with the method {word}, the path {string} and the status {int}")
    fun hasOneLine(
        method: String,
        path: String,
        status: Int,
    ) {
        val matching = logs.lines.filter { "$method $path -> $status " in it }
        assertEquals(1, matching.size, "Matching lines in:\n${logs.lines.joinToString("\n")}")
        line = matching.single()
    }

    @Then("that line names the user {string}")
    fun namesUser(username: String) = assertContains(line, " user=$username ")

    @Then("that line names no user")
    fun namesNoUser() = assertContains(line, " user=- ")

    @Then("that line has a duration and a trace ID")
    fun hasDurationAndTraceId() {
        assertContains(line, Regex(""" \d+ms$"""))
        assertContains(line, Regex("""\[[0-9a-f]{32}-[0-9a-f]{16}]"""))
    }
}
