package com.example.dem.service

import com.example.dem.controller.AuthorCreateReq
import com.example.dem.controller.AuthorResp
import com.example.dem.controller.ApiMessage
import com.example.dem.repo.AuthorRepository
import com.example.dem.repo.BookRepository
import com.example.dem.domain.Author
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class AuthorService(
    private val authors: AuthorRepository,
    private val books: BookRepository
) {

    @Transactional
    fun createAuthor(req: AuthorCreateReq): AuthorResp {
        val saved = authors.save(Author(req.name))
        return AuthorResp(saved.id!!, saved.name)
    }

    fun listAuthors(pageable: Pageable): Page<AuthorResp> =
        authors.findAll(pageable).map { a -> AuthorResp(a.id!!, a.name) }

    fun getAuthor(id: Long): AuthorResp {
        val a = authors.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Author $id not found")
        }
        return AuthorResp(a.id!!, a.name)
    }

    @Transactional
    fun deleteAuthor(id: Long, force: Boolean) {
        if (!authors.existsById(id)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Author $id not found")
        }
        val hasBooks = books.existsByAuthorId(id)
        if (hasBooks && !force) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Author $id has books")
        }
        if (hasBooks && force) {
            books.deleteAllByAuthorId(id) // ștergere bulk
        }
        authors.deleteById(id)
    }
}
