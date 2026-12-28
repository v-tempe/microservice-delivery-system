package com.example.delivery.controller

import com.example.delivery.entity.Delivery
import com.example.delivery.repository.DeliveryRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/deliveries")
class DeliveryController(private val deliveryRepository: DeliveryRepository) {

    @GetMapping("/{orderId}")
    fun getByOrderId(@PathVariable orderId: Long): ResponseEntity<Delivery> =
        deliveryRepository.findByOrderId(orderId)
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()
}
