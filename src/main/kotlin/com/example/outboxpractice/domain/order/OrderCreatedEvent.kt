package com.example.outboxpractice.domain.order

import java.time.Instant
import java.util.UUID

data class OrderCreatedEvent(
    var orderId: UUID,
    val product: String,
    val quantity: Int,
    val occurredAt: Instant
) {
    companion object {
        const val EVENT_TYPE = "OrderCreated"

        fun from(order: Order): OrderCreatedEvent {
            return OrderCreatedEvent(
                orderId = order.id,
                product = order.product,
                quantity = order.quantity,
                occurredAt = order.createdAt
            )
        }
    }
}
