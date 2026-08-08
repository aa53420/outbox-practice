package com.example.outboxpractice.infrastructure.outbox

import com.example.outboxpractice.domain.outbox.Outbox
import com.example.outboxpractice.domain.outbox.OutboxEventPublishException
import com.example.outboxpractice.domain.outbox.OutboxEventPublisher
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class KafkaOutboxEventPublisher(
    private val kafkaTemplate: KafkaTemplate<String, String>
): OutboxEventPublisher {
    override fun publish(
        event: Outbox
    ) {
        try {
            kafkaTemplate.send("order-events", event.aggregateId, event.payload).get()
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw OutboxEventPublishException(e)
        } catch (e: Exception) {
            throw OutboxEventPublishException(e)
        }
    }
}