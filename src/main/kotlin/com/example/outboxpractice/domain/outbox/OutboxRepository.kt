package com.example.outboxpractice.domain.outbox

interface OutboxRepository {
    fun save(outbox: Outbox): Outbox

    fun findPendingEvents(): List<Outbox>
}