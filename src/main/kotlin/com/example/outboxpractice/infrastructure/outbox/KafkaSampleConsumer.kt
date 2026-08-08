package com.example.outboxpractice.infrastructure.outbox

import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class KafkaSampleConsumer {

    private val logger = LoggerFactory.getLogger(KafkaSampleConsumer::class.java)

    @KafkaListener(topics = ["order-events"])
    fun consume(record: ConsumerRecord<String, String>) {
        logger.info(
            "order-events topic received: partition=${record.partition()}, key=${record.key()}, value=${record.value()}"
        )
    }
}
