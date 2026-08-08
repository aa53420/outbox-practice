package com.example.outboxpractice.presentation.api.order

data class CreateOrderRequest(
    val product: String,
    val quantity: Int
)
