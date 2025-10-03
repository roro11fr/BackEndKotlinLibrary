package com.example.dem.domain

import jakarta.persistence.*

@Entity
@Table(name = "books")
class Book(
    @Column(nullable = false, length = 250)
    var title: String,

    @Column(nullable = false)
    var year: Int,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    var author: Author
) {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
