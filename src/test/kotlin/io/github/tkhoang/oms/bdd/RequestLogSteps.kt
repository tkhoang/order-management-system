package io.github.tkhoang.oms.bdd

import com.nimbusds.jwt.JWTClaimsSet
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.github.tkhoang.oms.FailingController
import io.github.tkhoang.oms.FailingController.Companion.INTERNAL_DETAIL
import io.github.tkhoang.oms.KeycloakContainer
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import java.time.Instant
import java.util.Date
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class RequestLogSteps(
    private val mockMvc: MockMvc,
    private val keycloak: KeycloakContainer,
    private val logs: CapturedLogs,
) {
    private lateinit var line: String
    private lateinit var failingPath: String
    private lateinit var response: ResultActionsDsl

    @When("{string} sends a request to view their identity")
    fun viewsIdentity(username: String) {
        val accessToken = keycloak.accessTokenFor(username)
        response = mockMvc.get("/me") { headers { setBearerAuth(accessToken) } }
    }

    @When("{string}, who has no role, sends a request to view their identity")
    fun viewsIdentityWithoutRole(username: String) {
        val claims =
            JWTClaimsSet
                .Builder()
                .issuer(keycloak.issuerUri)
                .audience("oms-api")
                .expirationTime(Date.from(Instant.now().plusSeconds(300)))
                .claim("preferred_username", username)
                .build()
        mockMvc.get("/me") { headers { setBearerAuth(keycloak.sign(claims)) } }
    }

    @Given("the service fails unexpectedly while handling a request")
    fun serviceFails() {
        failingPath = "/failure"
    }

    @When("{string} sends that request")
    fun sendsFailingRequest(username: String) {
        val accessToken = keycloak.accessTokenFor(username)
        response = mockMvc.get(failingPath) { headers { setBearerAuth(accessToken) } }
    }

    @Then("the logs contain the details of the error with its trace ID")
    fun logsExplainError() {
        val error = logs.entries.single { INTERNAL_DETAIL in it }
        assertContains(error, " ERROR ")
        assertContains(error, "at ${FailingController::class.qualifiedName}.fail")
        assertContains(error, "[${returnedTraceId()}-")
        assertEquals(1, logs.lines.count { "GET /failure -> 500 user=alice " in it }, "Request log line")
    }

    @Then("the caller only receives a general error message and the trace ID")
    fun callerReceivesGeneralError() {
        response.andExpect {
            status { isInternalServerError() }
            jsonPath("$.detail") { value("An unexpected error occurred. Please report it with the trace ID.") }
            jsonPath("$.traceId") { value(returnedTraceId()) }
        }
        val answer = response.andReturn().response.contentAsString
        listOf(INTERNAL_DETAIL, "Exception", FailingController::class.simpleName!!).forEach {
            assertFalse(it in answer, "The answer reveals '$it': $answer")
        }
    }

    private fun returnedTraceId() = checkNotNull(response.andReturn().response.getHeader("X-Trace-Id"))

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

    @Then("the response contains the trace ID of the logged line")
    fun responseContainsTraceId() {
        val loggedLine = logs.lines.single { "GET /me -> 200 " in it }
        val loggedTraceId = checkNotNull(Regex("""\[([0-9a-f]{32})-""").find(loggedLine)).groupValues[1]
        response.andExpect { header { string("X-Trace-Id", loggedTraceId) } }
    }
}
