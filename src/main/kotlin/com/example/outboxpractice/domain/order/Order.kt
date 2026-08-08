package com.example.outboxpractice.domain.order

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID
import java.time.Instant

/**
 * build.gradle.kts jpa plugin 이 no-args 생성자를 자동으로 추가함.
 */
@Entity
@Table(name = "orders")
class Order(
    @Id
    var id: UUID,

    @Column(nullable = false)
    var product: String,

    @Column(nullable = false)
    var quantity: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: OrderStatus,

    @Column(nullable = false)
    var createdAt: Instant,
) {
    companion object {
        const val AGGREGATE_TYPE = "Order"
    }
}