package com.taskpad.backend.service;

import com.taskpad.backend.dto.TaskRequest;
import com.taskpad.backend.dto.TaskResponse;
import org.springframework.data.domain.Page;

public interface TaskService {

    TaskResponse createTask(Long userId, TaskRequest request);

    Page<TaskResponse> getAllTasks(Long userId, int page, int size, String dir, String sort);

    TaskResponse getTaskById(Long userId, Long taskId);

    TaskResponse updateTask(Long userId, Long taskId, TaskRequest request);

    void deleteTask(Long userId, Long taskId);
}