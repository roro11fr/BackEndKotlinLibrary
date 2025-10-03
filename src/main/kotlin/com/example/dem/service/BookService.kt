package com.example.dem.service

import com.example.dem.controller.BookCreateReq
import com.example.dem.controller.BookResp
import com.example.dem.domain.Book
import com.example.dem.repo.AuthorRepository
import com.example.dem.repo.BookRepository
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class BookService(
    private val authors: AuthorRepository,
    private val books: BookRepository
) {

    @Transactional
    fun createBook(req: BookCreateReq): BookResp {
        val author = authors.findById(req.authorId).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Author ${req.authorId} not found")
        }
        val saved = books.save(Book(req.title, req.year, author))
        return toBookResp(saved)
    }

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

    private fun toBookResp(b: Book) = BookResp(
        id = b.id!!,
        title = b.title,
        year = b.year,
        authorName = b.author.name
    )
}
