package com.example.outboxpractice.infrastructure.outbox

import com.example.outboxpractice.domain.outbox.Outbox
import com.example.outboxpractice.domain.outbox.OutboxRepository
import com.example.outboxpractice.domain.outbox.OutboxStatus
import org.springframework.stereotype.Repository

@Repository
class OutboxRepositoryAdapter(
    private val outboxJpaRepository: OutboxJpaRepository
): OutboxRepository {

    override fun save(outbox: Outbox): Outbox {
        return outboxJpaRepository.save(outbox)
    }

    override fun findPendingEvents(): List<Outbox> {
        return outboxJpaRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING)
    }
}