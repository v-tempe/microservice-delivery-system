package com.example.gateway.correlation

import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.core.Ordered
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import java.util.UUID


@Component
class RequestIdFilter : GlobalFilter, Ordered {
    override fun filter(exchange: ServerWebExchange, chain: GatewayFilterChain): Mono<Void> {
        val requestId = exchange.request.headers.getFirst("X-Request-ID")
            ?: UUID.randomUUID().toString()
        val mutated = exchange.mutate()
            .request { it.header("X-Request-ID", requestId) }
            .build()
        exchange.response.headers.add("X-Request-ID", requestId)  // записываем в ответ
        return chain.filter(mutated)
    }
    override fun getOrder() = Ordered.HIGHEST_PRECEDENCE
}
