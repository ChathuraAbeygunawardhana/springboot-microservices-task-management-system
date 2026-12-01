package com.taskflow.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record TaskRequest(
        @NotNull UUID userId,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description) {}
