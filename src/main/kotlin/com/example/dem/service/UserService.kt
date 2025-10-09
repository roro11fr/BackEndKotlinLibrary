package com.example.dem.service

import com.example.dem.controller.UserCreateReq
import com.example.dem.controller.UserResp
import com.example.dem.domain.Role
import com.example.dem.domain.User
import com.example.dem.repo.UserRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class UserService(
    private val repo: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {
    @Transactional
    fun create(req: UserCreateReq): UserResp {
        val hash = passwordEncoder.encode(req.password)
        val saved = repo.save(User(req.username, req.email, hash, role = Role.USER))
        return UserResp(saved.id!!, saved.username, saved.email)
    }

    fun list(page: Pageable): Page<UserResp> =
        repo.findAll(page).map { u -> UserResp(u.id!!, u.username, u.email) }

    fun get(id: Long): UserResp {
        val u = repo.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found")
        }
        return UserResp(u.id!!, u.username, u.email)
    }

    @Transactional
    fun delete(id: Long) {
        if (!repo.existsById(id)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found")
        }
        repo.deleteById(id)
    }
}
