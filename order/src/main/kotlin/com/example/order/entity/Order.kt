package com.example.order.entity

import jakarta.persistence.*


@Entity
@Table(name = "`order`")
data class Order(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val productId: Long,
    val quantity: Int,
    var status: String = "CREATED",
    val createdAt: java.time.Instant = java.time.Instant.now()
)
