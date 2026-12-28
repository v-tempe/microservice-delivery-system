package com.example.delivery.dto


data class OrderCreatedEvent(
    val eventId: String,
    val orderId: Long,
    val productId: Long,
    val quantity: Int
)
