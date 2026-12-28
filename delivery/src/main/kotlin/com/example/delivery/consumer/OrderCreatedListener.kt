package com.example.delivery.consumer

import com.example.delivery.dto.OrderCreatedEvent
import com.example.delivery.entity.Delivery
import com.example.delivery.entity.ProcessedEvent
import com.example.delivery.repository.DeliveryRepository
import com.example.delivery.repository.ProcessedEventRepository
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional


@Component
class OrderCreatedListener(
    private val deliveryRepository: DeliveryRepository,
    private val processedEventRepository: ProcessedEventRepository,
) {
    @RabbitListener(queues = ["order.created.queue"])
    @Transactional
    fun handle(event: OrderCreatedEvent) {
        // Пытаемся зарегистрировать событие как обработанное.
        // Если eventId уже есть — будет исключение уникальности,
        // транзакция откатится, доставка не создастся.
        if (processedEventRepository.existsById(event.eventId)) {
            return  // уже обработано — просто выходим, ack произойдёт автоматически
        }

        processedEventRepository.save(ProcessedEvent(event.eventId))
        deliveryRepository.save(
            Delivery(orderId = event.orderId, eventId = event.eventId)
        )
    }
}
