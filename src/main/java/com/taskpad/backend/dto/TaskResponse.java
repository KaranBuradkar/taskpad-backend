package com.taskpad.backend.dto;

import com.taskpad.backend.entity.TaskPriority;
import com.taskpad.backend.entity.TaskStatus;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        Long createdAt,
        Long updatedAt
) {
}