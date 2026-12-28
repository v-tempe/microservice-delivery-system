package com.example.delivery.consumer

import com.example.delivery.dto.OrderCreatedEvent
import com.example.delivery.entity.Delivery
import com.example.delivery.repository.DeliveryRepository
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component


@Component
class OrderCreatedListener(
    private val deliveryRepository: DeliveryRepository
) {
    @RabbitListener(queues = ["order.created.queue"])
    fun handle(event: OrderCreatedEvent) {
        deliveryRepository.save(Delivery(orderId = event.orderId))
    }
}
