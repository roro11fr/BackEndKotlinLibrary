package com.example.dem.config

import com.example.dem.security.BlacklistJwtValidator
import com.example.dem.security.TokenBlacklistService
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtTimestampValidator
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import java.util.Base64
import javax.crypto.spec.SecretKeySpec

@Configuration
@EnableMethodSecurity
class SecurityConfig(
    @Value("\${app.jwt.secret}") private val jwtSecret: String
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .cors { } // folosește bean-ul de mai jos
            .authorizeHttpRequests {
                it
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // preflight CORS

                    .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()

                    .requestMatchers(HttpMethod.GET, "/api/authors/**", "/api/books/**").permitAll()

                    .requestMatchers(HttpMethod.POST, "/api/authors/**", "/api/books/**").authenticated()
                    .requestMatchers(HttpMethod.PUT,  "/api/authors/**", "/api/books/**").authenticated()
                    .requestMatchers(HttpMethod.PATCH,"/api/authors/**", "/api/books/**").authenticated()

                    .requestMatchers("/api/users/**").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")

                    .anyRequest().authenticated()
            }
            .oauth2ResourceServer { cfg ->
                cfg.jwt { it.jwtAuthenticationConverter(jwtAuthConverter()) }
            }

        return http.build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val cors = CorsConfiguration().apply {
            allowedOrigins = listOf("http://localhost:5173") // Vite (atenție: 'localhost' lower-case)
            // alternativ în dev: allowedOriginPatterns = listOf("http://localhost:*")
            allowedMethods = listOf("GET","POST","PUT","PATCH","DELETE","OPTIONS")
            allowedHeaders = listOf("Authorization","Content-Type")
            exposedHeaders = listOf("Authorization")
            allowCredentials = false
        }
        return UrlBasedCorsConfigurationSource().also {
            it.registerCorsConfiguration("/**", cors)
        }
    }

    // "roles": ["USER","ADMIN"]
    @Bean
    fun jwtAuthConverter(): JwtAuthenticationConverter {
        val conv = JwtGrantedAuthoritiesConverter().apply {
            setAuthoritiesClaimName("roles")
            setAuthorityPrefix("ROLE_")
        }
        return JwtAuthenticationConverter().apply {
            setJwtGrantedAuthoritiesConverter(conv)
        }
    }

    @Bean
    fun jwtDecoder(blacklist: TokenBlacklistService): JwtDecoder {
        val keyBytes = Base64.getDecoder().decode(jwtSecret.trim())
        val key = SecretKeySpec(keyBytes, "HmacSHA256")
        val decoder = NimbusJwtDecoder.withSecretKey(key).build()
        decoder.setJwtValidator(
            DelegatingOAuth2TokenValidator(
                JwtTimestampValidator(),
                BlacklistJwtValidator(blacklist)
            )
        )
        return decoder
    }

    @Bean
    fun authenticationManager(cfg: AuthenticationConfiguration): AuthenticationManager =
        cfg.authenticationManager

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
}