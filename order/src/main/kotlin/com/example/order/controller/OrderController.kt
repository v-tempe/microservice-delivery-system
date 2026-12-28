package com.example.order.controller

import com.example.order.dto.CreateOrderRequest
import com.example.order.dto.OrderEvent
import com.example.order.entity.Order
import com.example.order.publisher.OrderEventPublisher
import com.example.order.service.OrderService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.codec.ServerSentEvent
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux


@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderService: OrderService,
    private val eventPublisher: OrderEventPublisher,
) {

    @PostMapping
    fun create(@RequestBody req: CreateOrderRequest): ResponseEntity<Order> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(orderService.createOrder(req.productId, req.quantity))

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Order> =
        orderService.findById(id)
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()

    @GetMapping("/{id}/events", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun events(@PathVariable id: Long): Flux<ServerSentEvent<OrderEvent>> =
        eventPublisher.fluxFor(id)
            .map { ServerSentEvent.builder(it).build() }
}
