package com.example.dem.security

import com.example.dem.repo.UserRepository
import org.springframework.aot.hint.TypeReference.listOf
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class JpaUserDetailsService(
    private val users: UserRepository
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val u = users.findByUsername(username)
            .orElseThrow { UsernameNotFoundException("User $username not found") }

        val authorities = listOf(SimpleGrantedAuthority("ROLE_${u.role.name}"))
        return org.springframework.security.core.userdetails.User
            .withUsername(u.username)
            .password(u.passwordHash)
            .authorities(authorities)
            .accountExpired(false).accountLocked(false)
            .credentialsExpired(false).disabled(false)
            .build()
    }
}
