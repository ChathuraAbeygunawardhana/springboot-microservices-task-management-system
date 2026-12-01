package com.taskflow.user.service;

import com.taskflow.user.dto.UserRequest;
import com.taskflow.user.dto.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserResponse create(UserRequest request);
    List<UserResponse> findAll();
    UserResponse findById(UUID id);
    UserResponse update(UUID id, UserRequest request);
    void delete(UUID id);
}
