package com.example.outboxpractice.infrastructure.order

import com.example.outboxpractice.domain.order.Order
import com.example.outboxpractice.domain.order.OrderRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class OrderRepositoryAdapter(
    private val orderJpaRepository: OrderJpaRepository
) : OrderRepository {

    override fun save(order: Order): Order {
        return orderJpaRepository.save(order)
    }

    override fun findById(id: UUID): Order? {
        return orderJpaRepository.findById(id)
            .orElse(null)
    }
}