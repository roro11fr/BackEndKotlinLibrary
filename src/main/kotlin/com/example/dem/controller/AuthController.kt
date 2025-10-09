package com.example.dem.controller

import com.example.dem.security.JwtService
import com.example.dem.security.TokenBlacklistService
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.Duration
import java.time.Instant

data class LoginRequest(
    @field:NotBlank val username: String,
    @field:NotBlank val password: String
)
data class TokenResponse(val token: String)

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authManager: AuthenticationManager,
    private val jwt: JwtService,
    private val userService: com.example.dem.service.UserService,
    private val blacklist: TokenBlacklistService
) {
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@RequestBody req: LoginRequest): TokenResponse {
        try {
            val authReq = UsernamePasswordAuthenticationToken(req.username, req.password)
            val auth = authManager.authenticate(authReq)   // succes -> conține authorities
            val roles = auth.authorities
                .map { it.authority.removePrefix("ROLE_") } // ["USER"] / ["ADMIN"]
            return TokenResponse(jwt.generate(req.username, roles))
        } catch (_: AuthenticationException) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials")
        }
    }


    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@RequestBody req: UserCreateReq): ApiMessage {
        userService.create(req)
        return ApiMessage("User registered")
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logout(@AuthenticationPrincipal jwt: Jwt) {
        val jti = jwt.id ?: return
        val now = Instant.now()
        val exp = jwt.expiresAt ?: now.plusSeconds(3600)
        var ttl = Duration.between(now, exp)
        if (ttl.isNegative || ttl.isZero) ttl = Duration.ofSeconds(1)

        blacklist.revoke(jti, ttl)
    }
}
