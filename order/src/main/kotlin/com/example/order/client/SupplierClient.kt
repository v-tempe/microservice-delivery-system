package com.example.order.client

import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import io.github.resilience4j.timelimiter.annotation.TimeLimiter


@Service
class SupplierClient(private val restClient: RestClient) {

    @CircuitBreaker(name = "supplier", fallbackMethod = "fallbackAvailable")
    @Retry(name = "supplier")
    fun checkAvailable(productId: Long, quantity: Int): Boolean {
        return restClient.get()
            .uri("/api/suppliers/products/{id}/available?quantity={q}", productId, quantity)
            .retrieve()
            .body(Boolean::class.java) ?: false
    }

    fun fallbackAvailable(productId: Long, quantity: Int, ex: Throwable): Boolean {
        // Fallback: считаем товар недоступным, не пробрасываем исключение
        return false
    }
}
