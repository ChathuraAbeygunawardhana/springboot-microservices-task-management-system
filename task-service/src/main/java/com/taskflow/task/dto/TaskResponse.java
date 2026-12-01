package com.taskflow.task.dto;

import com.taskflow.task.entity.TaskStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskResponse(UUID id, UUID userId, String title, String description,
                           TaskStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {}
