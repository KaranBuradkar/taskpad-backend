package com.taskpad.backend.service;

import com.taskpad.backend.dto.TaskRequest;
import com.taskpad.backend.dto.TaskResponse;
import org.springframework.data.domain.Page;

public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    Page<TaskResponse> getAllTasks(int page, int size, String dir, String sort);

    TaskResponse getTaskById(Long taskId);

    TaskResponse updateTask(Long taskId, TaskRequest request);

    void deleteTask(Long taskId);
}