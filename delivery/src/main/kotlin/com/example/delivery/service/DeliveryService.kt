package com.example.delivery.service

import com.example.delivery.dto.DeliveryStatusChangedEvent
import com.example.delivery.entity.Delivery
import com.example.delivery.repository.DeliveryRepository
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.util.*


@Service
class DeliveryService(
    private val deliveryRepository: DeliveryRepository,
    private val rabbitTemplate: RabbitTemplate
) {
    private val allowedTransitions = mapOf(
        "CREATED" to setOf("IN_TRANSIT"),
        "IN_TRANSIT" to setOf("DELIVERED"),
        "DELIVERED" to emptySet()
    )

    @Transactional
    fun changeStatus(orderId: Long, newStatus: String): Delivery {
        val delivery = deliveryRepository.findByOrderId(orderId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery not found")

        val allowed = allowedTransitions[delivery.status] ?: emptySet()
        if (newStatus !in allowed) {
            throw ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot transition from ${delivery.status} to $newStatus"
            )
        }

        delivery.status = newStatus
        deliveryRepository.save(delivery)

        val event = DeliveryStatusChangedEvent(
            eventId = UUID.randomUUID().toString(),
            orderId = orderId,
            status = newStatus
        )
        rabbitTemplate.convertAndSend("delivery.exchange", "delivery.status.changed", event)

        return delivery
    }
}
