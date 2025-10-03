package com.example.dem.service

import com.example.dem.controller.*
import com.example.dem.domain.Author
import com.example.dem.domain.Book
import com.example.dem.repo.AuthorRepository
import com.example.dem.repo.BookRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class LibraryService(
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
            books.deleteAllByAuthorId(id)   // ✅ șterge 3 rânduri într-o singură interogare
        }
        authors.deleteById(id)
    }

    @Transactional
    fun createBook(req: BookCreateReq): BookResp {
        val author = authors.findById(req.authorId).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Author ${req.authorId} not found")
        }
        val saved = books.save(Book(req.title, req.year, author))
        return BookResp(saved.id!!, saved.title, saved.year, authorName = author.name)
    }


    fun toBookResp(b: Book) = BookResp(
        id = b.id!!,
        title = b.title,
        year = b.year,
        authorName = b.author.name
    )

    fun listBooks(pageable: Pageable, authorId: Long?) =
        (if (authorId != null) books.findAllByAuthorId(authorId, pageable)
        else books.findAll(pageable))
            .map(::toBookResp)

    fun getBook(id: Long) =
        toBookResp(
            books.findById(id).orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Book $id not found")
            }
        )

    @Transactional
    fun deleteBook(id: Long) {
        if (!books.existsById(id)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Book $id not found")
        }
        books.deleteById(id)
    }
}
