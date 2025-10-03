package com.example.dem.service

import com.example.dem.controller.BookCreateReq
import com.example.dem.controller.BookResp
import com.example.dem.domain.Author
import com.example.dem.domain.Book
import com.example.dem.repo.AuthorRepository
import com.example.dem.repo.BookRepository
import io.mockk.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.util.Optional

class BookServiceTest {

    private val books = mockk<BookRepository>()
    private val authors = mockk<AuthorRepository>()
    private val service = BookService(authors, books)

    @Test
    fun shouldCreateBook() {
        val req = BookCreateReq("Clean book", 2004, 10L)
        val author = Author("Robert C.Michael").apply { id = 10L }
        val book = Book(req.title, req.year, author).apply { id = 11L }

        every { authors.findById(10L) } returns Optional.of(author)
        every { books.save(any()) } returns book

        val resp = service.createBook(req)

        assertThat(resp).isEqualTo(BookResp(11L, "Clean book", 2004, "Robert C.Michael"))
        verifyOrder {
            authors.findById(10L)
            books.save(any())
        }
    }

    @Test
    fun shouldntCreateBook_whenAuthorMissing() {
        val req = BookCreateReq("Mommy", 2030, 15L)
        every { authors.findById(15L) } returns Optional.empty()

        val ex = assertThrows<ResponseStatusException> { service.createBook(req) }
        assertThat(ex.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
        assertThat(ex.reason).isEqualTo("Author 15 not found")

        verify(exactly = 1) { authors.findById(15L) }
        verify(exactly = 0) { books.save(any()) }
    }

    @Test
    fun shouldDeleteBook() {
        every { books.existsById(9L) } returns true
        every { books.deleteById(9L) } just Runs

        service.deleteBook(9L)

        verifyOrder {
            books.existsById(9L)
            books.deleteById(9L)
        }
    }

    @Test
    fun shouldGetBook() {
        val author = Author("Satra").apply { id = 11L }
        val book = Book("OSod", 2001, author).apply { id = 50L }

        every { books.findById(50L) } returns Optional.of(book)

        val resp = service.getBook(50L)
        assertThat(resp).isEqualTo(BookResp(50L, "OSod", 2001, "Satra"))

        verify { books.findById(50L) }
    }
}
