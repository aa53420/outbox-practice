package com.example.outboxpractice.domain.order

import java.util.UUID

class OrderNotFoundException(id: UUID) : RuntimeException("Order not found: orderId=$id")
