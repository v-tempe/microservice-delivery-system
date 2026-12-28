package com.example.order.publisher

import com.example.order.dto.OrderEvent
import reactor.core.publisher.Flux
import reactor.core.publisher.Sinks
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap


@Component
class OrderEventPublisher {
    private val sinks = ConcurrentHashMap<Long, Sinks.Many<OrderEvent>>()

    fun sinkFor(orderId: Long): Sinks.Many<OrderEvent> =
        sinks.computeIfAbsent(orderId) { Sinks.many().multicast().onBackpressureBuffer() }

    fun publish(event: OrderEvent) {
        sinkFor(event.orderId).tryEmitNext(event)
    }

    fun fluxFor(orderId: Long): Flux<OrderEvent> = sinkFor(orderId).asFlux()
}
