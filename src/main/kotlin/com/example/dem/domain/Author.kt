package com.example.dem.domain

import jakarta.persistence.*

@Entity
@Table(name = "authors")
class Author(
    @Column(nullable = false, length = 200)
    var name: String
) {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @OneToMany(mappedBy = "author", cascade = [CascadeType.ALL], orphanRemoval = true)
    val books: MutableList<Book> = mutableListOf()
}
