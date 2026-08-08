package com.example.outboxpractice.presentation.api.order

import com.example.outboxpractice.domain.order.Order
import com.example.outboxpractice.domain.order.OrderStatus
import java.time.Instant
import java.util.UUID

data class OrderResponse(
    val id: UUID,
    val product: String,
    val quantity: Int,
    val status: OrderStatus,
    val createdAt: Instant
) {
    companion object {
        fun from(order: Order): OrderResponse {
            return OrderResponse(
                id = order.id,
                product = order.product,
                quantity = order.quantity,
                status = order.status,
                createdAt = order.createdAt
            )
        }
    }
}
