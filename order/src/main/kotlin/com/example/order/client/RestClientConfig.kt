package com.example.order.client

import org.slf4j.MDC
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient


@Configuration
class RestClientConfig {
    @Bean
    fun supplierRestClient(builder: RestClient.Builder): RestClient =
        builder
            .baseUrl("http://supplier-service:8081")
            .requestInterceptor { request, body, execution ->
                MDC.get("requestId")?.let { request.headers.add("X-Request-ID", it) }
                execution.execute(request, body)
            }
            .build()
}
