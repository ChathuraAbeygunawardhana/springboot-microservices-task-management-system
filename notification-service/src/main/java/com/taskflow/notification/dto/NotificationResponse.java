package com.taskflow.notification.dto;

import com.taskflow.notification.messaging.TaskEvent;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(UUID id, UUID userId, UUID taskId, String message,
                                   TaskEvent.EventType eventType, LocalDateTime createdAt, Boolean isRead) {}
