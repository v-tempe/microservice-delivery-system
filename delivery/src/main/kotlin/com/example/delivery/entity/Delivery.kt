package com.example.delivery.entity

import jakarta.persistence.*


@Entity
data class Delivery(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val orderId: Long,
    val eventId: String,
    var status: String = "CREATED",
    val createdAt: java.time.Instant = java.time.Instant.now()
)
