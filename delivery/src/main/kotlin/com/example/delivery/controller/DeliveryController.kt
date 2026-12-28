package com.example.delivery.controller

import com.example.delivery.dto.ChangeStatusRequest
import com.example.delivery.entity.Delivery
import com.example.delivery.repository.DeliveryRepository
import com.example.delivery.service.DeliveryService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/deliveries")
class DeliveryController(
    private val deliveryRepository: DeliveryRepository,
    private val deliveryService: DeliveryService,
) {

    @GetMapping("/{orderId}")
    fun getByOrderId(@PathVariable orderId: Long): ResponseEntity<Delivery> =
        deliveryRepository.findByOrderId(orderId)
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()

    @PatchMapping("/{orderId}/status")
    fun changeStatus(
        @PathVariable orderId: Long,
        @RequestBody req: ChangeStatusRequest
    ): ResponseEntity<Delivery> =
        ResponseEntity.ok(deliveryService.changeStatus(orderId, req.status))
}
