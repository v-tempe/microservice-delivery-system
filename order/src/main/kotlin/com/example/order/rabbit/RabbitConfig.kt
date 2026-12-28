package com.example.order.rabbit

import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.amqp.core.Queue


@Configuration
class RabbitConfig {

    @Bean
    fun orderExchange(): TopicExchange = TopicExchange("order.exchange")

    @Bean
    fun jsonMessageConverter(): MessageConverter {
        return JacksonJsonMessageConverter()
    }

    @Bean
    fun deliveryExchange(): TopicExchange = TopicExchange("delivery.exchange")

    @Bean
    fun deliveryStatusQueue(): Queue = Queue("delivery.status.changed.queue")

    @Bean
    fun deliveryBinding(
        @Qualifier("deliveryStatusQueue") queue: Queue,
        @Qualifier("deliveryExchange") exchange: TopicExchange
    ): Binding =
        BindingBuilder.bind(queue).to(exchange).with("delivery.status.changed")
}
