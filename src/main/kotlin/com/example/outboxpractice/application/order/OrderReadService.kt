package com.example.outboxpractice.application.order

import com.example.outboxpractice.domain.order.Order
import com.example.outboxpractice.domain.order.OrderNotFoundException
import com.example.outboxpractice.domain.order.OrderRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class OrderReadService(
    private val orderRepository: OrderRepository
) {
    fun getOrder(id: UUID): Order {
        return orderRepository.findById(id)
            ?: throw OrderNotFoundException(id)
    }
}