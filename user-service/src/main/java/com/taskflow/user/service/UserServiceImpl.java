package com.taskflow.user.service;

import com.taskflow.user.dto.UserRequest;
import com.taskflow.user.dto.UserResponse;
import com.taskflow.user.entity.User;
import com.taskflow.user.exception.ResourceNotFoundException;
import com.taskflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repo;

    @Override
    public UserResponse create(UserRequest r) {
        User user = User.builder().name(r.name()).email(r.email()).build();
        return toDto(repo.saveAndFlush(user));
    }

    @Override
    public List<UserResponse> findAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public UserResponse findById(UUID id) {
        return toDto(get(id));
    }

    @Override
    public UserResponse update(UUID id, UserRequest r) {
        User user = get(id);
        user.setName(r.name());
        user.setEmail(r.email());
        return toDto(repo.saveAndFlush(user));
    }

    @Override
    public void delete(UUID id) {
        repo.delete(get(id));
    }

    private User get(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id + " not found"));
    }

    private UserResponse toDto(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getCreatedAt());
    }
}
