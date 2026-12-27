package io.github.tkhoang.oms

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistrar
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.utility.DockerImageName
import org.testcontainers.utility.MountableFile
import tools.jackson.databind.JsonNode

/** Real Keycloak loaded with the same realm file as local development. */
class KeycloakContainer : GenericContainer<KeycloakContainer>(DockerImageName.parse("quay.io/keycloak/keycloak:26.8.4")) {
    init {
        withCommand("start-dev", "--import-realm")
        withCopyFileToContainer(
            MountableFile.forHostPath("keycloak/oms-realm.json"),
            "/opt/keycloak/data/import/oms-realm.json",
        )
        withExposedPorts(HTTP_PORT)
        waitingFor(Wait.forHttp("/realms/oms/.well-known/openid-configuration").forPort(HTTP_PORT))
    }

    val issuerUri: String
        get() = "http://$host:${getMappedPort(HTTP_PORT)}/realms/oms"

    fun accessTokenFor(username: String): String {
        val form =
            LinkedMultiValueMap<String, String>().apply {
                add("grant_type", "password")
                add("client_id", "oms-dev")
                add("username", username)
                add("password", "$username-dev-only")
            }
        val response =
            RestClient
                .create()
                .post()
                .uri("$issuerUri/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode::class.java)
        return checkNotNull(response) { "Keycloak returned no token for $username" }.get("access_token").asString()
    }

    private companion object {
        const val HTTP_PORT = 8080
    }
}

/**
 * A plain `@Configuration`, not `@TestConfiguration`: component scanning then finds it,
 * so the existing test classes get Keycloak without being modified.
 */
@Configuration(proxyBeanMethods = false)
class KeycloakTestSupport {
    @Bean
    fun keycloakContainer() = KeycloakContainer()

    @Bean
    fun keycloakProperties(keycloak: KeycloakContainer) =
        DynamicPropertyRegistrar { registry ->
            registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri") { keycloak.issuerUri }
        }
}
