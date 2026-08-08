package com.example.outboxpractice.application.outbox

import com.example.outboxpractice.domain.outbox.OutboxEventPublisher
import com.example.outboxpractice.domain.outbox.OutboxRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class OutboxRelayService(
    private val outboxRepository: OutboxRepository,
    private val outboxEventPublisher: OutboxEventPublisher
) {
    private val logger = LoggerFactory.getLogger(OutboxRelayService::class.java)

    fun relayPendingEvents() {
        val pendingEvents = outboxRepository.findPendingEvents()

        for (outboxEvent in pendingEvents) {
            try {
                outboxEventPublisher.publish(outboxEvent)
                outboxEvent.markProcessed()

                outboxRepository.save(outboxEvent)
            } catch (e: Exception) {
                logger.error("Failed to publish outbox event", e)
            }
        }
    }
}