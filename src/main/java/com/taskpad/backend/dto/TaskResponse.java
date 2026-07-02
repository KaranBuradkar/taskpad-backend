package com.taskpad.backend.dto;

import com.taskpad.backend.entity.TaskStatus;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Long createdAt,
        Long updatedAt
) {
}