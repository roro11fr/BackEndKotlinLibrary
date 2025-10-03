package com.example.dem.controller

import com.example.dem.service.BookService
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/books")
class BookController(
    private val service: BookService
) {

    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    fun createBook(@Valid @RequestBody req: BookCreateReq) =
        service.createBook(req)

    @GetMapping("/{id}")
    fun getBook(@PathVariable id: Long) =
        service.getBook(id)

    @GetMapping("")
    fun listBooks(
        page: Pageable,
        @RequestParam(name = "authorId", required = false) authorId: Long?
    ) = service.listBooks(page, authorId)

    @DeleteMapping("/{id}")
    fun deleteBook(@PathVariable id: Long): ApiMessage {
        service.deleteBook(id)
        return ApiMessage("Book $id deleted")
    }
}
