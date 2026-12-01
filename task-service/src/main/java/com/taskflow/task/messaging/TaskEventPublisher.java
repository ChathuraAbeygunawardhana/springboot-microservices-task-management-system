package com.taskflow.task.messaging;

import com.taskflow.task.config.RabbitMQConfig;
import com.taskflow.task.entity.Task;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(TaskEvent.EventType type, Task task) {
        TaskEvent event = new TaskEvent(type, task.getId(), task.getUserId(), task.getTitle(), Instant.now());
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, event);
            log.info("Published {} for task {}", type, task.getId());
        } catch (AmqpException e) {
            // The task is already saved; don't fail the API call because messaging is down.
            log.error("Failed to publish {} for task {}", type, task.getId(), e);
        }
    }
}
