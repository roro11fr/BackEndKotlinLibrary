package com.example.dem

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class DemApplication

fun main(args: Array<String>) {
	runApplication<DemApplication>(*args)
    println("Sa")
}
