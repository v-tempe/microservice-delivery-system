package com.example.delivery.rabbit

import org.springframework.amqp.core.*
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class RabbitConfig {

    @Bean
    fun orderExchange(): TopicExchange = TopicExchange("order.exchange")

    @Bean
    fun orderCreatedQueue(): Queue = Queue("order.created.queue")

    @Bean
    fun binding(
        queue: Queue,
        @Qualifier("orderExchange") exchange: TopicExchange
    ): Binding =
        BindingBuilder.bind(queue).to(exchange).with("order.created")

    @Bean
    fun jsonMessageConverter(): MessageConverter = JacksonJsonMessageConverter()

    @Bean
    fun deliveryExchange(): TopicExchange = TopicExchange("delivery.exchange")
}
