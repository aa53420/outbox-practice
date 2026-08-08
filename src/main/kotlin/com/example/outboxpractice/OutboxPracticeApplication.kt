package com.example.outboxpractice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class OutboxPracticeApplication

fun main(args: Array<String>) {
    runApplication<OutboxPracticeApplication>(*args)
}
