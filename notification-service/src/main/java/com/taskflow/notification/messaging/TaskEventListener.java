package com.taskflow.notification.messaging;

import com.taskflow.notification.config.RabbitMQConfig;
import com.taskflow.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void onTaskEvent(TaskEvent event) {
        log.info("Received {} for task {}", event.eventType(), event.taskId());
        notificationService.createFromEvent(event);
    }
}
