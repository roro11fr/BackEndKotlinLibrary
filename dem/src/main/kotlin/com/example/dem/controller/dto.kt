package com.example.dem.controller

import jakarta.validation.constraints.*

data class UserCreateReq(
    @field:NotBlank @field:Size(max = 100)
    val username: String,
    @field:NotBlank @field:Email @field:Size(max = 255)
    val email: String,
    @field:NotBlank @field:Size(min = 4, max = 72)
    val password: String
)

data class UserResp(
    val id: Long,
    val username: String,
    val email: String
)


data class AuthorCreateReq(@field:NotBlank @field:Size(max = 200) val name: String)
data class AuthorResp(val id: Long, val name: String)

data class BookCreateReq(
    @field:NotBlank @field:Size(max = 250) val title: String,
    @field:Min(0) val year: Int,
    @field:Positive val authorId: Long
)
data class BookResp(val id: Long, val title: String, val year: Int, val authorName: String)

data class ApiMessage(val message: String)
