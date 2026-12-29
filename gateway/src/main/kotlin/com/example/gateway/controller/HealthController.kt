package com.example.gateway.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono


@RestController
class HealthController(private val webClient: WebClient.Builder) {

    private val services = mapOf(
        "supplier" to "http://supplier-service:8081/actuator/health",
        "order" to "http://order-service:8082/actuator/health",
        "delivery" to "http://delivery-service:8083/actuator/health"
    )

    @GetMapping("/api/health")
    fun health(): Mono<Map<String, String>> {
        val calls = services.map { (name, url) ->
            webClient.build().get().uri(url).retrieve()
                .bodyToMono(Map::class.java)
                .map { name to (it["status"]?.toString() ?: "UNKNOWN") }
                .onErrorReturn(name to "DOWN")
        }
        return Mono.zip(calls) { results ->
            results.associate { it as Pair<String, String> }
        }
    }
}
