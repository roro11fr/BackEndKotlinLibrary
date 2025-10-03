package com.example.dem.repo

import com.example.dem.domain.Author
import  org.springframework.data.jpa.repository.JpaRepository

interface AuthorRepository : JpaRepository <Author, Long>