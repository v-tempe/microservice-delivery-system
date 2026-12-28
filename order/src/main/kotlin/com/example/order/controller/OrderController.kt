package com.example.order.controller

import com.example.order.dto.CreateOrderRequest
import com.example.order.entity.Order
import com.example.order.service.OrderService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/orders")
class OrderController(private val orderService: OrderService) {

    @PostMapping
    fun create(@RequestBody req: CreateOrderRequest): ResponseEntity<Order> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(orderService.createOrder(req.productId, req.quantity))

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Order> =
        orderService.findById(id)
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()
}
