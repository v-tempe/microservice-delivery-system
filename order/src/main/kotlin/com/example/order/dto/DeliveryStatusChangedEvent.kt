package com.example.order.dto


data class DeliveryStatusChangedEvent(
    val eventId: String,
    val orderId: Long,
    val status: String
)
