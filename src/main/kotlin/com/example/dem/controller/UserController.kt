package com.example.dem.controller

import com.example.dem.service.UserService
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(private val service: UserService) {

    @GetMapping
    fun list(page: Pageable) = service.list(page)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long) = service.get(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody req: UserCreateReq) = service.create(req)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ApiMessage {
        service.delete(id)
        return ApiMessage("User $id deleted")
    }
}
