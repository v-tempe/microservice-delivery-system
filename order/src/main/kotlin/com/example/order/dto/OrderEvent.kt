package com.example.order.dto


data class OrderEvent(
    val orderId: Long,
    val status: String,
    val timestamp: String = java.time.Instant.now().toString()
)
