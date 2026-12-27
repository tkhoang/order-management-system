package io.github.tkhoang.oms

import com.github.dockerjava.api.command.InspectContainerResponse
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.RSASSASigner
import com.nimbusds.jose.jwk.RSAKey
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.test.context.DynamicPropertyRegistrar
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.utility.DockerImageName
import org.testcontainers.utility.MountableFile
import tools.jackson.databind.JsonNode
import java.util.Base64

/** Real Keycloak loaded with the same realm file as local development. */
class KeycloakContainer : GenericContainer<KeycloakContainer>(DockerImageName.parse("quay.io/keycloak/keycloak:26.8.4")) {
    init {
        withCommand("start-dev", "--import-realm")
        withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", ADMIN)
        withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", ADMIN)
        withCopyFileToContainer(
            MountableFile.forHostPath("keycloak/oms-realm.json"),
            "/opt/keycloak/data/import/oms-realm.json",
        )
        withExposedPorts(HTTP_PORT)
        waitingFor(Wait.forHttp("/realms/oms/.well-known/openid-configuration").forPort(HTTP_PORT))
    }

    /** Trusted by the realm, so that tests can sign tokens which are valid except for one chosen defect. */
    private val testKey: RSAKey = RSAKeyGenerator(2048).generate()

    private val baseUrl: String
        get() = "http://$host:${getMappedPort(HTTP_PORT)}"

    val issuerUri: String
        get() = "$baseUrl/realms/oms"

    fun accessTokenFor(username: String): String = requestToken("oms", "oms-dev", username, "$username-dev-only")

    /** Creates an account the way the admin console does, on behalf of [actor], and returns the HTTP status. */
    fun createAccount(
        actor: String,
        newUsername: String,
    ): Int =
        RestClient
            .create()
            .post()
            .uri("$baseUrl/admin/realms/oms/users")
            .headers { it.setBearerAuth(requestToken("oms", "admin-cli", actor, "$actor-dev-only")) }
            .contentType(MediaType.APPLICATION_JSON)
            .body(mapOf("username" to newUsername, "enabled" to true))
            .exchange { _, response -> response.statusCode.value() }

    fun accountExists(username: String): Boolean {
        val accounts =
            RestClient
                .create()
                .get()
                .uri("$baseUrl/admin/realms/oms/users?exact=true&username={username}", username)
                .headers { it.setBearerAuth(requestToken("master", "admin-cli", ADMIN, ADMIN)) }
                .retrieve()
                .body(JsonNode::class.java)
        return checkNotNull(accounts).size() > 0
    }

    fun openLoginPage(): ResponseEntity<String> = openPage("auth")

    fun openRegistrationPage(): ResponseEntity<String> = openPage("registrations")

    /** Opens a page as an anonymous browser would, through Keycloak's built-in account application. */
    private fun openPage(page: String): ResponseEntity<String> =
        RestClient
            .create()
            .get()
            .uri(
                "$issuerUri/protocol/openid-connect/$page?client_id=account-console&response_type=code&scope=openid" +
                    "&redirect_uri={redirectUri}&code_challenge_method=S256&code_challenge={challenge}",
                "$issuerUri/account/",
                "a".repeat(43),
            ).retrieve()
            .onStatus({ it.isError }) { _, _ -> }
            .toEntity(String::class.java)

    fun sign(claims: JWTClaimsSet): String =
        SignedJWT(JWSHeader(JWSAlgorithm.RS256), claims).apply { sign(RSASSASigner(testKey)) }.serialize()

    override fun containerIsStarted(containerInfo: InspectContainerResponse) = trustTestKey()

    private fun trustTestKey() {
        val privateKey = Base64.getEncoder().encodeToString(testKey.toPrivateKey().encoded)
        val keyProvider =
            mapOf(
                "name" to "test-key",
                "providerId" to "rsa",
                "providerType" to "org.keycloak.keys.KeyProvider",
                "config" to
                    mapOf(
                        "privateKey" to listOf(privateKey),
                        "algorithm" to listOf("RS256"),
                        "enabled" to listOf("true"),
                        "active" to listOf("true"),
                        // Lower than the realm's own key, which keeps signing Keycloak's tokens.
                        "priority" to listOf("0"),
                    ),
            )
        RestClient
            .create()
            .post()
            .uri("$baseUrl/admin/realms/oms/components")
            .headers { it.setBearerAuth(requestToken("master", "admin-cli", ADMIN, ADMIN)) }
            .contentType(MediaType.APPLICATION_JSON)
            .body(keyProvider)
            .retrieve()
            .toBodilessEntity()
    }

    private fun requestToken(
        realm: String,
        clientId: String,
        username: String,
        password: String,
    ): String {
        val form =
            LinkedMultiValueMap<String, String>().apply {
                add("grant_type", "password")
                add("client_id", clientId)
                add("username", username)
                add("password", password)
            }
        val response =
            RestClient
                .create()
                .post()
                .uri("$baseUrl/realms/$realm/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode::class.java)
        return checkNotNull(response) { "Keycloak returned no token for $username" }.get("access_token").asString()
    }

    private companion object {
        const val HTTP_PORT = 8080
        const val ADMIN = "admin"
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
