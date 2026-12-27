package io.github.tkhoang.oms.access

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.web.SecurityFilterChain

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {
    /** Every endpoint requires a valid access token and at least one role, unless it is explicitly opened here. */
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            authorizeHttpRequests {
                authorize("/actuator/health", permitAll)
                authorize(anyRequest, hasAnyRole(*Role.entries.map { it.name }.toTypedArray()))
            }
            oauth2ResourceServer { jwt { jwtAuthenticationConverter = rolesConverter() } }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            // CSRF targets browser cookies; this API only accepts bearer tokens.
            csrf { disable() }
        }
        return http.build()
    }

    private fun rolesConverter() =
        JwtAuthenticationConverter().apply {
            setJwtGrantedAuthoritiesConverter { accessToken ->
                CurrentUser.rolesIn(accessToken).map { SimpleGrantedAuthority("ROLE_${it.name}") }
            }
        }
}
