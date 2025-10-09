package com.example.dem.security
import org.springframework.security.oauth2.core.*
import org.springframework.security.oauth2.jwt.Jwt

class BlacklistJwtValidator(private val blacklist: TokenBlacklistService) : OAuth2TokenValidator<Jwt> {
    override fun validate(token: Jwt): OAuth2TokenValidatorResult =
        if (blacklist.isRevoked(token.id))
            OAuth2TokenValidatorResult.failure(OAuth2Error("token_revoked", "Token has been revoked", null))
        else OAuth2TokenValidatorResult.success()
}
