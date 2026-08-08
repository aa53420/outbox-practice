package com.example.outboxpractice.presentation.api.order

import com.example.outboxpractice.application.order.OrderCreateService
import com.example.outboxpractice.application.order.OrderReadService
import com.example.outboxpractice.domain.order.Order
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/orders")
class OrderController(
    private val orderCreateService: OrderCreateService,
    private val orderReadService: OrderReadService
) {

    @PostMapping("")
    fun createOrder(
        @RequestBody request: CreateOrderRequest
    ): ResponseEntity<OrderResponse> {
        val order = orderCreateService.createOrder(
            product = request.product,
            quantity = request.quantity
        )
        val body = OrderResponse.from(order)

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(body)
    }

    @GetMapping("/{id}")
    fun getOrder(
        @PathVariable id: UUID
    ): ResponseEntity<OrderResponse> {
        val order = orderReadService.getOrder(id)
        val body = OrderResponse.from(order)

        return ResponseEntity.ok(body)
    }
}