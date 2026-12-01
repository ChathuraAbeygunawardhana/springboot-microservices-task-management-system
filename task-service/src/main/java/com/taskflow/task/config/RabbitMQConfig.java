package com.taskflow.task.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "task.events";
    public static final String QUEUE = "notification.queue";
    public static final String ROUTING_KEY = "task.event";

    @Bean
    DirectExchange taskExchange() { return new DirectExchange(EXCHANGE); }

    @Bean
    Queue notificationQueue() { return new Queue(QUEUE, true); }

    @Bean
    Binding notificationBinding(Queue notificationQueue, DirectExchange taskExchange) {
        return BindingBuilder.bind(notificationQueue).to(taskExchange).with(ROUTING_KEY);
    }

    @Bean
    MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
