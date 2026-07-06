package com.taskpad.backend.dto;

import com.taskpad.backend.entity.TaskPriority;
import com.taskpad.backend.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

public record TaskRequest(
        @Length(min = 2, max= 100, message = "Title length must between 2 to 100 characters")
        @NotBlank(message = "Title required")
        String title,

        @Length(min = 2, max= 100, message = "Description length must between 2 to 100 characters")
        @NotBlank(message = "Description required")
        String description,

        @NotNull(message = "Status required")
        TaskPriority priority,

        @NotNull(message = "Status required")
        TaskStatus status
) {
}