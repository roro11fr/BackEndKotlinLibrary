package com.example.dem.service

import com.example.dem.controller.AuthorCreateReq
import com.example.dem.controller.AuthorResp
import com.example.dem.repo.AuthorRepository
import com.example.dem.repo.BookRepository
import com.example.dem.domain.Author
import io.mockk.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.util.Optional

class AuthorServiceTest {

    private val authors = mockk<AuthorRepository>()
    private val books = mockk<BookRepository>()
    private val service = AuthorService(authors, books)

    @Test
    fun shouldCreateAuthor() {
        val req = AuthorCreateReq("Zlatan")
        every { authors.save(any()) } returns Author(req.name).apply { id = 50L }

        val resp = service.createAuthor(req)

        assertThat(resp).isEqualTo(AuthorResp(50L, "Zlatan"))
        verify { authors.save(any()) }
    }

    @Test
    fun shouldGetAuthor() {
        val author = Author("mircea").apply { id = 50L }
        every { authors.findById(50L) } returns Optional.of(author)

        val resp = service.getAuthor(50L)

        assertThat(resp).isEqualTo(AuthorResp(50L, "mircea"))
        verify { authors.findById(50L) }
    }

    @Test
    fun shouldDeleteAuthorWithoutBooks() {
        every { authors.existsById(5L) } returns true
        every { books.existsByAuthorId(5L) } returns false
        every { authors.deleteById(5L) } just Runs

        service.deleteAuthor(5L, force = false)

        verifyOrder {
            authors.existsById(5L)
            books.existsByAuthorId(5L)
            authors.deleteById(5L)
        }
    }

    @Test
    fun shouldForceDeleteAuthorWithBooks() {
        every { authors.existsById(7L) } returns true
        every { books.existsByAuthorId(7L) } returns true
        every { books.deleteAllByAuthorId(7L) } returns 3
        every { authors.deleteById(7L) } returns Unit

        service.deleteAuthor(7L, force = true)

        verifyOrder {
            authors.existsById(7L)
            books.existsByAuthorId(7L)
            books.deleteAllByAuthorId(7L)
            authors.deleteById(7L)
        }
        confirmVerified(authors, books)
    }
}
