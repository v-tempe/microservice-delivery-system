package com.example.order.entity


data class OrderCreatedEvent(
    val eventId: String,      // UUID — для идемпотентности на стороне Delivery
    val orderId: Long,
    val productId: Long,
    val quantity: Int
)
