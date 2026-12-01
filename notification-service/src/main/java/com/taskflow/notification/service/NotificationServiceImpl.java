package com.taskflow.notification.service;

import com.taskflow.notification.dto.NotificationResponse;
import com.taskflow.notification.entity.Notification;
import com.taskflow.notification.exception.ResourceNotFoundException;
import com.taskflow.notification.messaging.TaskEvent;
import com.taskflow.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repo;

    @Override
    public void createFromEvent(TaskEvent e) {
        String message = switch (e.eventType()) {
            case TASK_CREATED   -> "Task '%s' was created".formatted(e.taskTitle());
            case TASK_UPDATED   -> "Task '%s' was updated".formatted(e.taskTitle());
            case TASK_COMPLETED -> "Task '%s' was completed".formatted(e.taskTitle());
        };
        repo.save(Notification.builder()
                .userId(e.userId())
                .taskId(e.taskId())
                .eventType(e.eventType())
                .message(message)
                .build());
    }

    @Override
    public List<NotificationResponse> findByUser(UUID userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Override
    public NotificationResponse markAsRead(UUID id) {
        Notification n = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification " + id + " not found"));
        n.setIsRead(true);
        return toDto(repo.save(n));
    }

    private NotificationResponse toDto(Notification n) {
        return new NotificationResponse(n.getId(), n.getUserId(), n.getTaskId(), n.getMessage(),
                n.getEventType(), n.getCreatedAt(), n.getIsRead());
    }
}
