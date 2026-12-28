package com.example.order.service

import com.example.order.client.SupplierClient
import com.example.order.entity.Order
import com.example.order.entity.OrderCreatedEvent
import com.example.order.repository.OrderRepository
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.*


@Service
class OrderService(
    private val orderRepo: OrderRepository,
    private val supplierClient: SupplierClient,
    private val rabbitTemplate: RabbitTemplate
) {
    fun createOrder(productId: Long, quantity: Int): Order {
        // 1. Синхронная проверка у Supplier
        val available = supplierClient.checkAvailable(productId, quantity)
        if (!available) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Product not available")
        }

        // 2. Создаём заказ
        val order = orderRepo.save(Order(productId = productId, quantity = quantity))

        // 3. Публикуем событие в RabbitMQ
        val event = OrderCreatedEvent(
            eventId = UUID.randomUUID().toString(),
            orderId = order.id!!,
            productId = productId,
            quantity = quantity
        )
        rabbitTemplate.convertAndSend("order.exchange", "order.created", event)

        return order
    }

    fun findById(id: Long): Order? = orderRepo.findById(id).orElse(null)
}
