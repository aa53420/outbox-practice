package com.example.outboxpractice.infrastructure.order

import com.example.outboxpractice.domain.order.Order
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface OrderJpaRepository: JpaRepository<Order, UUID>