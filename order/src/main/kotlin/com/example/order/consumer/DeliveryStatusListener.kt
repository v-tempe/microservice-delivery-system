package com.example.order.consumer

import com.example.order.dto.DeliveryStatusChangedEvent
import com.example.order.dto.OrderEvent
import com.example.order.publisher.OrderEventPublisher
import com.example.order.repository.OrderRepository
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component


@Component
class DeliveryStatusListener(
    private val orderRepository: OrderRepository,
    private val eventPublisher: OrderEventPublisher
) {
    @RabbitListener(queues = ["delivery.status.changed.queue"])
    fun handle(event: DeliveryStatusChangedEvent) {
        val order = orderRepository.findById(event.orderId).orElse(null) ?: return
        order.status = event.status
        orderRepository.save(order)
        eventPublisher.publish(OrderEvent(orderId = event.orderId, status = event.status))
    }
}
