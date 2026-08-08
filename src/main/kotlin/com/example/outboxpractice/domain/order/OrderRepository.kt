package com.example.outboxpractice.domain.order

import java.util.UUID

interface OrderRepository {
    fun save(order: Order): Order

    fun findById(id: UUID): Order?
}