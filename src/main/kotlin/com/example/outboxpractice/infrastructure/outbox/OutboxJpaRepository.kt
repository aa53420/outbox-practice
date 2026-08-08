package com.example.outboxpractice.infrastructure.outbox

import com.example.outboxpractice.domain.outbox.Outbox
import com.example.outboxpractice.domain.outbox.OutboxStatus
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface OutboxJpaRepository: JpaRepository<Outbox, UUID> {
    fun findByStatusOrderByCreatedAtAsc(status: OutboxStatus): List<Outbox>
}