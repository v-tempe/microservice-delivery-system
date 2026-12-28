package com.example.delivery.repository

import org.springframework.data.jpa.repository.JpaRepository
import com.example.delivery.entity.Delivery


interface DeliveryRepository : JpaRepository<Delivery, Long> {
    fun findByOrderId(orderId: Long): Delivery?
}
