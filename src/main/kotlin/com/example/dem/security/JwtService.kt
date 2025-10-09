package com.example.dem.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.security.Keys
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

@Component
class JwtService(
    @Value("\${app.jwt.secret}") private val secret: String,
    @Value("\${app.jwt.issuer:}") private val issuer: String?,
    @Value("\${app.jwt.expiration-seconds}") private val expirationSeconds: Long
) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val key: SecretKey by lazy {
        val cleaned = secret.trim().removePrefix("\"").removeSuffix("\"")
            .removePrefix("'").removeSuffix("'")
            .replace("\\s".toRegex(), "")
            .replace("-", "+").replace("_", "/")
        val padded = cleaned + "=".repeat((4 - cleaned.length % 4) % 4)
        val bytes = Base64.getDecoder().decode(padded)
        require(bytes.size >= 32) { "JWT_SECRET too short: ${bytes.size} bytes" }
        Keys.hmacShaKeyFor(bytes)
    }

    /** Generează token cu jti + roles */
    fun generate(username: String, roles: List<String>): String {
        val now = Date()
        val exp = Date(now.time + expirationSeconds * 1000)
        val b = Jwts.builder()
            .setId(UUID.randomUUID().toString())        // <- jti (NECESAR pt logout)
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(exp)
            .claim("roles", roles)                       // <- claim pt Spring Security
            .signWith(key)
        if (!issuer.isNullOrBlank()) b.setIssuer(issuer)
        return b.compact()
    }

    // păstrez și varianta simplă, dacă vrei
    fun generate(username: String): String = generate(username, emptyList())

    fun extractUsername(token: String): String =
        Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).body.subject

    fun isValid(token: String, expected: String): Boolean =
        try {
            val claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).body
            val notExpired = claims.expiration.after(Date())
            val issuerOk = issuer.isNullOrBlank() || claims.issuer == issuer
            claims.subject == expected && notExpired && issuerOk
        } catch (_: JwtException) { false }
}