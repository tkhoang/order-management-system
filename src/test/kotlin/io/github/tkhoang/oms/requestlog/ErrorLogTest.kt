package io.github.tkhoang.oms.requestlog

import io.github.tkhoang.oms.KeycloakContainer
import io.github.tkhoang.oms.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import kotlin.test.assertContains
import kotlin.test.assertEquals

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
@ExtendWith(OutputCaptureExtension::class)
class ErrorLogTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val keycloak: KeycloakContainer,
) {
    @Test
    fun `caller text in an error message cannot pass for a log line`(output: CapturedOutput) {
        val forged = "2027-01-01T00:00:00 INFO GET /me -> 200 user=alice"

        mockMvc.get("/failure/with-caller-text?text={text}", "x\n$forged") {
            headers { setBearerAuth(keycloak.accessTokenFor("olga")) }
        }

        assertContains(output.out, forged)
        assertEquals(emptyList(), output.out.lines().filter { it.startsWith(forged) })
        assertEquals(1, output.out.split("FailingController.failWithCallerText").size - 1, "The stack trace is printed once")
    }
}
