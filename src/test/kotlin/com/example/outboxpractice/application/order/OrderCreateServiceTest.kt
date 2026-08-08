package com.example.outboxpractice.application.order

import com.example.outboxpractice.domain.order.OrderRepository
import com.example.outboxpractice.infrastructure.order.OrderJpaRepository
import com.example.outboxpractice.infrastructure.outbox.OutboxJpaRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer

@SpringBootTest
@Testcontainers
class OrderCreateServiceTest {

    companion object {
        @Container
        @ServiceConnection
        val postgres = PostgreSQLContainer("postgres:16")
    }

    @Autowired
    lateinit var orderCreateService: OrderCreateService

    @Autowired
    lateinit var orderJpaRepository: OrderJpaRepository

    @Autowired
    lateinit var outboxJpaRepository: OutboxJpaRepository

    @MockitoBean
    lateinit var orderRepository: OrderRepository

    @Test
    fun `outbox rollback test when order save fail`() {
        whenever(orderRepository.save(any()))
            .thenThrow(RuntimeException("simulated failure"))

        assertThrows<RuntimeException> {
            orderCreateService.createOrder(product = "coffee", quantity = 2)
        }

        assertEquals(0L, orderJpaRepository.count())
        assertEquals(0L, outboxJpaRepository.count())
    }
}
