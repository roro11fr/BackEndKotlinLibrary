package com.example.dem.repo

import com.example.dem.domain.Book
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional

interface BookRepository : JpaRepository<Book, Long> {

    fun existsByAuthorId(authorId: Long): Boolean
    fun findAllByAuthorId(authorId: Long, pageable: Pageable): Page<Book>

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("delete from Book b where b.author.id = :authorId")
    fun deleteAllByAuthorId(@Param("authorId") authorId: Long): Int
}
