package com.example.dem.security
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class TokenBlacklistService(private val redis: StringRedisTemplate) {
    private val prefix = "jwt:blacklist:"
    fun revoke(jti: String, ttl: Duration) = redis.opsForValue().set(prefix + jti, "1", ttl)
    fun isRevoked(jti: String?): Boolean = !jti.isNullOrBlank() && (redis.hasKey(prefix + jti) == true)
}
