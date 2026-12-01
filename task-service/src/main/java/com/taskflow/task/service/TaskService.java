package com.taskflow.task.service;

import com.taskflow.task.dto.TaskRequest;
import com.taskflow.task.dto.TaskResponse;
import com.taskflow.task.dto.TaskStatusRequest;

import java.util.List;
import java.util.UUID;

public interface TaskService {
    TaskResponse create(TaskRequest request);
    List<TaskResponse> findAll();
    TaskResponse findById(UUID id);
    List<TaskResponse> findByUser(UUID userId);
    TaskResponse update(UUID id, TaskRequest request);
    TaskResponse changeStatus(UUID id, TaskStatusRequest request);
    void delete(UUID id);
}
