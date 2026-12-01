package com.taskflow.task.service;

import com.taskflow.task.client.UserClient;
import com.taskflow.task.dto.TaskRequest;
import com.taskflow.task.dto.TaskResponse;
import com.taskflow.task.dto.TaskStatusRequest;
import com.taskflow.task.entity.Task;
import com.taskflow.task.entity.TaskStatus;
import com.taskflow.task.exception.ResourceNotFoundException;
import com.taskflow.task.messaging.TaskEventPublisher;
import com.taskflow.task.repository.TaskRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static com.taskflow.task.messaging.TaskEvent.EventType.*;

// Note: no @Transactional here on purpose. Each save() commits before we publish the event,
// so the consumer never sees an event for a task that isn't committed yet.
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repo;
    private final UserClient userClient;
    private final TaskEventPublisher publisher;

    @Override
    public TaskResponse create(TaskRequest r) {
        verifyUserExists(r.userId());
        Task task = repo.save(Task.builder()
                .userId(r.userId())
                .title(r.title())
                .description(r.description())
                .status(TaskStatus.TODO)
                .build());
        publisher.publish(TASK_CREATED, task);
        return toDto(task);
    }

    @Override
    public List<TaskResponse> findAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public TaskResponse findById(UUID id) {
        return toDto(get(id));
    }

    @Override
    public List<TaskResponse> findByUser(UUID userId) {
        return repo.findByUserId(userId).stream().map(this::toDto).toList();
    }

    @Override
    public TaskResponse update(UUID id, TaskRequest r) {
        Task task = get(id);
        task.setTitle(r.title());
        task.setDescription(r.description());
        task = repo.save(task);
        publisher.publish(TASK_UPDATED, task);
        return toDto(task);
    }

    @Override
    public TaskResponse changeStatus(UUID id, TaskStatusRequest r) {
        Task task = get(id);
        task.setStatus(r.status());
        task = repo.save(task);
        publisher.publish(r.status() == TaskStatus.COMPLETED ? TASK_COMPLETED : TASK_UPDATED, task);
        return toDto(task);
    }

    @Override
    public void delete(UUID id) {
        repo.delete(get(id));
    }

    private void verifyUserExists(UUID userId) {
        try {
            userClient.getUser(userId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("User " + userId + " not found");
        }
    }

    private Task get(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task " + id + " not found"));
    }

    private TaskResponse toDto(Task t) {
        return new TaskResponse(t.getId(), t.getUserId(), t.getTitle(), t.getDescription(),
                t.getStatus(), t.getCreatedAt(), t.getUpdatedAt());
    }
}
