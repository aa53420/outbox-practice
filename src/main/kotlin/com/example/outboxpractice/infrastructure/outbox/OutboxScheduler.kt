package com.example.outboxpractice.infrastructure.outbox

import com.example.outboxpractice.application.outbox.OutboxRelayService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class OutboxScheduler(
    private val outboxRelayService: OutboxRelayService
) {
    @Scheduled(fixedDelay = 5000)
    fun scheduleRelayPendingEvents() {
        outboxRelayService.relayPendingEvents()
    }
}