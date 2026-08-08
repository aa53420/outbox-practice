package com.example.outboxpractice.application.order

import com.example.outboxpractice.domain.order.Order
import com.example.outboxpractice.domain.order.OrderCreatedEvent
import com.example.outboxpractice.domain.order.OrderRepository
import com.example.outboxpractice.domain.order.OrderStatus
import com.example.outboxpractice.domain.outbox.Outbox
import com.example.outboxpractice.domain.outbox.OutboxRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.UUID

@Service
class OrderCreateService(
    private val orderRepository: OrderRepository,
    private val outboxRepository: OutboxRepository,
    private val objectMapper: ObjectMapper
) {
    @Transactional
    fun createOrder(
        product: String,
        quantity: Int
    ): Order {
        require(quantity > 0) { "Quantity must be greater than 0" }

        val order = Order(
            id = UUID.randomUUID(),
            product = product,
            quantity = quantity,
            status = OrderStatus.CREATED,
            createdAt = Instant.now()
        )

        orderRepository.save(order)

        val orderCreatedEvent = OrderCreatedEvent.from(order)
        val payload = objectMapper.writeValueAsString(orderCreatedEvent)
        outboxRepository.save(
            Outbox(
                id = UUID.randomUUID(),
                aggregateType = Order.AGGREGATE_TYPE,
                aggregateId = orderCreatedEvent.orderId.toString(),
                eventType = OrderCreatedEvent.EVENT_TYPE,
                payload = payload
            )
        )

        return order
    }
}