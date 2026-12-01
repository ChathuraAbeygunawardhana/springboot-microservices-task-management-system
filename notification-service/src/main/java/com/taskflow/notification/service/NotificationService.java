package com.taskflow.notification.service;

import com.taskflow.notification.dto.NotificationResponse;
import com.taskflow.notification.messaging.TaskEvent;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    void createFromEvent(TaskEvent event);
    List<NotificationResponse> findByUser(UUID userId);
    NotificationResponse markAsRead(UUID id);
}
