package com.example.order.rabbit

import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class RabbitConfig {

    @Bean
    fun orderExchange(): TopicExchange = TopicExchange("order.exchange")

    @Bean
    fun jsonMessageConverter(): MessageConverter {
        return JacksonJsonMessageConverter()
    }
}
