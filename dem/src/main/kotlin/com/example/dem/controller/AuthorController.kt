package com.example.dem.controller

import com.example.dem.service.AuthorService
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/authors")
class AuthorController(
    private val service: AuthorService
) {

    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    fun createAuthor(@Valid @RequestBody req: AuthorCreateReq) =
        service.createAuthor(req)

    @GetMapping("")
    fun listAuthors(page: Pageable) =
        service.listAuthors(page)

    @GetMapping("/{authorId}")
    fun getAuthor(@PathVariable authorId: Long) =
        service.getAuthor(authorId)

    @DeleteMapping("/{id}")
    fun deleteAuthor(
        @PathVariable id: Long,
        @RequestParam(defaultValue = "false") force: Boolean
    ): ResponseEntity<ApiMessage> {
        service.deleteAuthor(id, force)
        return ResponseEntity.ok(
            ApiMessage(if (force) "Author and books deleted" else "Author deleted")
        )
    }
}
