package com.example.order.client

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestClient
import java.time.Duration


@Configuration
class RestClientConfig {
    @Bean
    fun supplierRestClient(builder: RestClient.Builder): RestClient =
        builder
            .baseUrl("http://supplier-service:8081")
            .requestFactory(SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(Duration.ofSeconds(2))
                setReadTimeout(Duration.ofSeconds(2))
            })
            .build()
}
