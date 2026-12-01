package com.taskflow.notification.messaging;

import java.time.Instant;
import java.util.UUID;

public record TaskEvent(EventType eventType, UUID taskId, UUID userId, String taskTitle, Instant timestamp) {
    public enum EventType { TASK_CREATED, TASK_UPDATED, TASK_COMPLETED }
}
