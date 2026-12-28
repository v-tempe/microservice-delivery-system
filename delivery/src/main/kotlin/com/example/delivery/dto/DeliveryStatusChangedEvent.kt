package com.example.delivery.dto


data class DeliveryStatusChangedEvent(
    val eventId: String,
    val orderId: Long,
    val status: String
)
