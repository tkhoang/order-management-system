package io.github.tkhoang.oms.bdd

import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get

class HealthSteps(
    private val mockMvc: MockMvc,
) {
    private lateinit var result: ResultActionsDsl

    @When("an operator checks the service health")
    fun checkHealth() {
        result = mockMvc.get("/actuator/health")
    }

    @Then("the service reports that it is up")
    fun serviceIsUp() {
        result.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UP") }
        }
    }
}
